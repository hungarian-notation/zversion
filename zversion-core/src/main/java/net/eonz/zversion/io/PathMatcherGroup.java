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
package net.eonz.zversion.io;

import java.nio.file.FileSystem;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

public class PathMatcherGroup implements PathMatcher {

  private Set<PathMatcher> including;
  private Set<PathMatcher> excluding;

  private PathMatcherGroup(Set<PathMatcher> includeSet, Set<PathMatcher> excludeSet) {
    this.including = includeSet;
    this.excluding = excludeSet;
  }

  @Override
  public boolean matches(Path path) {
    boolean meetsPositiveConstraint = including.size() == 0;

    for (var included : including) {
      if (included.matches(path)) {
        meetsPositiveConstraint = true;
        break;
      }
    }

    if (!meetsPositiveConstraint) return false;

    for (var excluded : excluding) {
      if (excluded.matches(path)) {
        return false;
      }
    }

    return true;
  }

  public static PathMatcherGroup compile(
      FileSystem fs, Collection<String> including, Collection<String> excluding) {

    var includeSet =
        including.stream()
            .map(PathMatchers::normalizeSyntax)
            .map(t -> compileMatcher(fs, t))
            .collect(Collectors.toSet());
    var excludeSet =
        excluding.stream()
            .map(PathMatchers::normalizeSyntax)
            .map(t -> compileMatcher(fs, t))
            .collect(Collectors.toSet());

    return new PathMatcherGroup(includeSet, excludeSet);
  }

  private static PathMatcher compileMatcher(FileSystem fs, String t) {
    return new PathMatcher() {
      final PathMatcher impl = fs.getPathMatcher(t);

      @Override
      public boolean matches(Path path) {
        var result = impl.matches(path);
        return result;
      }

      @Override
      public String toString() {
        return "Pattern[" + t + "]";
      }
    };
  }

  public static PathMatcherGroupPrototype builder() {
    return new PathMatcherGroupPrototype();
  }
}
