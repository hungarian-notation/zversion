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
package net.eonz.zversion.app.decompiler;

import java.lang.System.Logger.Level;
import java.util.function.Supplier;
import net.eonz.zversion.decompiler.DecompilerLogger;

public class DecompilerLoggerImpl implements DecompilerLogger {

  static System.Logger LOGGER = System.getLogger(DecompilerLogger.class.getName());

  @Override
  public void log(Level level, String message) {
    LOGGER.log(level, message);
  }

  @Override
  public void log(Level level, String message, Throwable t) {
    LOGGER.log(level, message, t);
  }

  @Override
  public void log(Level level, Supplier<String> message) {
    LOGGER.log(level, message);
  }

  @Override
  public void log(Level level, Supplier<String> message, Throwable t) {
    LOGGER.log(level, message, t);
  }
}
