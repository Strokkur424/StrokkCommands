/*
 * StrokkCommands - A super simple annotation based zero-shade Paper command API library.
 * Copyright (C) 2025 Strokkur24
 *
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 2.1 of the License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library; if not, see <https://www.gnu.org/licenses/>.
 */
package net.strokkur.testplugin.fidorial;

import fr.fidorial.plugin.Plugin;
import fr.fidorial.plugin.PluginContext;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public class TestPluginFidorial implements Plugin {
  private @Nullable PluginContext ctx;

  @Override
  public void onLoad(PluginContext context) {
    this.ctx = context;
  }

  @Override
  public void onEnable() {
    PrimitiveCommandBrigadier.register(this.ctx());
    PatternCommandBrigadier.register(this.ctx());
    ComplexCommandBrigadier.register(this.ctx());
  }

  public PluginContext ctx() {
    return Objects.requireNonNull(this.ctx, "no context set");
  }
}
