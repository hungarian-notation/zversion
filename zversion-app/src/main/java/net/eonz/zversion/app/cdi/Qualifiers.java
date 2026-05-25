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
package net.eonz.zversion.app.cdi;

import jakarta.inject.Qualifier;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.nio.file.Path;
import java.util.List;

public interface Qualifiers {

  /** Marks a {@link List}{@code <String>} containing the process arguments. */
  @Qualifier
  @Retention(RetentionPolicy.RUNTIME)
  @interface Arguments {}

  /** Marks a {@link Path} to be used as a default output path. */
  @Qualifier
  @Retention(RetentionPolicy.RUNTIME)
  @interface DefaultUserPath {}

  /** Marks a {@link Path} to be used as a default input path. */
  @Qualifier
  @Retention(RetentionPolicy.RUNTIME)
  @interface DefaultInstallationPath {}
}
