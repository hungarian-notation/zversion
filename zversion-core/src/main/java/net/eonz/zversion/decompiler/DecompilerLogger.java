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
package net.eonz.zversion.decompiler;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.function.Supplier;

public interface DecompilerLogger {

  void log(Level level, String message);

  void log(Level level, String message, Throwable t);

  void log(Level level, Supplier<String> message);

  void log(Level level, Supplier<String> message, Throwable t);

  public class DefaultDecompilerLogger implements DecompilerLogger {

    private final Logger logger;

    /**
     * @param level
     * @param msg
     * @see java.lang.System.Logger#log(java.lang.System.Logger.Level, java.lang.String)
     */
    @Override
    public void log(Level level, String msg) {
      logger.log(level, msg);
    }

    /**
     * @param level
     * @param msgSupplier
     * @see java.lang.System.Logger#log(java.lang.System.Logger.Level, java.util.function.Supplier)
     */
    @Override
    public void log(Level level, Supplier<String> msgSupplier) {
      logger.log(level, msgSupplier);
    }

    /**
     * @param level
     * @param msg
     * @param thrown
     * @see java.lang.System.Logger#log(java.lang.System.Logger.Level, java.lang.String,
     *     java.lang.Throwable)
     */
    @Override
    public void log(Level level, String msg, Throwable thrown) {
      logger.log(level, msg, thrown);
    }

    /**
     * @param level
     * @param msgSupplier
     * @param thrown
     * @see java.lang.System.Logger#log(java.lang.System.Logger.Level, java.util.function.Supplier,
     *     java.lang.Throwable)
     */
    @Override
    public void log(Level level, Supplier<String> msgSupplier, Throwable thrown) {
      logger.log(level, msgSupplier, thrown);
    }

    public DefaultDecompilerLogger() {
      this.logger = System.getLogger(DecompilerLogger.class.getName());
    }
  }
}
