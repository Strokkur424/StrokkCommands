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
package net.strokkur.testplugin.suggestions;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import org.jspecify.annotations.NullMarked;

import java.util.concurrent.CompletableFuture;

@Command("withsuggestions")
@NullMarked
class CommandWithSuggestions {

  @CustomSuggestion
  private @interface MySuggestions {}

  @CustomSuggestion
  private @interface MySuggestions$2 {}

  @MySuggestions
  static CompletableFuture<Suggestions> mySuggestions(CommandContext<CommandSourceStack> ctx, SuggestionsBuilder builder) {
    builder.suggest("abc");
    builder.suggest("xyz");
    return builder.buildFuture();
  }

  @MySuggestions$2
  static SuggestionProvider<CommandSourceStack> mySuggestions$2() {
    return CommandWithSuggestions::mySuggestions;
  }

  @Executes("static-impl")
  void executesField(@MySuggestions String value, @MySuggestions$2 String value$2) {
    // ...
  }
}
