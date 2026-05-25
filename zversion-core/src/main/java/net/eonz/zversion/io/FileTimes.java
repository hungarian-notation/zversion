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
package net.eonz.zversion.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.util.stream.Stream;

/** Helpers for reading and comparing the modification times of files. */
public class FileTimes {

  public static Instant getTimeLastModified(Path path) {
    BasicFileAttributes attr;
    try {
      attr = Files.readAttributes(path, BasicFileAttributes.class);
    } catch (IOException e) {
      return Instant.MIN;
    }
    var modified = attr.lastModifiedTime().toInstant();
    if (modified.compareTo(Instant.EPOCH) <= 0) modified = attr.creationTime().toInstant();
    return modified;
  }

  public static FileTimeRange getTimeLastModified(Iterable<Path> paths) throws IOException {
    var range = FileTimeRange.create();
    for (var path : paths) {
      if (!Files.exists(path))
        throw new IOException("getTimeLastModified called on non-existing path: " + path);
      range = range.extend(getTimeLastModified(path));
    }
    return range;
  }

  public static FileTimeRange getTimeLastModified(Stream<Path> paths) throws IOException {
    return getTimeLastModified(paths::iterator);
  }

  public static int compareTime(Path a, Path b) {
    return getTimeLastModified(a).compareTo(getTimeLastModified(b));
  }
}
