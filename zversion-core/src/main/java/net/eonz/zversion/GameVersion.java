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
package net.eonz.zversion;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import net.eonz.reflect.Component;
import org.semver4j.Semver;

public class GameVersion {

  static final System.Logger LOGGER = System.getLogger(GameVersion.class.getSimpleName());
  public static final String CLASS_INIT = "<clinit>";

  public static GameVersion getGameVersion(Path zomboidJarPath) throws IOException {
    Optional<Semver> parsed = GameVersionParser.parseClassfileVersion(zomboidJarPath);
    return new GameVersion(parsed.orElse(Semver.ZERO), zomboidJarPath);
  }

  private final Optional<Semver> version;
  private final Path archivePath;

  /**
   * @return the archivePath
   */
  @Component
  public Path getArchivePath() {
    return archivePath;
  }

  /**
   * @param version
   */
  public GameVersion(Semver version, Path archivePath) {
    this.version = Optional.ofNullable(version);
    this.archivePath = archivePath;
  }

  /**
   * @return the version
   */
  @Component
  public Semver getSemver() {
    return version.orElseGet(() -> Semver.ZERO);
  }

  @Override
  public String toString() {
    return getSemver().toString();
  }
}
