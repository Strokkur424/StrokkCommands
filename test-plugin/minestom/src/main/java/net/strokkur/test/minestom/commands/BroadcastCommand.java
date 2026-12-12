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
package net.strokkur.test.minestom.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.minestom.server.MinecraftServer;
import net.minestom.server.command.CommandSender;
import net.minestom.server.entity.Player;
import net.minestom.server.item.ItemStack;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("broadcast")
@Aliases("bc")
class BroadcastCommand {

  @Executes("message")
  void broadcast(@StringArg(GREEDY) String message) {
    MinecraftServer.getConnectionManager().getOnlinePlayers().forEach(
      player -> player.sendMessage(Component.textOfChildren(
        Component.text("BROADCAST", NamedTextColor.RED, TextDecoration.BOLD),
        Component.text(" » ", NamedTextColor.DARK_GRAY),
        Component.text(message)
      ))
    );
  }

  @Executes("kill-all")
  void killAll(CommandSender sender) {
    MinecraftServer.getConnectionManager().getOnlinePlayers().forEach(Player::kill);
    sender.sendMessage(Component.text("Successfully killed all players.", NamedTextColor.AQUA));
  }

  @Executes("give-item")
  void giveItem(CommandSender sender, ItemStack item) {
    MinecraftServer.getConnectionManager().getOnlinePlayers().forEach(
      p -> {
        p.getInventory().addItemStack(item);
        p.sendMessage(Component.textOfChildren(
          Component.text("You were given a "),
          Component.translatable(item.material()).hoverEvent(item),
          Component.text(" by "),
          sender instanceof Player sp ? sp.getName() : Component.text("CONSOLE")
        ));
      }
    );
    sender.sendMessage(
      Component.text("Everyone was given a ")
        .append(Component.translatable(item.material()).hoverEvent(item))
        .append(Component.text(" successfully."))
    );
  }
}
