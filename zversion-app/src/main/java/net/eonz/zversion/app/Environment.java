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

import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Wraps {@code System.getProperty} and {@code System.getenv} in a functional interface. */
public class Environment {

  public static final String fileSeparator = System.getProperty("file.separator");

  public static final String pathSeparator = System.getProperty("path.separator");

  public static final Pattern pathSeparatorPattern = Pattern.compile(Pattern.quote(pathSeparator));

  public static enum Type {
    ENVIRONMENT_VARIABLE,
    PROPERTY
  }

  public static record Variable(Type type, String name, String value) {

    public Stream<Path> asPaths() {
      return pathSeparatorPattern
          .splitAsStream(value)
          .map(String::trim)
          .filter(Predicate.not(String::isBlank))
          .map(Path::of);
    }

    public Optional<Path> asPath() {
      return asPaths().findFirst();
    }

    public Stream<Path> asPaths(Predicate<Path> matcher) {
      return asPaths().filter(matcher);
    }
  }

  public static Stream<Variable> getVariables() {
    return System.getenv().entrySet().stream()
        .map(each -> new Variable(Type.ENVIRONMENT_VARIABLE, each.getKey(), each.getValue()));
  }

  public static Optional<String> getValue(String name) {
    return Optional.ofNullable(System.getenv(name));
  }

  public static Optional<Variable> getVariable(String name) {
    return getValue(name).map(value -> new Variable(Type.ENVIRONMENT_VARIABLE, name, value));
  }

  public static Optional<String> getPropertyValue(String name) {
    return Optional.ofNullable(System.getProperty(name));
  }

  public static Optional<Variable> getProperty(String name) {
    return getPropertyValue(name).map(value -> new Variable(Type.PROPERTY, name, value));
  }

  public static Stream<Path> getPaths(String name) {
    return getVariable(name).stream().flatMap(Variable::asPaths);
  }

  public static Optional<Path> getPath(String name) {
    return getPaths(name).findFirst();
  }

  public static Stream<Path> getPropertyPaths(String name) {
    return getProperty(name).stream().flatMap(Variable::asPaths);
  }

  public static Optional<Path> getPropertyPath(String name) {
    return getPropertyPaths(name).findFirst();
  }
}
