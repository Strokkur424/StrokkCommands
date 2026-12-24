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
package net.strokkur.testplugin.velocity.iceacream;

import com.velocitypowered.api.command.CommandSource;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.velocity.arguments.CustomArg;
import net.strokkur.testplugin.velocity.iceacream.subpackage.IceCreamArgument;
import net.strokkur.testplugin.velocity.iceacream.subpackage.IceCreamType;
import java.util.Optional;

@Command("icecreamoptional")
class IceCreamOptionalCommand {

  @Executes("lick")
  void onLick(CommandSource source, @CustomArg(IceCreamArgument.class) Optional<IceCreamType> iceCream) {
    if (iceCream.isPresent()) {
      source.sendRichMessage(
        "<rainbow><b>YUMMY!</rainbow> You just had a scoop of <color:#7925ab><icecream></color>!",
        Placeholder.unparsed("icecream", iceCream.get().toString())
      );
    } else {
      source.sendRichMessage("<red>What are we licking on?");
    }
  }
}
