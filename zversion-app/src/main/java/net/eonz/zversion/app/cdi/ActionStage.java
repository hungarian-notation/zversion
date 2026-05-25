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
import com.google.inject.Inject;
import com.google.inject.Provides;
import net.eonz.zversion.GameVersion;
import net.eonz.zversion.PluginsService;
import net.eonz.zversion.actions.DecompileAction;
import net.eonz.zversion.actions.DecompileActionConfig;
import net.eonz.zversion.actions.MediaAction;
import net.eonz.zversion.actions.MediaActionConfig;
import net.eonz.zversion.actions.MediaActionConfig.MediaCopyConfigImpl;
import net.eonz.zversion.actions.StaticAction;
import net.eonz.zversion.actions.StaticActionConfig;
import net.eonz.zversion.actions.StaticActionConfig.StaticCopyActionConfigImpl;
import net.eonz.zversion.app.MainCommand.MainCommandResult;
import net.eonz.zversion.app.decompiler.DecompilerConfigImplementation;
import net.eonz.zversion.decompiler.Decompiler;
import net.eonz.zversion.decompiler.DecompilerLogger;
import net.eonz.zversion.io.PathMatcherGroup;
import net.eonz.zversion.layout.UserLayout;
import net.eonz.zversion.layout.VersionLayout;

public class ActionStage extends AbstractModule {

  private final GameVersion gameVersion;
  private final Decompiler decompiler;

  /**
   * @param gameVersion
   */
  public ActionStage(GameVersion gameVersion, Decompiler decompiler) {
    this.gameVersion = gameVersion;
    this.decompiler = decompiler;
  }

  @Inject
  @Provides
  public VersionLayout getVersionLayout(GameVersion version, UserLayout userLayout) {
    return new VersionLayout.VersionLayoutImpl(userLayout, version);
  }

  @Inject
  @Provides
  public GameVersion getGameVersion() {
    return gameVersion;
  }

  @Inject
  @Provides
  public Decompiler getDecompiler(PluginsService plugins) {
    return decompiler;
  }

  @Inject
  @Provides
  public DecompileActionConfig getDecompilerConfig(
      DecompilerLogger logger, VersionLayout versionLayout, MainCommandResult commandResult) {
    return new DecompilerConfigImplementation(logger, versionLayout, commandResult);
  }

  @Inject
  @Provides
  public DecompileAction getDecompileAction(Decompiler decompiler, DecompileActionConfig config) {
    return new DecompileAction(decompiler, config);
  }

  @Inject
  @Provides
  public MediaActionConfig getMediaActionConfig(
      DecompilerLogger logger, VersionLayout versionLayout) {
    return new MediaCopyConfigImpl(
        versionLayout,
        PathMatcherGroup.builder()
            .including("glob:**/*.txt")
            .including("glob:**/*.lua")
            .including("glob:**/*.json"));
  }

  @Inject
  @Provides
  public MediaAction getMediaAction(MediaActionConfig config) {
    return new MediaAction(config);
  }

  @Inject
  @Provides
  public StaticActionConfig getStaticActionConfig(UserLayout layout) {
    return new StaticCopyActionConfigImpl(layout);
  }

  @Inject
  @Provides
  public StaticAction getStaticAction(StaticActionConfig config) {
    return new StaticAction(config);
  }
}
