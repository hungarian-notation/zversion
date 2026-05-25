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
package net.eonz.text;

public class Strings {

  public static String shorten(Object obj, int maxLength) {
    String value = String.valueOf(obj);
    if (value == null) return null;
    if (value.length() <= maxLength) return value;

    return value.substring(0, Math.max(0, maxLength - 3)) + "...";
  }

  public static String shortenLeft(Object obj, int maxLength) {
    String value = String.valueOf(obj);
    if (value == null) return null;
    if (value.length() <= maxLength) return value;

    return "..." + value.substring(value.length() - maxLength + 3);
  }
}
