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
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributeView;
import net.eonz.functional.either.Either;
import net.eonz.zversion.Action.Success;

public class FileUtil {
  static System.Logger LOGGER = System.getLogger(FileUtil.class.getName());

  public static Either<IOException, Success> copy(Path origin, Path destination) {
    assert (!Files.isDirectory(origin));

    try {
      copyOrLinkPrecondition(origin);
      if (!shouldCopy(origin, destination)) return Either.ofRight(Success.SKIPPED);
      doCopy(origin, destination);
      return Either.ofRight(Success.SUCCESS);
    } catch (IOException e) {
      return Either.ofLeft(e);
    }
  }

  public static Either<IOException, Success> link(Path origin, Path destination) {
    assert (!Files.isDirectory(origin));

    try {
      copyOrLinkPrecondition(origin);
      if (!shouldLink(origin, destination)) return Either.ofRight(Success.SKIPPED);
      doLink(origin, destination);
      return Either.ofRight(Success.SUCCESS);
    } catch (IOException e) {
      return Either.ofLeft(e);
    }
  }

  /**
   * Perform tests to check if the dependency relationship A -> B is likely satisfied.
   *
   * @param dependency The path morphism to test.
   * @param expectEquality when true, any proof of inequality is considered a failure.
   *     <p>Set to true when testing copy operations, but false when testing transformer operations.
   * @return A good-faith assessment as to whether {@code b} might still represent a output derived
   *     from {@code a} from a previous execution.
   * @throws IOException If {@code a} does not exist.
   * @throws IOException IFF {@code b} exists: {@link Files#getFileAttributeView(Path, Class,
   *     java.nio.file.LinkOption...)} or subsequent attributes operations throw an exception for
   *     {@code a} or {@code b}
   */
  public static boolean isLooselySatisfied(Path a, Path b, boolean expectEquality)
      throws IOException {

    if (!Files.exists(a)) {
      throw new IOException("origin of dependency pair does not exist");
    }

    if (!Files.exists(b)) return false;

    if (Files.isSameFile(a, b)) return true;

    if (FileTimes.compareTime(a, b) < 0) return false;

    if (expectEquality) {
      var aa = Files.getFileAttributeView(a, BasicFileAttributeView.class).readAttributes();
      var ba = Files.getFileAttributeView(a, BasicFileAttributeView.class).readAttributes();
      if (aa.size() != ba.size()) return false;
    }

    return true;
  }

  private static void copyOrLinkPrecondition(Path origin) {
    if (!Files.exists(origin)) throw new IllegalArgumentException("origin path does not exist");
  }

  private static boolean shouldCopy(Path origin, Path destination) throws IOException {
    copyOrLinkPrecondition(origin);
    if (isLooselySatisfied(origin, destination, true)) return false;
    return true;
  }

  private static void doCopy(Path origin, Path destination) throws IOException {
    Files.deleteIfExists(destination);
    Files.createDirectories(destination.getParent());
    Files.copy(origin, destination, StandardCopyOption.COPY_ATTRIBUTES);
  }

  private static boolean shouldLink(Path origin, Path destination) throws IOException {
    if (!Files.isSymbolicLink(destination)) return true;
    return !Files.isSameFile(origin, destination);
  }

  private static void doLink(Path origin, Path destination) throws IOException {
    Path outAbsolute = destination.toAbsolutePath();
    Path _linkValue;

    try {
      _linkValue = outAbsolute.getParent().relativize(origin);
    } catch (IllegalArgumentException e) {
      _linkValue = origin.toAbsolutePath();
    }

    Path linkValue = _linkValue;

    Files.deleteIfExists(outAbsolute);
    Files.createDirectories(outAbsolute.getParent());
    Files.createSymbolicLink(outAbsolute, linkValue);
  }
}
