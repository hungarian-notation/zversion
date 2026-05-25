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

import java.time.Duration;
import java.time.Instant;

/** Describes a range of FileTimes. */
public record FileTimeRange(Instant min, Instant max) {

  public FileTimeRange extend(Instant next) {
    boolean extendMin = next.isBefore(this.min);
    boolean extendMax = next.isAfter(this.max);
    Instant min = extendMin ? next : this.min;
    Instant max = extendMax ? next : this.max;
    return extendMin || extendMax ? new FileTimeRange(min, max) : this;
  }

  public static FileTimeRange create() {
    return new FileTimeRange(Instant.MAX, Instant.MIN);
  }

  public static FileTimeRange create(Instant initial) {
    return new FileTimeRange(initial, initial);
  }

  public boolean isEmpty() {
    return min.isAfter(max);
  }

  public boolean isBefore(Instant other) {
    return endsBefore(other);
  }

  public boolean isAfter(Instant other) {
    return startsAfter(other);
  }

  public boolean startsBefore(Instant other) {
    return (!isEmpty()) && min.isBefore(other);
  }

  public boolean endsBefore(Instant other) {
    return (!isEmpty()) && max.isBefore(other);
  }

  public boolean startsAfter(Instant other) {
    return (!isEmpty()) && min.isAfter(other);
  }

  public boolean endsAfter(Instant other) {
    return (!isEmpty()) && max.isAfter(other);
  }

  public boolean contains(Instant other) {
    return (!isEmpty()) && (!other.isBefore(min)) && (!other.isAfter(max));
  }

  public Duration getDuration() {
    return isEmpty() ? Duration.ZERO : Duration.between(min, max);
  }
}
