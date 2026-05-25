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
package net.eonz.reflect;

import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.SequencedMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Quick and dirty utility for dumping the properties of records, beans, or types with accessors
 * decorated with @Component.
 *
 * <p>This implementation is not optimized. It is only for use in lazily evaluated logs of severity
 * WARNING or higher.
 */
public class Components {

  public static boolean isPublic(int modifier) {
    return (Modifier.PUBLIC & modifier) == Modifier.PUBLIC;
  }

  public static boolean isStatic(int modifier) {
    return (Modifier.STATIC & modifier) == Modifier.STATIC;
  }

  public static boolean isInstance(int modifier) {
    return (Modifier.STATIC & modifier) == 0;
  }

  private final SequencedMap<String, Function<Object, Object>> accessors;

  public Components(Class<?> host) {
    LinkedHashMap<String, Function<Object, Object>> accessors = new LinkedHashMap<>();

    Optional.ofNullable(host.getRecordComponents()).stream()
        .flatMap(Stream::of)
        .forEachOrdered(
            each ->
                accessors.put(
                    each.getName(),
                    obj -> {
                      try {
                        return each.getAccessor().invoke(obj);
                      } catch (InvocationTargetException | IllegalAccessException e) {
                        return null;
                      }
                    }));

    Stream.of(host.getMethods())
        .filter(each -> each.isAnnotationPresent(Component.class))
        .filter(each -> each.getParameterCount() == 0)
        .filter(each -> isPublic(each.getModifiers()))
        .filter(each -> isInstance(each.getModifiers()))
        .forEachOrdered(
            each -> {
              accessors.put(
                  each.getName(),
                  obj -> {
                    try {
                      return each.invoke(obj);
                    } catch (InvocationTargetException | IllegalAccessException e) {
                      return null;
                    }
                  });
            });

    BeanInfo info;

    try {
      info = Introspector.getBeanInfo(host);

      Stream.of(info.getPropertyDescriptors())
          .filter(pd -> pd.getReadMethod() != null)
          .filter(pd -> !"class".equals(pd.getName()))
          .forEach(
              each ->
                  accessors.put(
                      each.getName(),
                      obj -> {
                        try {
                          return each.getReadMethod().invoke(obj);
                        } catch (IllegalAccessException | InvocationTargetException e) {
                          return null;
                        }
                      }));
    } catch (IntrospectionException e) {
      e.printStackTrace();
    }

    this.accessors = Collections.unmodifiableSequencedMap(accessors);
  }

  public List<String> names() {
    return accessors.sequencedKeySet().stream().toList();
  }

  public Stream<Entry<String, Function<Object, Object>>> entries() {
    return accessors.sequencedEntrySet().stream();
  }

  public static <T> String toString(T recordLike, Class<?> asClass, boolean format) {
    Components info = new Components(asClass);

    ArrayList<String> contents = new ArrayList<>();
    info.entries()
        .forEachOrdered(
            each -> {
              try {
                String key = each.getKey();
                Object value = each.getValue().apply(recordLike);
                contents.add(String.format("%s=%s", key, value));
              } catch (Exception e) {
              }
            });

    return contents.stream()
        .collect(
            Collectors.joining(
                format && contents.size() > 1 ? ",\n\t" : ", ",
                recordLike.getClass().getSimpleName()
                    + (format && contents.size() > 1 ? "[\n\t" : "["),
                "]"));
  }

  public static <T> String toString(T recordLike, Class<?> asClass) {
    return toString(recordLike, asClass, false);
  }

  public static <T> String toString(T recordLike, boolean format) {
    return toString(recordLike, recordLike.getClass(), format);
  }

  public static <T> String toString(T recordLike) {
    return toString(recordLike, false);
  }
}
