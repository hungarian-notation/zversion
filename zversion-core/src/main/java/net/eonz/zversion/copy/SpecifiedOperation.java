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
package net.eonz.zversion.copy;

import java.lang.System.Logger.Level;
import java.nio.file.Path;
import java.util.function.Function;
import java.util.stream.Stream;
import net.eonz.functional.OrderedPair;
import net.eonz.functional.either.Either;
import net.eonz.text.Strings;
import net.eonz.zversion.Action.Success;
import net.eonz.zversion.copy.FileRelation.FileOperation;
import net.eonz.zversion.io.FileUtil;

/**
 * Represents some mapping of files to other files via a {@link FileOperationType}
 *
 * <p>Provides facilities for building such a mapping via {@link SpecifiedOperationBuilder}
 */
public interface SpecifiedOperation extends OrderedPair<Path, Path> {

  static System.Logger LOGGER = System.getLogger(SpecifiedOperation.class.getName());

  public static void execute(Stream<FileOperation> stream) {
    stream.forEach(SpecifiedOperation::execute);
  }

  public static void execute(FileOperation each) {

    var opResult = each.operator().apply(each.operand());

    opResult.ifPresentOrElse(
        e -> {
          var fromShort = Strings.shortenLeft(each.operand().origin(), 80);

          if (e.equals(Success.SKIPPED)) {
            LOGGER.log(Level.TRACE, () -> "skipped existing: %s".formatted(fromShort));
          } else {
            LOGGER.log(Level.DEBUG, () -> "   %8s file: %s".formatted(each.type(), fromShort));
          }
        },
        e -> {
          LOGGER.log(
              Level.ERROR, "exception while working on %s".formatted(each.operand().origin()), e);
        });
  }

  record FileOperationImpl(Path origin, Path target, FileOperationType type)
      implements FileOperation, OrderedPair<Path, Path> {

    @Override
    public OrderedPair<Path, Path> operand() {
      return this;
    }

    @Override
    public Function<OrderedPair<Path, Path>, Either<? extends Exception, Success>> operator() {
      return switch (type) {
        case COPY -> (pair) -> FileUtil.copy(pair.origin(), pair.target());
        case LINK -> (pair) -> FileUtil.link(pair.origin(), pair.target());
      };
    }
  }

  /**
   * Get the individual operations that compose this specification.
   *
   * @return
   */
  Stream<FileOperation> stream();
}
