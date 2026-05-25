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
package net.eonz.zversion.layout;

import jakarta.inject.Inject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import net.eonz.reflect.Component;
import net.eonz.zversion.GameVersion;

/** Describes the directory structure of a specific version's repository. */
public interface VersionLayout {

  public record VersionLayoutImpl(UserLayout userLayout, GameVersion gameVersion)
      implements VersionLayout {
    @Inject
    public VersionLayoutImpl {}

    @Component
    public String archiveFileName() {
      return gameVersion().getArchivePath().getFileName().toString();
    }

    @Component
    public String archiveBaseName() {
      var filename = archiveFileName();
      var pivot = filename.lastIndexOf(".");
      if (pivot >= 0) {
        return filename.substring(0, pivot);
      } else {
        return filename;
      }
    }

    @Component
    public String versionName() {
      var semver = gameVersion().getSemver();
      var major = semver.getMajor();
      var minor = semver.getMinor();
      var build = semver.getPatch();
      return String.format("%s-%d.%d.%d", archiveBaseName(), major, minor, build);
    }

    @Component
    public Path versionDirectory() {
      return userLayout().repository().resolve(versionName());
    }

    @Component
    public Path versionSourcePath() {
      return versionDirectory().resolve("src");
    }

    @Component
    public Path versionArchivePath() {
      return versionDirectory().resolve(archiveFileName());
    }

    @Override
    public Path sourceArchivePath() {
      return gameVersion.getArchivePath();
    }

    @Override
    public Optional<Path> sourceMediaPath() {
      var media = gameVersion.getArchivePath().resolveSibling("media");

      if (Files.isDirectory(media)) {
        return Optional.of(media);
      } else {
        return Optional.empty();
      }
    }

    @Override
    public Path versionMediaPath() {
      return versionDirectory().resolve("media");
    }
  }

  @Component
  UserLayout userLayout();

  @Component
  GameVersion gameVersion();

  @Component
  String archiveFileName();

  @Component
  Path versionDirectory();

  @Component
  Path versionSourcePath();

  @Component
  Path versionArchivePath();

  Path sourceArchivePath();

  Optional<Path> sourceMediaPath();

  Path versionMediaPath();
}
