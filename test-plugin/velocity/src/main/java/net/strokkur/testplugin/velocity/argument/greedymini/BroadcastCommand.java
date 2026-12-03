package net.strokkur.testplugin.velocity.argument.greedymini;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.velocity.arguments.CustomArg;

@Command("gbroadcast")
class BroadcastCommand {
  private final ProxyServer server;

  public BroadcastCommand(ProxyServer server) {
    this.server = server;
  }

  @Executes
  void run(CommandSource source, @CustomArg(GreedyMiniArgument.class) Component message) {
    final Component name = source instanceof Player player
      ? Component.text(player.getUsername(), NamedTextColor.RED)
      : Component.text("Server", NamedTextColor.DARK_RED);

    this.server.sendMessage(name
      .append(Component.text(" » ", NamedTextColor.DARK_GRAY))
      .append(message)
    );
  }
}
