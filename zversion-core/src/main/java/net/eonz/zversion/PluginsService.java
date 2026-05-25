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

import java.util.Optional;
import java.util.ServiceLoader;
import java.util.ServiceLoader.Provider;
import java.util.stream.Stream;
import net.eonz.zversion.decompiler.Decompiler;

public class PluginsService {

  public Stream<Plugin> stream() {
    return ServiceLoader.load(Plugin.class).stream().map(Provider::get);
  }

  public Stream<Decompiler> getDecompilers() {
    return stream().flatMap(each -> each.getDecompiler().stream());
  }

  public Optional<Decompiler> getDecompiler() {
    return getDecompilers().findFirst();
  }
}
