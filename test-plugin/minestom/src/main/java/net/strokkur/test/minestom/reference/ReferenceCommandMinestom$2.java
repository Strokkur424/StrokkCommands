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
package net.strokkur.test.minestom.reference;

import net.kyori.adventure.text.Component;
import net.minestom.server.command.builder.Command;
import net.minestom.server.command.builder.arguments.ArgumentLiteral;
import net.minestom.server.command.builder.arguments.ArgumentType;
import net.minestom.server.command.builder.arguments.minecraft.ArgumentEntity;
import net.minestom.server.command.builder.arguments.minecraft.ArgumentItemStack;
import net.minestom.server.command.builder.arguments.number.ArgumentInteger;
import net.minestom.server.entity.Player;

import java.util.Objects;
import java.util.OptionalInt;

public class ReferenceCommandMinestom$2 extends Command {
  public static final String NAME = "reference";
  public static final String[] ALIASES = {"alias1"};

  public ReferenceCommandMinestom$2() {
    this(NAME, ALIASES);
  }

  public ReferenceCommandMinestom$2(String name, String... aliases) {
    super(name, aliases);

    final ReferenceCommand instance = new ReferenceCommand();

    final ArgumentLiteral arg$give = ArgumentType.Literal("give");
    final ArgumentItemStack arg$give$item = ArgumentType.ItemStack("item");
    addSyntax((sender, context) -> {
      if (!(sender instanceof Player player)) {
        sender.sendMessage(Component.text("This command requires a player sender."));
        return;
      }

      instance.give(
        context.get(arg$give$item),
        player,
        OptionalInt.empty()
      );
    }, arg$give, arg$give$item);

    final ArgumentEntity arg$give$target = ArgumentType.Entity("target");
    addSyntax((sender, context) -> {
      instance.give(
        context.get(arg$give$item),
        Objects.requireNonNull(context.get(arg$give$target).findFirstPlayer(sender), "no player found"),
        OptionalInt.empty()
      );
    }, arg$give, arg$give$item, arg$give$target);

    final ArgumentInteger arg$give$count = ArgumentType.Integer("count");
    addSyntax((sender, context) -> {
      instance.give(
        context.get(arg$give$item),
        Objects.requireNonNull(context.get(arg$give$target).findFirstPlayer(sender), "no player found"),
        OptionalInt.of(context.get(arg$give$count))
      );
    }, arg$give, arg$give$item, arg$give$target, arg$give$count);
  }
}
