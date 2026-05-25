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
package net.eonz.zversion.app;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.util.FileSize;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.LoggerFactory;

public class Logging {

  public static void disableLogging() {
    // getRootLogger().detachAppender("FILE");
  }

  private static LoggerContext getLoggerContext() {
    LoggerContext lc = (LoggerContext) LoggerFactory.getILoggerFactory();
    return lc;
  }

  private static Logger getRootLogger() {
    return getLoggerContext().getLogger(Logger.ROOT_LOGGER_NAME);
  }

  public static void enableLogging(Path value) {
    if (Files.isDirectory(value)) value = value.resolve("debug.log");
    createLogger(value);
  }

  public static Path variant(Path basis, String variation) {
    var name = basis.getFileName().toString();
    var pivot = name.lastIndexOf(".");

    if (pivot <= 0) {
      return basis.resolveSibling(name + "." + variation);
    } else {
      var ext = name.substring(pivot + 1);
      var basename = name.substring(0, pivot);
      return basis.resolveSibling(basename + "." + variation + "." + ext);
    }
  }

  public static void createLogger(Path logFile) {
    var context = getLoggerContext();

    var appender = new RollingFileAppender<ILoggingEvent>();
    appender.setContext(context);
    appender.setName("FILE");
    appender.setFile(logFile.toString());

    var encoder = new PatternLayoutEncoder();
    encoder.setContext(context);
    encoder.setPattern("%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n%ex");
    encoder.setParent(appender);
    encoder.start();
    appender.setEncoder(encoder);

    var rollingPolicy = new TimeBasedRollingPolicy<ILoggingEvent>();
    rollingPolicy.setContext(context);
    rollingPolicy.setFileNamePattern(variant(logFile, "%d{yyyy-MM-dd}").toString());
    rollingPolicy.setMaxHistory(30);
    rollingPolicy.setTotalSizeCap(new FileSize(1 * FileSize.GB_COEFFICIENT));
    rollingPolicy.setParent(appender);
    rollingPolicy.start();
    appender.setRollingPolicy(rollingPolicy);

    appender.start();
    getRootLogger().addAppender(appender);
  }
}
