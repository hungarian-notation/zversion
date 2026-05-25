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

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.stream.Stream;
import net.eonz.zversion.copy.FileRelation.FileOperation;
import net.eonz.zversion.io.PathMatcherGroup;
import net.eonz.zversion.io.PathMatcherGroupPrototype;

public class SpecifiedOperationBuilder {

  private final class SpecifiedOperationImpl implements SpecifiedOperation {

    private final Path origin, target;
    private final PathMatcherGroup matcher;
    private final FileOperationType operator;

    /**
     * @param origin
     * @param target
     * @param matcher
     * @param operator
     */
    public SpecifiedOperationImpl(
        Path origin, Path target, PathMatcherGroup matcher, FileOperationType op) {
      this.origin = origin.toAbsolutePath();
      this.target = target.toAbsolutePath();
      this.matcher = matcher;
      this.operator = op;
    }

    public Stream<FileOperation> stream() {

      try {
        return Files.walk(origin)
            .filter(matcher::matches)
            .filter(Files::isRegularFile)
            .map(
                each ->
                    new FileOperationImpl(each, target.resolve(origin.relativize(each)), operator));
      } catch (IOException e) {
        throw new UncheckedIOException(e);
      }
    }

    @Override
    public Path origin() {
      return origin;
    }

    @Override
    public Path target() {
      return target;
    }
  }

  private Path origin;
  private Path target;
  private PathMatcherGroup matcher;
  private FileOperationType op = FileOperationType.COPY;

  public SpecifiedOperationBuilder from(Path origin) {
    this.origin = origin;
    return this;
  }

  public SpecifiedOperationBuilder to(Path target) {
    this.target = target;
    return this;
  }

  public SpecifiedOperationBuilder withMatcher(PathMatcherGroupPrototype matcher) {
    this.matcher = matcher.compile(this.origin.getFileSystem());
    return this;
  }

  public SpecifiedOperationBuilder withOperator(FileOperationType op) {
    this.op = op;
    return this;
  }

  public SpecifiedOperation build() {
    Objects.requireNonNull(origin);
    Objects.requireNonNull(target);
    matcher =
        matcher == null ? PathMatcherGroup.builder().compile(origin.getFileSystem()) : matcher;
    return new SpecifiedOperationImpl(origin, target, matcher, op);
  }
}
