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
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.eonz.functional.Walk;

/** */
public class PathMatcherGroupPrototype {

  static System.Logger LOGGER = System.getLogger(PathMatcherGroupPrototype.class.getName());

  private PathMatcherGroupPrototype parent;
  private Set<String> include;
  private Set<String> exclude;

  PathMatcherGroupPrototype(
      PathMatcherGroupPrototype parent, Set<String> include, Set<String> exclude) {
    this.parent = parent;
    this.include = include;
    this.exclude = exclude;
  }

  PathMatcherGroupPrototype(Set<String> include, Set<String> exclude) {
    this.parent = null;
    this.include = Set.copyOf(include);
    this.exclude = Set.copyOf(exclude);
  }

  public PathMatcherGroupPrototype() {
    this.include = Collections.emptySet();
    this.exclude = Collections.emptySet();
  }

  public PathMatcherGroupPrototype including(String expression) {
    return new PathMatcherGroupPrototype(this, Set.of(expression), Collections.emptySet());
  }

  public PathMatcherGroupPrototype excluding(String expression) {
    return new PathMatcherGroupPrototype(this, Collections.emptySet(), Set.of(expression));
  }

  public Set<String> getIncludes() {
    Set<String> collector = new HashSet<>();
    Walk.aggregate(this, node -> node.parent, node -> node.include.stream(), collector::add);
    return collector;
  }

  public Set<String> getExcludes() {
    Set<String> collector = new HashSet<>();
    Walk.aggregate(this, node -> node.parent, node -> node.exclude.stream(), collector::add);
    return collector;
  }

  public PathMatcherGroup compile(FileSystem fs) {
    Set<String> includes = getIncludes();
    Set<String> excludes = getExcludes();
    return PathMatcherGroup.compile(fs, includes, excludes);
  }

  /**
   * @return the parent
   */
  public Optional<PathMatcherGroupPrototype> getParent() {
    return Optional.ofNullable(parent);
  }
}
