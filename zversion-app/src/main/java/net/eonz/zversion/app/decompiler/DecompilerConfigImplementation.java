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
package net.eonz.zversion.app.decompiler;

import java.lang.System.Logger.Level;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.eonz.zversion.actions.DecompileActionConfig;
import net.eonz.zversion.app.MainCommand;
import net.eonz.zversion.app.MainCommand.MainCommandResult;
import net.eonz.zversion.decompiler.DecompilerLogger;
import net.eonz.zversion.decompiler.PackageFilter;
import net.eonz.zversion.layout.VersionLayout;

public final class DecompilerConfigImplementation implements DecompileActionConfig {
  private final DecompilerLogger logger;
  private final VersionLayout versionLayout;
  private MainCommandResult commandResult;

  public DecompilerConfigImplementation(
      DecompilerLogger logger,
      VersionLayout versionLayout,
      MainCommand.MainCommandResult commandResult) {
    this.logger = logger;
    this.versionLayout = versionLayout;
    this.commandResult = commandResult;
  }

  @Override
  public DecompilerLogger logger() {
    return logger;
  }

  @Override
  public VersionLayout versionLayout() {
    return versionLayout;
  }

  @Override
  public String toString() {
    StringBuilder builder = new StringBuilder();
    builder.append("DecompilerConfig[logger=");
    builder.append(logger);
    builder.append(", versionLayout=");
    builder.append(versionLayout);
    builder.append("]");
    return builder.toString();
  }

  @Override
  public Collection<PackageFilter> filters() {

    List<PackageFilter> x = new ArrayList<>();

    for (var filter : commandResult.getIncludedPackages()) {
      var nextFilter = new PackageFilter.IncludedPackage(filter);
      LOGGER.log(Level.DEBUG, () -> "adding IncludedPackage: %s".formatted(nextFilter));
      x.add(nextFilter);
    }

    for (var filter : commandResult.getExcludedPackages()) {
      var nextFilter = new PackageFilter.ExcludedPackage(filter);
      LOGGER.log(Level.DEBUG, () -> "adding ExcludedPackage: %s".formatted(nextFilter));
      x.add(nextFilter);
    }

    return x;
  }

  static System.Logger LOGGER = System.getLogger(DecompilerConfigImplementation.class.getName());

  @Override
  public boolean isDeterministic() {
    return commandResult.getDeterministicDecompilation();
  }

  @Override
  public boolean isFullDecompilation() {
    return commandResult.getFullDecompilation();
  }

  @Override
  public int batchSize() {
    return commandResult.getBatchSize();
  }
}
