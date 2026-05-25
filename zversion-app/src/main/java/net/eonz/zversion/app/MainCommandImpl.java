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
package net.eonz.zversion.app;

import com.google.inject.Inject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.eonz.zversion.app.cdi.Qualifiers.DefaultInstallationPath;
import net.eonz.zversion.app.cdi.Qualifiers.DefaultUserPath;
import net.eonz.zversion.layout.InstallationLayout;
import net.eonz.zversion.layout.UserLayout;
import picocli.CommandLine.ArgGroup;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

@Command(name = "zversion", mixinStandardHelpOptions = true, sortOptions = false)
public class MainCommandImpl implements MainCommand {

  private final Optional<Path> defaultInstallationPathOpt;

  private final Optional<Path> defaultUserPathOpt;

  @Inject
  public MainCommandImpl(
      @DefaultInstallationPath Optional<Path> installationPath,
      @DefaultUserPath Optional<Path> userPath) {

    this.defaultInstallationPathOpt = installationPath;
    this.defaultUserPathOpt = userPath;
  }

  @Spec CommandSpec spec;

  @Option(
      names = {"-f", "--force"},
      description = "decompile all selected packages, overwriting existing outputs")
  boolean fullDecompilation = false;

  @Option(
      names = {"-b", "--batch-size"},
      defaultValue = "100",
      paramLabel = "CLASSES",
      description = "target number of classes to decompile at a time, or 0 to disable batching")
  int decompilationBatchSize = 100;

  @Option(
      names = {"--deterministic"},
      negatable = true,
      description = "favor determinism over readability or speed",
      hidden = true)
  boolean deterministicDecompilation = false;

  @Option(names = "--logs", paramLabel = "PATH")
  Optional<Path> debugLog;

  @ArgGroup(heading = "Paths:%n", exclusive = false)
  PathsGroup layout = new PathsGroup();

  @ArgGroup(heading = "Filters:%n", exclusive = false)
  FiltersGroups filters = new FiltersGroups();

  static class PathsGroup {

    @Option(
        names = {"-i", "--input"},
        paramLabel = "PATH",
        description = {
          "specify either an installation directory or the path to a specific projectzomboid.jar file",
          "defaults to ZOMBOID_HOME if set"
        })
    Optional<Path> installationPathOpt;

    @Option(
        names = {"-o", "--output"},
        paramLabel = "PATH",
        description = "zversion repository cache path (defaults to ~/.zversion)")
    Optional<Path> userPathOpt;
  }

  static class FiltersGroups {
    @Option(
        names = {"-I", "--include"},
        paramLabel = "PKG",
        split = ",",
        description = {
          "included packages",
          "/org/example/* -> org.example",
          "/org/example/** -> org.example and descendants"
        })
    List<String> includedPackages =
        new ArrayList<>(List.of("/se/krka/kahlua/**", "/org/luaj/**", "/zombie/**"));

    @Option(
        names = {"-E", "--exclude"},
        paramLabel = "PKG",
        split = ",",
        description = "excluded packages (see --include)")
    List<String> excludedPackages = new ArrayList<>();
  }

  static boolean checkWritable(Path path) {
    if (path == null) return false;
    if (Files.exists(path)) return Files.isWritable(path);
    return checkWritable(path.getParent());
  }

  @Override
  public MainCommandResult call() throws Exception {
    debugLog.ifPresentOrElse(value -> Logging.enableLogging(value), () -> Logging.disableLogging());

    var results = new ResultState();
    return results;
  }

  public Optional<Path> getInputPath() {
    return Optional.ofNullable(layout)
        .flatMap(layoutValue -> layoutValue.installationPathOpt)
        .or(() -> defaultInstallationPathOpt);
  }

  public Optional<Path> getOutputPath() {
    return Optional.ofNullable(layout)
        .flatMap(layoutValue -> layoutValue.userPathOpt)
        .or(() -> defaultUserPathOpt);
  }

  public class ResultState implements MainCommandResult {

    private InstallationLayout installation;
    private UserLayout.UserLayoutImpl user;

    ResultState() {
      this.user = new UserLayout.UserLayoutImpl(getOutputPath().orElseThrow());

      var inputPath = getInputPath().orElseThrow();

      if (Files.isRegularFile(inputPath)) {
        this.installation = new InstallationLayout.JarPath(inputPath);
      } else {
        this.installation = new InstallationLayout.InstallationPath(inputPath);
      }
    }

    @Override
    public InstallationLayout getInstallationLayout() {
      return installation;
    }

    @Override
    public UserLayout getUserLayout() {
      return user;
    }

    @Override
    public boolean getFullDecompilation() {
      return fullDecompilation;
    }

    @Override
    public List<String> getIncludedPackages() {
      return List.copyOf(filters.includedPackages);
    }

    @Override
    public List<String> getExcludedPackages() {
      return List.copyOf(filters.excludedPackages);
    }

    @Override
    public boolean getDeterministicDecompilation() {
      return deterministicDecompilation;
    }

    @Override
    public int getBatchSize() {
      return deterministicDecompilation ? 1 : decompilationBatchSize;
    }
  }
}
