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
import net.eonz.zversion.app.MainCommand;
import net.eonz.zversion.app.MainCommand.MainCommandResult;
import net.eonz.zversion.layout.InstallationLayout;
import net.eonz.zversion.layout.UserLayout;

public class ExecutionStage extends AbstractModule {

  private final MainCommandResult results;

  /**
   * @param command
   * @param results
   */
  public ExecutionStage(MainCommand.MainCommandResult results) {
    this.results = results;
  }

  @Provides
  public MainCommandResult getMainCommandResult() {
    return results;
  }

  @Provides
  public InstallationLayout getInstallationLayout() {
    return results.getInstallationLayout();
  }

  @Provides
  public UserLayout getUserLayout() {
    return results.getUserLayout();
  }
}
