package ru.ynovka.commands

import dev.rollczi.litecommands.annotations.argument.Arg
import dev.rollczi.litecommands.annotations.command.Command
import dev.rollczi.litecommands.annotations.context.Context
import dev.rollczi.litecommands.annotations.execute.Execute
import net.minestom.server.MinecraftServer
import net.minestom.server.entity.GameMode
import net.minestom.server.entity.Player
import net.minestom.server.network.packet.client.play.ClientChangeGameModePacket

@Command(name = "gamemode", aliases = ["gm"])
class GamemodeCommand {

    init {
        MinecraftServer.getPacketListenerManager().setPlayListener(
            ClientChangeGameModePacket::class.java
        ) { packet, player ->
            if (player.permissionLevel < 2) return@setPlayListener

            player.gameMode = packet.gameMode()
        }
    }

    @Execute
    fun execute(
        @Context player: Player,
        @Arg("mode") mode: GameMode
    ) {
        player.gameMode = mode
        player.sendMessage("Gamemode changed to ${mode.name.lowercase()}")
    }
}