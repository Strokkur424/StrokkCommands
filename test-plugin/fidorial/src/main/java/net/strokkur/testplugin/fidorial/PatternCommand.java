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
import net.kyori.adventure.text.Component;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import org.intellij.lang.annotations.Pattern;

import java.util.Optional;

@SuppressWarnings("PatternNotApplicable")
@Command("pattern")
class PatternCommand {

  @Executes
  void radius(CommandSender sender, @Pattern("\\d{1,9}(c?)") String radius, @Pattern("\\d{1,9}(c?)") Optional<String> radiusZ) {
    final int rad = toInt(radius);
    final int radZ = radiusZ.map(this::toInt).orElse(rad);
    sender.sendMessage(Component.text("You selected a radius of " + rad + " by " + radZ + " blocks."));
  }

  private int toInt(String radius) {
    if (radius.endsWith("c")) {
      return Integer.parseInt(radius.substring(0, radius.length() - 1)) * 16;
    } else {
      return Integer.parseInt(radius);
    }
  }
}
