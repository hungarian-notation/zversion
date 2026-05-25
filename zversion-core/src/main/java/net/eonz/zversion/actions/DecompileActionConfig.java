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

import java.util.Collection;
import net.eonz.zversion.decompiler.DecompilerLogger;
import net.eonz.zversion.decompiler.PackageFilter;
import net.eonz.zversion.io.PathMatcherGroupPrototype;
import net.eonz.zversion.layout.VersionLayout;

public interface DecompileActionConfig {

  int batchSize();

  default boolean isBatched() {
    return batchSize() > 0;
  }

  boolean isDeterministic();

  boolean isFullDecompilation();

  VersionLayout versionLayout();

  DecompilerLogger logger();

  Collection<PackageFilter> filters();

  default PathMatcherGroupPrototype filterGroup() {
    var group = new PathMatcherGroupPrototype();
    for (var filter : filters()) {
      if (filter.included()) {
        group = group.including(filter.getNormalized());
      } else {
        group = group.excluding(filter.getNormalized());
      }
    }
    return group;
  }
}
