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

import net.minestom.server.entity.Player;
import net.minestom.server.item.ItemStack;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.IntArg;

import java.util.OptionalInt;

//@Command("reference")
@Aliases("alias1")
public class ReferenceCommand {

  // min/max has no effect on Minestom.
  // Could be manually checked for?
  @Executes("give")
  void give(ItemStack item, /*@DefaultToSender*/ Player target, @IntArg/*(min = 1)*/ OptionalInt count) {
    target.getInventory().addItemStack(item.withAmount(count.orElse(1)));
  }
}
