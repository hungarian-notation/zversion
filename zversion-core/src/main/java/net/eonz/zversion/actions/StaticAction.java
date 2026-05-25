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

import java.io.IOException;
import java.lang.System.Logger.Level;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.StreamSupport;
import net.eonz.functional.either.Either;
import net.eonz.zversion.Action;
import net.eonz.zversion.copy.FileOperationType;
import net.eonz.zversion.copy.SpecifiedOperation;
import net.eonz.zversion.copy.SpecifiedOperationBuilder;

/**
 * Creates symlinks in each version repository for every file in the {@code .zversion/static}
 * directory.
 */
public class StaticAction implements Action {
  static System.Logger LOGGER = System.getLogger(StaticAction.class.getName());

  private final StaticActionConfig config;

  public StaticAction(StaticActionConfig config) {
    this.config = config;
  }

  public List<Path> enumerateRepos() {
    var root = config.userLayout().repository();

    try {
      return StreamSupport.stream(Files.newDirectoryStream(root).spliterator(), false)
          .filter(each -> Files.isDirectory(each))
          .toList();
    } catch (IOException e) {
      LOGGER.log(Level.ERROR, "error reading version repository directory", e);
      return List.of();
    }
  }

  @Override
  public Either<? extends Exception, Success> execute() {
    LOGGER.log(Level.INFO, () -> "Updating Common Resources");

    try {
      var staticPath = config.userLayout().staticRoot();

      enumerateRepos().stream()
          .forEach(
              each -> {
                var linkSpec =
                    new SpecifiedOperationBuilder()
                        .from(staticPath)
                        .to(each)
                        .withOperator(FileOperationType.LINK)
                        .build();
                SpecifiedOperation.execute(linkSpec.stream());
              });

      return Either.ofRight(Success.SUCCESS);
    } catch (Exception e) {
      return Either.ofLeft(e);
    }
  }
}
