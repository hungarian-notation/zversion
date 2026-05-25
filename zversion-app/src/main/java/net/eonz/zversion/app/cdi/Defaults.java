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

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import net.eonz.zversion.PluginsService;
import net.eonz.zversion.app.Environment;
import net.eonz.zversion.decompiler.DecompilerLogger;
import net.eonz.zversion.decompiler.DecompilerLogger.DefaultDecompilerLogger;

public class Defaults extends AbstractModule {

  @Provides
  @Qualifiers.DefaultInstallationPath
  public static Optional<Path> getInstallationPath() {
    return Environment.getPaths("ZOMBOID_HOME").findAny();
  }

  @Provides
  @Qualifiers.DefaultUserPath
  public static Optional<Path> getUserPath() {
    return Environment.getPaths("ZVERSION_HOME").findAny().or(Defaults::getUserHomeOutputPath);
  }

  public static Optional<Path> getUserHomeOutputPath() {
    return Environment.getPropertyPath("user.home")
        .filter(Files::isDirectory)
        .map(dir -> dir.resolve(".zversion"));
  }

  @Override
  protected void configure() {
    bind(DecompilerLogger.class).to(DefaultDecompilerLogger.class);
  }

  @Provides
  public PluginsService getPluginsService() {
    return new PluginsService();
  }
}
