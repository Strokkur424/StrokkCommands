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
package net.strokkur.commands.internal.minestom.util;

import net.strokkur.jap.code.convert.ConvertToClassType;
import net.strokkur.jap.code.type.CodeTypes;

@FunctionalInterface
public interface MinestomClasses extends ConvertToClassType {

  MinestomClasses MINECRAFT_SERVER = of("net.minestom.server.MinecraftServer");

  MinestomClasses COMMAND = of("net.minestom.server.command.builder.Command");
  MinestomClasses COMMAND_MANAGER = of("net.minestom.server.command.CommandManager");

  MinestomClasses ARGUMENT = of("net.minestom.server.command.builder.arguments.Argument");
  MinestomClasses ARGUMENT_TYPE = of("net.minestom.server.command.builder.arguments.ArgumentType");
  MinestomClasses ARGUMENT_LITERAL = of("net.minestom.server.command.builder.arguments.ArgumentLiteral");

  MinestomClasses COMMAND_SENDER = of("net.minestom.server.command.CommandSender");
  MinestomClasses COMMAND_CONTEXT = of("net.minestom.server.command.builder.CommandContext");

  static MinestomClasses of(String fqn) {
    return () -> CodeTypes.of(fqn);
  }
}
