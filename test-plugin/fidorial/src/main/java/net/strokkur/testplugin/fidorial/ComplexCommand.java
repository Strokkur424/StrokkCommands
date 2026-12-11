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

import fr.fidorial.entity.Entity;
import fr.fidorial.item.ItemStack;
import fr.fidorial.registry.data.MobEffect;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;

import java.util.List;

@Command("complex")
class ComplexCommand {

  @Executes("one-entity")
  void selectEntity(Entity entity) {
  }

  @Executes("many-entities")
  void selectEntities(List<Entity> entities) {
  }

  @Executes("item")
  void item(ItemStack item) {
  }

  @Executes("effect")
  void effect(MobEffect effect) {
  }

  // @Executes("effect-key")
  // void effectKey(TypedKey<MobEffect> effect) {
  // }
}
