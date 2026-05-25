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
package net.eonz.zversion.decompiler.util;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.System.Logger.Level;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.FileSystems;
import java.nio.file.FileVisitResult;
import java.nio.file.FileVisitor;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.eonz.zversion.io.PathMatcherGroup;
import net.eonz.zversion.io.PathMatcherGroupPrototype;

public class JavaArchive {

  static System.Logger LOGGER = System.getLogger(JavaArchive.class.getName());

  private final Path path;
  private PathMatcherGroupPrototype protoMatcher;

  /**
   * @param path
   */
  public JavaArchive(Path path, PathMatcherGroupPrototype matcher) {
    this.path = path;
    this.protoMatcher = matcher;
  }

  /**
   * @param path
   */
  public JavaArchive(Path path) {
    this(path, PathMatcherGroup.builder());
  }

  public static record ArchivePackage(String packageName, Collection<ArchiveClass> classes)
      implements Comparable<ArchivePackage> {

    @Override
    public int compareTo(ArchivePackage o) {
      return packageName.compareTo(o.packageName);
    }
  }

  public static record ArchiveClass(String packageName, String internalName)
      implements Comparable<ArchiveClass> {

    public ArchiveClass {
      assert (packageName.startsWith("/"));
      assert (!packageName.endsWith("/"));
      assert (!internalName.endsWith(".class"));
    }

    @Override
    public int compareTo(ArchiveClass o) {
      int comparison = packageName.compareTo(o.packageName);
      if (comparison == 0) comparison = internalName.compareTo(o.internalName);
      return comparison;
    }

    /**
     * A nest class is the top level class of a nest, i.e. the ultimate parent of anonymous and
     * inner classes.
     *
     * @return
     */
    public String getNest() {
      int radix = internalName.indexOf("$");
      if (radix == -1) {
        return internalName;
      } else {
        return internalName.substring(0, radix);
      }
    }

    public Path getSourcePath(Path root) {
      return root.resolve(packageName.substring(1)).resolve(getNest() + ".java");
    }
  }

  public Collection<String> enumeratePackages() {
    return enumerate().stream()
        .map(each -> each.packageName)
        .collect(Collectors.toCollection(TreeSet::new));
  }

  public Collection<ArchiveClass> enumerateClasses() {
    return enumerate().stream()
        .flatMap(value -> value.classes().stream())
        .collect(Collectors.toCollection(TreeSet::new));
  }

  public Collection<ArchivePackage> enumerate() {

    var uri = path.toUri();
    URI jarUri;

    try {
      jarUri = new URI("jar:file", uri.getSchemeSpecificPart(), null);
    } catch (URISyntaxException e) {
      LOGGER.log(Level.ERROR, "", e);
      e.printStackTrace();
      throw new RuntimeException(e);
    }

    HashMap<String, ArchivePackage> packages = new HashMap<>();

    try (var jarFs = FileSystems.newFileSystem(jarUri, Map.<String, Object>of())) {
      var roots = StreamSupport.stream(jarFs.getRootDirectories().spliterator(), false).toList();

      var packageFilterMatcher = protoMatcher.compile(jarFs);
      var classFileMatcher =
          new PathMatcherGroupPrototype().including("regex:.*class$").compile(jarFs);

      roots.stream()
          .forEach(
              rootPath -> {
                try {
                  Files.walkFileTree(
                      rootPath,
                      new FileVisitor<Path>() {

                        @Override
                        public FileVisitResult preVisitDirectory(
                            Path dir, BasicFileAttributes attrs) {
                          return FileVisitResult.CONTINUE;
                        }

                        @Override
                        public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                          if (packageFilterMatcher.matches(file)
                              && classFileMatcher.matches(file)) {
                            String packageName = file.getParent().toString();
                            String className = file.getFileName().toString();

                            if (!className.endsWith(".class")) {
                              if (classFileMatcher.matches(file)
                                  && !file.toString().endsWith(".class")) {
                                LOGGER.log(
                                    Level.ERROR, () -> "matcher2 matches %s".formatted(file));
                              }

                              throw new RuntimeException("bad class name: " + className);
                            } else {
                              className = className.substring(0, className.length() - 6);
                            }

                            var packageRecord =
                                packages.computeIfAbsent(
                                    packageName,
                                    (_) -> {
                                      return new ArchivePackage(packageName, new TreeSet<>());
                                    });

                            packageRecord.classes().add(new ArchiveClass(packageName, className));
                          }

                          return FileVisitResult.CONTINUE;
                        }

                        @Override
                        public FileVisitResult visitFileFailed(Path file, IOException exc) {
                          return FileVisitResult.CONTINUE;
                        }

                        @Override
                        public FileVisitResult postVisitDirectory(Path dir, IOException exc) {
                          return FileVisitResult.CONTINUE;
                        }
                      });
                } catch (IOException e) {
                  LOGGER.log(Level.ERROR, "", e);
                  throw new UncheckedIOException(e);
                }
              });

      return packages.values().stream().collect(Collectors.toCollection(TreeSet::new));
    } catch (Exception e) {
      LOGGER.log(Level.ERROR, "", e);
      throw new RuntimeException(e);
    }
  }
}
