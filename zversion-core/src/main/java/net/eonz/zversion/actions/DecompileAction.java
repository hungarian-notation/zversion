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
package net.eonz.zversion.actions;

import java.lang.System.Logger.Level;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import net.eonz.functional.either.Either;
import net.eonz.zversion.Action;
import net.eonz.zversion.decompiler.Decompiler;

/**
 * Core action that copies the selected jar file into the appropriate version repository, then
 * decompiles all classes in the packages specified in the configuration.
 */
public class DecompileAction implements Action {

  private final DecompileActionConfig config;
  private final Decompiler decompiler;

  /**
   * @param config
   */
  public DecompileAction(Decompiler decompiler, DecompileActionConfig config) {
    this.config = config;
    this.decompiler = decompiler;
  }

  static System.Logger LOGGER = System.getLogger(DecompileAction.class.getName());

  @Override
  public Either<Exception, Success> execute() {
    try {
      LOGGER.log(
          Level.INFO, () -> "Decompiling v%s".formatted(config.versionLayout().gameVersion()));
      Files.createDirectories(config.versionLayout().versionDirectory());
      Files.copy(
          config.versionLayout().sourceArchivePath(),
          config.versionLayout().versionArchivePath(),
          StandardCopyOption.REPLACE_EXISTING);
      decompiler.execute(config);
      return Either.ofRight(Success.SUCCESS);
    } catch (Exception e) {
      return Either.ofLeft(e);
    }
  }
}
