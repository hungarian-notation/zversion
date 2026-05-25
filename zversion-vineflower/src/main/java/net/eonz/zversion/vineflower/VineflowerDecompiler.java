/*
 * Copyright (C) 2026 Christopher Bode and zversion contributors.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 * 
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package net.eonz.zversion.vineflower;

import java.io.IOException;
import java.lang.System.Logger.Level;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.eonz.zversion.actions.DecompileActionConfig;
import net.eonz.zversion.decompiler.DecompilerLogger;
import net.eonz.zversion.decompiler.util.JavaArchive;
import net.eonz.zversion.decompiler.util.JavaArchive.ArchivePackage;
import net.eonz.zversion.io.FileTimeRange;
import net.eonz.zversion.io.FileTimes;
import net.eonz.zversion.layout.VersionLayout;
import org.jetbrains.java.decompiler.api.Decompiler;
import org.jetbrains.java.decompiler.main.decompiler.DirectoryResultSaver;
import org.jetbrains.java.decompiler.main.extern.IFernflowerLogger;
import org.jetbrains.java.decompiler.main.extern.IFernflowerLogger.Severity;
import org.jetbrains.java.decompiler.main.extern.IFernflowerPreferences;

public class VineflowerDecompiler implements net.eonz.zversion.decompiler.Decompiler {

  // private static final int CLASS_BATCH = 100;
  static System.Logger LOGGER = System.getLogger(VineflowerDecompiler.class.getName());

  /**
   * Vineflower has never not complained about the kotlin and some weirdly compiled portions of the
   * build. They're all in vendor code, so we can ignore this.
   */
  public static Pattern IGNORE_PATTERN = Pattern.compile("^No d[12].*|.*kotlin.*");

  public static Predicate<String> IGNORE_PREDICATE = IGNORE_PATTERN.asMatchPredicate();

  /**
   * When a package's outputs' file times span a duration that exceeds this limit, assume that the
   * files are invalid.
   *
   * <p>This catches the case where a forced rebuild is canceled partway through a package, and it
   * also gives us auto-repair for accidentally edited files for free.
   */
  public static final Duration PACKAGE_BUILD_DURATION_MAX = Duration.ofMinutes(1);

  /** Demote the severity of Vineflower's non-warning/error logging to {@link Level#TRACE}. */
  public static BiFunction<Severity, String, Level> severityTransfer = translateLevel(true);

  public static BiFunction<Severity, String, System.Logger.Level> translateLevel(boolean quiet) {
    return (severity, message) -> {
      if (IGNORE_PREDICATE.test(message)) {
        return System.Logger.Level.TRACE;
      }
      return switch (severity) {
        case TRACE -> System.Logger.Level.TRACE;
        case INFO -> quiet ? System.Logger.Level.TRACE : System.Logger.Level.INFO;
        case WARN -> System.Logger.Level.WARNING;
        case ERROR -> System.Logger.Level.ERROR;
      };
    };
  }

  private static TreeSet<Path> getOutputPaths(
      Path localSourcePath, List<ArchivePackage> packageRecord) {
    return packageRecord.stream()
        .flatMap(each -> each.classes().stream())
        .map(each -> each.getSourcePath(localSourcePath))
        .collect(Collectors.toCollection(TreeSet::new));
  }

  private static TreeSet<Path> getOutputPaths(Path localSourcePath, ArchivePackage packageRecord) {
    return getOutputPaths(localSourcePath, List.of(packageRecord));
  }

  @Override
  public String getName() {
    return VineflowerDecompiler.class.getCanonicalName();
  }

  @Override
  public void execute(DecompileActionConfig config) {
    doExecute(config);
  }

  @Override
  public CompletableFuture<Void> executeAsync(DecompileActionConfig config) {
    return CompletableFuture.supplyAsync(
        () -> {
          doExecute(config);
          return null;
        });
  }

  Decompiler createDecompiler(DecompileActionConfig config, String included) {
    IFernflowerLogger logger = createLogger(config);

    var builder =
        new Decompiler.Builder()
            .inputs(config.versionLayout().versionArchivePath().toFile())
            .output(new DirectoryResultSaver(config.versionLayout().versionSourcePath().toFile()))
            .option(IFernflowerPreferences.INCLUDE_ENTIRE_CLASSPATH, false)
            .option(IFernflowerPreferences.THREADS, "16")
            .logger(logger);

    if (included != null) {
      builder.option(IFernflowerPreferences.INCLUDED_CLASSES, included);
    }

    Decompiler decompiler = builder.build();

    return decompiler;
  }

  private IFernflowerLogger createLogger(DecompileActionConfig config) {
    final DecompilerLogger serviceLogger = config.logger();

    IFernflowerLogger logger =
        new IFernflowerLogger() {
          @Override
          public void writeMessage(String message, Severity severity) {
            serviceLogger.log(severityTransfer.apply(severity, message), message);
          }

          @Override
          public void writeMessage(String message, Severity severity, Throwable t) {
            serviceLogger.log(severityTransfer.apply(severity, message), message, t);
          }
        };
    return logger;
  }

  Decompiler createDecompiler(DecompileActionConfig config) {
    return createDecompiler(config, null);
  }

  private record PackageGroup(List<ArchivePackage> packages) {
    public int classCount() {
      int counter = 0;
      for (var p : packages) counter += p.classes().size();
      return counter;
    }
  }

  private class PackageGroups {
    private final List<PackageGroup> groups;

    public PackageGroups(List<PackageGroup> groups) {
      this.groups = groups;
    }
  }

  public PackageGroups compileGroups(
      Collection<ArchivePackage> packages, DecompileActionConfig config) {
    LinkedList<PackageGroup> groups = new LinkedList<>();
    LinkedList<ArchivePackage> queue = new LinkedList<>(packages);

    int classBatch = config.isBatched() ? config.batchSize() : 1;

    while (!queue.isEmpty()) {
      var nextGroup = new LinkedList<ArchivePackage>();
      int classCount = 0;

      do {
        var nextPackage = queue.poll();
        nextGroup.add(nextPackage);
        classCount += nextPackage.classes().size();
      } while (!queue.isEmpty() && classCount < classBatch);

      groups.add(new PackageGroup(nextGroup));
    }

    return new PackageGroups(groups);
  }

  public PackageGroups getPackageGroups(DecompileActionConfig config) {
    VersionLayout versionLayout = config.versionLayout();
    JavaArchive archive = new JavaArchive(versionLayout.versionArchivePath(), config.filterGroup());
    var packages = archive.enumerate();
    return compileGroups(packages, config);
  }

  private void doExecute(DecompileActionConfig config) {
    LOGGER.log(
        Level.DEBUG,
        () ->
            String.format(
                "executing decompiler for version: %s",
                config.versionLayout().gameVersion().getSemver()));

    VersionLayout versionLayout = config.versionLayout();
    Path localSourcePath = versionLayout.versionSourcePath();

    var groups = getPackageGroups(config);
    var invalidated =
        groups.groups.stream()
            .filter(group -> isInvalidated(config, group))
            .collect(Collectors.toCollection(LinkedList::new));

    int totalPackageCount = 0;
    int totalClassCount = 0;

    for (var p : invalidated) {
      totalPackageCount += p.packages().size();
      totalClassCount += p.classCount();
    }

    if (invalidated.isEmpty()) {
      LOGGER.log(Level.INFO, "Decompilation is already up to date.");
      return;
    } else {
      LOGGER.log(
          Level.INFO,
          "%d classes from %d package(s) will be decompiled"
              .formatted(totalClassCount, totalPackageCount));
    }

    while (!invalidated.isEmpty()) {
      var batch = invalidated.poll();
      var classCount = batch.classCount();

      LOGGER.log(Level.INFO, "Decompiling %d classes from packages:".formatted(classCount));
      batch.packages.forEach(
          each -> LOGGER.log(Level.INFO, () -> "\t%s".formatted(each.packageName())));

      try {
        doCleanOutputs(getOutputPaths(localSourcePath, batch.packages));
        doDecompilePackage(config, batch.packages);
      } catch (Exception e) {
        LOGGER.log(
            Level.ERROR,
            "error inside decompilation loop. decompilation will continue, but "
                + "you are likely missing source files related to this error:",
            e);

        LOGGER.log(Level.INFO, "vineflower aborted the processing of these packages:");
        for (var p : batch.packages) {
          LOGGER.log(Level.INFO, p.packageName());
        }
      }
    }
  }

  private boolean isInvalidated(DecompileActionConfig config, PackageGroup group) {
    for (var p : group.packages()) {
      if (isPackageInvalidated(config, p)) {
        return true;
      }
    }
    return false;
  }

  private boolean isPackageInvalidated(DecompileActionConfig config, ArchivePackage packageRecord) {

    if (config.isFullDecompilation()) return true;

    VersionLayout versionLayout = config.versionLayout();
    Path localArchivePath = versionLayout.versionArchivePath();
    Path localSourcePath = versionLayout.versionSourcePath();
    Instant localArchiveTime = FileTimes.getTimeLastModified(localArchivePath);

    Set<Path> outputs = getOutputPaths(localSourcePath, packageRecord);

    for (var output : outputs) {
      if (!Files.isRegularFile(output)) {
        LOGGER.log(Level.TRACE, String.format("missing expected output: %s", output));
        return true;
      }
    }

    FileTimeRange sourceFileTimes;

    try {
      sourceFileTimes = FileTimes.getTimeLastModified(outputs.stream());
    } catch (IOException e) {
      LOGGER.log(Level.WARNING, String.format("unexpected exception while checking file time", e));
      return true;
    }

    if (sourceFileTimes.startsBefore(localArchiveTime)) {
      var diff = Duration.between(sourceFileTimes.min(), localArchiveTime);
      LOGGER.log(Level.INFO, String.format("some outputs predate the input by %s", diff));
      return true;
    }

    if (sourceFileTimes.getDuration().compareTo(PACKAGE_BUILD_DURATION_MAX) > 0) {
      LOGGER.log(
          Level.DEBUG,
          String.format("too much variance in file times: %s", sourceFileTimes.getDuration()));
      return true;
    }

    return false;
  }

  private void doDecompilePackage(
      DecompileActionConfig config, List<ArchivePackage> packageRecord) {
    if (packageRecord.isEmpty()) return;
    var regex =
        packageRecord.stream()
            .map(each -> packageRegex(each.packageName()))
            .collect(Collectors.joining("|"));
    var decompiler = createDecompiler(config, regex);
    decompiler.decompile();
  }

  private void doCleanOutputs(Set<Path> packageOutputs) {
    packageOutputs.forEach(
        output -> {
          try {
            if (Files.isRegularFile(output)) Files.delete(output);
          } catch (IOException e) {
            LOGGER.log(Level.ERROR, "failed to delete " + output, e);
          }
        });
  }

  private String packageRegex(String each) {
    var str = each.substring(1);
    str = Pattern.quote(str + "/");
    str = "(?:^" + str + "[^/.]+$)";
    return str;
  }
}
