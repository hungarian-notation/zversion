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

import java.nio.file.Path;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.eonz.functional.OrderedPair;
import net.eonz.functional.either.Either;
import net.eonz.zversion.Action.Success;

public interface FileRelation<R> {

  public interface IndependentRelation<T> {

    OrderedPair<Path, Path> operand();

    Function<OrderedPair<Path, Path>, T> operator();
  }

  public interface DependentRelation<T, U> {
    OrderedPair<Path, Path> operand();

    BiFunction<OrderedPair<Path, Path>, U, T> operator();
  }

  public interface FileOperation extends IndependentRelation<Either<? extends Exception, Success>> {

    FileOperationType type();
  }
}
