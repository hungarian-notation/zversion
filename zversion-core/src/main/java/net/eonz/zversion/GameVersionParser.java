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
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.FieldModel;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.constantpool.IntegerEntry;
import java.lang.classfile.instruction.ConstantInstruction.ArgumentConstantInstruction;
import java.lang.classfile.instruction.NewObjectInstruction;
import java.net.URI;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;
import org.semver4j.Semver;

public class GameVersionParser {
  static System.Logger LOGGER = System.getLogger(GameVersionParser.class.getName());

  public static final String CLASS_INIT = "<clinit>";

  public static Optional<Semver> parseClassfileVersion(Path zomboidJarPath) throws IOException {
    Map<String, String> env = new HashMap<>();
    URI jarUri = URI.create("jar:file:" + zomboidJarPath.toUri().getPath());

    try (FileSystem fs = FileSystems.newFileSystem(jarUri, env)) {
      var c = ClassFile.of().parse(fs.getPath("zombie", "core", "Core.class"));

      int buildVersionValue;

      try {
        var buildVersion = findAttribute(c, "buildVersion").orElseThrow();
        buildVersionValue =
            ((IntegerEntry)
                    (buildVersion
                        .findAttribute(Attributes.constantValue())
                        .orElseThrow()
                        .constant()))
                .intValue();
      } catch (Exception e) {
        throw new IllegalStateException(
            "`error reading from public static int buildVersion` field in zombie.core.Core");
      }

      var init = findMethod(c, CLASS_INIT).orElseThrow();
      var initCode = init.code().orElseThrow();
      var ops = initCode.elementList();
      var opIndex =
          IntStream.range(0, ops.size())
              .filter(
                  i -> {
                    var op = ops.get(i);
                    if (op instanceof NewObjectInstruction newOp
                        && newOp.className().asInternalName().equals("zombie/core/GameVersion")) {
                      return true;
                    }
                    return false;
                  })
              .findAny()
              .orElseThrow(() -> new RuntimeException("can't find GameVersion ctor in cinit"));

      var op_1 = (Instruction) ops.get(opIndex + 1);
      var op_2 = (ArgumentConstantInstruction) ops.get(opIndex + 2);
      var op_3 = (ArgumentConstantInstruction) ops.get(opIndex + 3);

      assert op_1.opcode().equals(Opcode.DUP);
      assert op_2.opcode().equals(Opcode.BIPUSH) || op_2.opcode().equals(Opcode.SIPUSH);
      assert op_3.opcode().equals(Opcode.BIPUSH);

      return Optional.of(
          Semver.create(op_2.constantValue(), op_3.constantValue(), buildVersionValue));
    }
  }

  private static Optional<FieldModel> findAttribute(ClassModel clazz, String name) {
    return clazz.fields().stream()
        .filter(field -> field.fieldName().stringValue().equals(name))
        .findFirst();
  }

  private static Optional<MethodModel> findMethod(ClassModel clazz, String name) {
    return clazz.methods().stream()
        .filter(m -> m.methodName().stringValue().equals(name))
        .findFirst();
  }
}
