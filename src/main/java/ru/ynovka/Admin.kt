package ru.ynovka

import net.minestom.server.MinecraftServer
import net.minestom.server.entity.GameMode
import net.minestom.server.event.player.AsyncPlayerConfigurationEvent

class Admin {

    init {
        MinecraftServer.getGlobalEventHandler().addListener(
            AsyncPlayerConfigurationEvent::class.java
        ) { event ->
            val player = event.player
            if (player.username != "Ynovka") return@addListener

            player.permissionLevel = 4
            player.gameMode = GameMode.ADVENTURE
        }
    }

}