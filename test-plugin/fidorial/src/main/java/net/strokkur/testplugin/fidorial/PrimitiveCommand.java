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

  // There's no Player arg type yet lol...
  @Executes("player-2")
  void playerDefaultExec(CommandSender sender, @Executor Player target) {
    sender.sendMessage(Component.text("Kicking ").append(target.displayName()).append(Component.text("...")));
    target.execute(() -> target.kick(Component.text("lol", NamedTextColor.RED)));
  }
}
