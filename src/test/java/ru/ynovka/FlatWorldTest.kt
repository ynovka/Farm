package ru.ynovka

import net.minestom.server.instance.block.Block
import net.minestom.testing.Env
import net.minestom.testing.EnvTest
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import ru.ynovka.Main.createInstance

@EnvTest
internal class FlatWorldTest {
    @Test
    fun generatesVanillaFlatWorld(env: Env) {
        val instance = createInstance()
        try {
            instance.loadChunk(0, 0).join()

            Assertions.assertEquals(Block.BEDROCK, instance.getBlock(0, 0, 0))
            Assertions.assertEquals(Block.DIRT, instance.getBlock(0, 1, 0))
            Assertions.assertEquals(Block.DIRT, instance.getBlock(0, 2, 0))
            Assertions.assertEquals(Block.GRASS_BLOCK, instance.getBlock(0, 3, 0))
            Assertions.assertEquals(Block.AIR, instance.getBlock(0, 4, 0))
        } finally {
            env.destroyInstance(instance)
        }
    }
}
