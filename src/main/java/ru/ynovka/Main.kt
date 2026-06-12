package ru.ynovka

import dev.rollczi.litecommands.minestom.LiteMinestomFactory
import net.minestom.server.MinecraftServer
import net.minestom.server.coordinate.Pos
import net.minestom.server.entity.GameMode
import net.minestom.server.event.player.AsyncPlayerConfigurationEvent
import net.minestom.server.instance.Instance
import net.minestom.server.instance.InstanceContainer
import net.minestom.server.instance.LightingChunk
import net.minestom.server.instance.block.Block
import net.minestom.server.instance.generator.GenerationUnit
import ru.ynovka.commands.GamemodeCommand
import ru.ynovka.commands.MsptbarCommand
import ru.ynovka.commands.arguments.GameModeArgument
import kotlin.random.Random

object Main {

    @JvmStatic
    fun main(args: Array<String>) {
        System.setProperty("minestom.dispatcher-threads", "8")
        System.setProperty("minestom.chunk-view-distance", "16")

        val minecraftServer = MinecraftServer.init()
        val instanceContainer = createInstance()

        val globalEventHandler = MinecraftServer.getGlobalEventHandler()
        globalEventHandler.addListener(
            AsyncPlayerConfigurationEvent::class.java,
        ){  event: AsyncPlayerConfigurationEvent ->
            event.spawningInstance = instanceContainer
            event.player.respawnPoint = Pos(Random.nextDouble(0.0, 15.0), 4.0, Random.nextDouble(0.0, 15.0))
        }

        Admin()

        LiteMinestomFactory.builder()
            .commands(
                MsptbarCommand(),
                GamemodeCommand()
            )
            .argument(
                GameMode::class.java, GameModeArgument()
            )
            .build()

        minecraftServer.start("0.0.0.0", 25565)
    }

    fun createInstance(): InstanceContainer {
        val instanceManager = MinecraftServer.getInstanceManager()
        val instanceContainer = instanceManager.createInstanceContainer()
        instanceContainer.setChunkSupplier { instance: Instance?, chunkX: Int, chunkZ: Int ->
            LightingChunk(
                instance,
                chunkX,
                chunkZ
            )
        }
        instanceContainer.setGenerator { unit: GenerationUnit? ->
            unit!!.modifier().fillHeight(0, 1, Block.BEDROCK)
            unit.modifier().fillHeight(1, 3, Block.DIRT)
            unit.modifier().fillHeight(3, 4, Block.GRASS_BLOCK)
        }
        return instanceContainer
    }
}
