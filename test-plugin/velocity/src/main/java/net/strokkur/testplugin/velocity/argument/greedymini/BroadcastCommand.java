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
package net.strokkur.testplugin.velocity.argument.greedymini;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.velocity.arguments.CustomArg;

@Command("gbroadcast")
class BroadcastCommand {
  private final ProxyServer server;

  BroadcastCommand(ProxyServer server) {
    this.server = server;
  }

  @Executes
  void run(CommandSource source, @CustomArg(GreedyMiniArgument.class) Component message) {
    final Component name = source instanceof Player player
      ? Component.text(player.getUsername(), NamedTextColor.RED)
      : Component.text("Server", NamedTextColor.DARK_RED);

    this.server.sendMessage(name
      .append(Component.text(" » ", NamedTextColor.DARK_GRAY))
      .append(message)
    );
  }
}
