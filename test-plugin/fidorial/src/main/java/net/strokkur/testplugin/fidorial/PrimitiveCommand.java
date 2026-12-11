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

import fr.fidorial.command.CommandSender;
import fr.fidorial.entity.player.Player;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.IntArg;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.arguments.StringArgType;
import net.strokkur.commands.fidorial.DefaultToExecutor;
import net.strokkur.commands.fidorial.Executor;

@Command("some-test")
@Aliases({"test-1", "test-2"})
public class PrimitiveCommand {

  @Executes
  void runCommand(CommandSender sender) {
    sender.sendMessage(Component.text("Hey"));
  }

  @Executes("some-literal")
  void runLiteralCommand(CommandSender sender) {
    sender.sendMessage(Component.text("Yeah this works"));
  }

  @Executes("args")
  void runArgs(CommandSender sender, @IntArg(min = 0) int value, @StringArg(StringArgType.GREEDY) String message) {
    sender.sendMessage(Component.text(value).appendSpace().append(Component.text(message)));
  }

  @Executes("player")
  void playerExecutor(@Executor Player player) {
    // idfk
    player.sendMessage(Component.text("lol"));
  }

  @Executes("player-2")
  void playerDefaultExec(CommandSender sender, @DefaultToExecutor Player target) {
    sender.sendMessage(Component.text("Kicking ").append(target.displayName()).append(Component.text("...")));
    target.execute(() -> target.kick(Component.text("lol", NamedTextColor.RED)));
  }
}
