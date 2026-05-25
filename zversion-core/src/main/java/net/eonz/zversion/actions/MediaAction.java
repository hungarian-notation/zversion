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
import net.eonz.functional.either.Either;
import net.eonz.zversion.Action;
import net.eonz.zversion.copy.SpecifiedOperation;
import net.eonz.zversion.copy.SpecifiedOperationBuilder;

/** Copies files from a media folder that is sibling to the currently selected zomboid JAR file. */
public class MediaAction implements Action {
  static System.Logger LOGGER = System.getLogger(MediaAction.class.getName());

  private final MediaActionConfig config;

  /**
   * @param config
   */
  public MediaAction(MediaActionConfig config) {
    this.config = config;
  }

  @Override
  public Either<? extends Exception, Success> execute() {
    var mediaPathOpt = config.versionLayout().sourceMediaPath();

    if (mediaPathOpt.isEmpty()) {
      LOGGER.log(Level.INFO, "No relevant media folder to copy from.");
      return Either.ofRight(Success.SKIPPED);
    }

    var mediaPath = mediaPathOpt.orElseThrow();
    var outputPath = config.versionLayout().versionMediaPath();

    try {
      if (Files.isSameFile(mediaPath, outputPath)) {
        LOGGER.log(Level.INFO, "Skipping Media: Input and output paths are the same directory.");
        return Either.ofRight(Success.SKIPPED);
      }

      LOGGER.log(
          Level.INFO,
          () -> "Copying Media for v%s".formatted(config.versionLayout().gameVersion()));

      var copySpec =
          new SpecifiedOperationBuilder()
              .from(mediaPath)
              .to(config.versionLayout().versionMediaPath())
              .withMatcher(config.matcher())
              .build();

      SpecifiedOperation.execute(copySpec.stream());

      return Either.ofRight(Success.SUCCESS);
    } catch (Exception e) {
      return Either.ofLeft(new RuntimeException("exception in MediaCopyAction", e));
    }
  }
}
