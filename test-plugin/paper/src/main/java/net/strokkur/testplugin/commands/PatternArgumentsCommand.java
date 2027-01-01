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
package net.strokkur.testplugin.commands;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import org.bukkit.command.CommandSender;
import org.intellij.lang.annotations.Pattern;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("patterns")
class PatternArgumentsCommand {

  @Executes("any-unicode")
  void anyUnicode(CommandSender sender, @Pattern("[^ ]+") String name, @StringArg(GREEDY) String message) {
    sender.sendRichMessage(
      "<yellow><name></yellow> <dark_gray>»</dark_gray> <message>",
      Placeholder.unparsed("name", name),
      Placeholder.unparsed("message", message)
    );
  }

  @Executes("chunky-radius")
  void chunkyRadius(CommandSender sender, @Pattern("\\d{1,9}(c?)") String radius) {
    sender.sendRichMessage(
      "<yellow><name></yellow> <dark_gray>»</dark_gray> <message>",
      Placeholder.unparsed("name", "Chunky"),
      Placeholder.unparsed("message", "You picked a radius of " + toInt(radius) + " blocks!")
    );
  }

  private int toInt(String radius) {
    if (radius.endsWith("c")) {
      return Integer.parseInt(radius.substring(0, radius.length() - 1)) * 16;
    } else {
      return Integer.parseInt(radius);
    }
  }
}
