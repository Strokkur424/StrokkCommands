package net.strokkur.testplugin.subcommands;

import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.Subcommand;
import org.bukkit.command.CommandSender;

/// I am literally running out of names
@Command("and-not-idk")
public class SubcommandAndNot {
  @Subcommand
  @Subcommand("hi")
  @Subcommand("hey")
  final MySubcommand sub = new MySubcommand();
}

class MySubcommand {
  @Executes
  void yeahHi(CommandSender sender) {
    sender.sendRichMessage("Hi");
  }
}
