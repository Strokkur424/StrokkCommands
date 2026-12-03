package net.strokkur.testplugin.velocity.argument.greedymini;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

public class GreedyMiniArgument implements ArgumentType<Component> {

  @Override
  public Component parse(StringReader reader) throws CommandSyntaxException {
    // greedy string base
    final String text = reader.getRemaining();
    reader.setCursor(reader.getTotalLength());
    return MiniMessage.miniMessage().deserialize(text);
  }
}
