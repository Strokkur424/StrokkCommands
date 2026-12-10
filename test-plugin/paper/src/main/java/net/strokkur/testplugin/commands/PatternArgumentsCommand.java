package net.strokkur.testplugin.commands;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import org.bukkit.command.CommandSender;
import org.intellij.lang.annotations.Pattern;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("patterns")
class PatternArgumentsCommand {

  @Executes("any-unicode")
  void anyUnicode(CommandSender sender, @Pattern("[^ ]+") String name, @StringArg(GREEDY) String message) {
    sender.sendRichMessage(
      "<yellow><name></yellow> <dark_gray>»</dark_gray> <message>",
      Placeholder.unparsed("name", name),
      Placeholder.unparsed("message", message)
    );
  }
}
