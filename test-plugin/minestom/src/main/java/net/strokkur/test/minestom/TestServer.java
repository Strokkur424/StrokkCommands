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
package net.strokkur.test.minestom;

import net.minestom.server.Auth;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Player;
import net.minestom.server.event.GlobalEventHandler;
import net.minestom.server.event.player.AsyncPlayerConfigurationEvent;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.LightingChunk;
import net.minestom.server.instance.block.Block;
import net.strokkur.test.minestom.commands.BroadcastCommandGenerated;

public class TestServer {

  void main() {
    final MinecraftServer server = MinecraftServer.init(new Auth.Online());

    final Instance instance = MinecraftServer.getInstanceManager().createInstanceContainer();
    instance.setChunkSupplier(LightingChunk::new);
    instance.setGenerator(unit -> {
      unit.modifier().fillHeight(0, 63, Block.STONE);
      unit.modifier().fillHeight(63, 64, Block.GRASS_BLOCK);
    });

    final GlobalEventHandler events = MinecraftServer.getGlobalEventHandler();
    events.addListener(AsyncPlayerConfigurationEvent.class, event -> {
      final Player player = event.getPlayer();
      event.setSpawningInstance(instance);
      player.setRespawnPoint(new Pos(0, 64, 0));
    });

    // ============================== //
    //     Register commands here     //
    // ============================== //

    BroadcastCommandGenerated.register();

    //final CommandManager commands = MinecraftServer.getCommandManager();
    //commands.register(new ReferenceCommandMinestom$2());

    server.start("0.0.0.0", 25565);
  }
}
