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

import java.util.List;
import java.util.concurrent.Callable;
import net.eonz.zversion.layout.InstallationLayout;
import net.eonz.zversion.layout.UserLayout;

public interface MainCommand extends Callable<MainCommand.MainCommandResult> {

  public interface MainCommandResult {

    InstallationLayout getInstallationLayout();

    UserLayout getUserLayout();

    boolean getFullDecompilation();

    boolean getDeterministicDecompilation();

    public List<String> getIncludedPackages();

    public List<String> getExcludedPackages();

    int getBatchSize();
  }
}
