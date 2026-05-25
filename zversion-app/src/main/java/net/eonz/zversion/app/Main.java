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

import com.google.inject.Binder;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import java.io.IOException;
import java.lang.System.Logger.Level;
import java.lang.module.ModuleDescriptor;
import java.lang.module.ModuleDescriptor.Version;
import java.util.List;
import java.util.Optional;
import net.eonz.functional.either.Either;
import net.eonz.zversion.Action;
import net.eonz.zversion.GameVersion;
import net.eonz.zversion.PluginsService;
import net.eonz.zversion.actions.DecompileAction;
import net.eonz.zversion.actions.DecompileActionConfig;
import net.eonz.zversion.actions.MediaAction;
import net.eonz.zversion.actions.StaticAction;
import net.eonz.zversion.app.Environment.Variable;
import net.eonz.zversion.app.cdi.ActionStage;
import net.eonz.zversion.app.cdi.CommandStage;
import net.eonz.zversion.app.cdi.Defaults;
import net.eonz.zversion.app.cdi.ExecutionStage;
import net.eonz.zversion.app.cdi.Qualifiers;
import net.eonz.zversion.app.cdi.Stage;
import net.eonz.zversion.decompiler.Decompiler;
import net.eonz.zversion.layout.InstallationLayout;
import net.eonz.zversion.layout.VersionLayout;
import picocli.CommandLine;

public class Main {

  public static record ProcessArguments(List<String> args) implements Stage {
    @Override
    public void configure(Binder binder) {
      binder
          .bind(new TypeLiteral<List<String>>() {})
          .annotatedWith(Qualifiers.Arguments.class)
          .toInstance(args);
    }
  }

  public static final String DEFAULT_APPLICATION_TITLE = "zversion";

  /**
   * Derives the command name and version programmatically.
   *
   * @return version command output
   */
  public static String getVersionHelp() {
    String pattern = "%s %s";
    return pattern.formatted(
        Optional.ofNullable(Main.class.getPackage().getImplementationTitle())
            .orElse(DEFAULT_APPLICATION_TITLE),
        Optional.ofNullable(new Main().getClass().getModule().getDescriptor())
            .flatMap(ModuleDescriptor::version)
            .map(Version::toString)
            .or(() -> Environment.getProperty("jpackage.app-version").map(Variable::value))
            .orElse("<unknown>"));
  }

  public static void main(String[] args) throws Exception {

    Injector injector = Guice.createInjector(new Defaults(), new ProcessArguments(List.of(args)));
    Injector commandInjector = injector.createChildInjector(new CommandStage());
    int resultCode = parseCommand(commandInjector, args);
    if (resultCode != 0) System.exit(resultCode);
  }

  record Exit(int code) {}

  public static int parseCommand(Injector injector, String[] args) {
    var command = injector.getInstance(Key.get(MainCommand.class));
    var commandLine = new CommandLine(command);
    int resultCode = commandLine.execute(args);

    if (commandLine.getParseResult().isUsageHelpRequested()) return 0;

    if (commandLine.getParseResult().isVersionHelpRequested()) {
      System.out.println(getVersionHelp());
      return 0;
    }

    if (resultCode == 0) {
      var executionStage = new ExecutionStage(commandLine.getExecutionResult());
      var executionInjector = injector.createChildInjector(executionStage);
      var actionStage = getActionStage(executionInjector);
      var result =
          actionStage.foldLeft(
              stage -> executeActions(executionInjector.createChildInjector(stage)));

      return result.code;
    } else {
      return resultCode;
    }
  }

  public static Either<Exit, ActionStage> getActionStage(Injector injector) {
    System.Logger LOGGER = System.getLogger(Main.class.getName());
    GameVersion gameVersion;
    Decompiler decompiler;

    try {
      gameVersion = getGameVersion(injector);
      decompiler = getDecompiler(injector);
    } catch (Exception e) {
      LOGGER.log(Level.ERROR, e);
      return Either.ofLeft(new Exit(1));
    }

    return Either.ofRight(new ActionStage(gameVersion, decompiler));
  }

  public static GameVersion getGameVersion(Injector injector) throws IOException {
    var installation = injector.getInstance(InstallationLayout.class);
    var version = GameVersion.getGameVersion(installation.classArchive());
    return version;
  }

  public static Decompiler getDecompiler(Injector injector) {
    return injector
        .getInstance(PluginsService.class)
        .getDecompiler()
        .orElseThrow(
            () -> new RuntimeException("no decompiler implementation available at runtime"));
  }

  public static Exit executeActions(Injector injector) {
    System.Logger LOGGER = System.getLogger(Main.class.getName());

    VersionLayout layout = injector.getInstance(VersionLayout.class);
    DecompileActionConfig decompileConfig = injector.getInstance(DecompileActionConfig.class);

    LOGGER.log(Level.INFO, () -> "Version   : %s".formatted(layout.gameVersion()));
    LOGGER.log(Level.INFO, () -> "Repository: %s".formatted(layout.versionDirectory()));

    decompileConfig
        .filters()
        .forEach(
            filter -> {
              String tag = filter.included() ? "Include" : "Exclude";
              LOGGER.log(Level.INFO, "%-10s: %s".formatted(tag, filter.getNormalized()));
            });

    LOGGER.log(Level.INFO, () -> "".formatted());

    List<Action> actions =
        List.of(
            injector.getInstance(DecompileAction.class),
            injector.getInstance(MediaAction.class),
            injector.getInstance(StaticAction.class));

    for (var action : actions) {
      var actionResult = action.execute();
      boolean ok = actionResult.bifold(e -> onActionException(LOGGER, action, e), () -> true);
      if (!ok) return new Exit(1);
    }

    return new Exit(0);
  }

  private static boolean onActionException(System.Logger LOGGER, Action action, Exception e) {
    LOGGER.log(
        Level.ERROR,
        "%s in %s".formatted(e.getClass().getSimpleName(), action.getClass().getSimpleName()),
        e);
    return false;
  }
}
