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
package net.eonz.zversion.decompiler;

import java.util.regex.Pattern;
import java.util.stream.Collectors;

public sealed interface PackageFilter {

  String packagePath();

  default String getNormalized() {
    if (packagePath().contains("/")) {
      return packagePath();
    } else {
      return Pattern.compile("[.]")
          .splitAsStream(packagePath())
          // .map(each -> each.matches("[*]+") ? "**" : each)
          .collect(Collectors.joining("/", "/", ""));
    }
  }

  boolean included();

  public record IncludedPackage(String packagePath) implements PackageFilter {
    @Override
    public boolean included() {
      return true;
    }
  }

  public record ExcludedPackage(String packagePath) implements PackageFilter {
    @Override
    public boolean included() {
      return false;
    }
  }
}
