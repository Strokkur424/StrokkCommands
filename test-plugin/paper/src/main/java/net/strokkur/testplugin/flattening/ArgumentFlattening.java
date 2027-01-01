/*
 * StrokkCommands - A super simple annotation-based zero-shade Minecraft command API library.
 * Copyright (C) 2027 Strokkur24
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
package net.strokkur.testplugin.flattening;

import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.Literal;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

@Command("flat-args")
@Permission("some.perm.root")
class ArgumentFlattening {

  @Executes
  @Permission("some.perm.1")
  void stringThenInt(CommandSender sender, String string, int i) {

  }

  @Executes
  @Permission("some.perm.2")
  void stringThenFloat(CommandSender sender, String string, float f) {

  }

  @Executes
  @Permission("some.perm.3")
  void stringThenLiteral(CommandSender sender, String string, @Literal String il) {

  }
}
