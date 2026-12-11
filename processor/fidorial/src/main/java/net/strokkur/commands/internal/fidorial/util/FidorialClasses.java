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
package net.strokkur.commands.internal.fidorial.util;

import net.strokkur.jap.code.convert.ConvertToClassType;
import net.strokkur.jap.code.type.CodeTypes;

public interface FidorialClasses extends ConvertToClassType {
  FidorialClasses COMMAND_SOURCE = create("fr.fidorial.command.CommandSource");
  FidorialClasses COMMAND_SENDER = create("fr.fidorial.command.CommandSender");
  FidorialClasses PLAYER = create("fr.fidorial.entity.player.Player");
  FidorialClasses ENTITY = create("fr.fidorial.entity.Entity");

  FidorialClasses COMMANDS = create("fr.fidorial.command.Commands");
  FidorialClasses PLUGIN_CONTEXT = create("fr.fidorial.plugin.PluginContext");

  static FidorialClasses create(String fqn) {
    return () -> CodeTypes.of(fqn);
  }
}
