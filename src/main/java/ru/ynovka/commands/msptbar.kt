package ru.ynovka.commands

import dev.rollczi.litecommands.annotations.command.RootCommand
import dev.rollczi.litecommands.annotations.context.Context
import dev.rollczi.litecommands.annotations.execute.Execute
import net.kyori.adventure.bossbar.BossBar
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.minestom.server.MinecraftServer
import net.minestom.server.entity.Player
import net.minestom.server.event.server.ServerTickMonitorEvent
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@RootCommand
class MsptbarCommand {

    private val bars = ConcurrentHashMap<UUID, BossBar>()

    @Volatile
    private var currentMspt: Double = 0.0

    init {
        MinecraftServer.getGlobalEventHandler().addListener(ServerTickMonitorEvent::class.java) { event ->
            currentMspt = event.tickMonitor.tickTime
            updateBars(currentMspt)
        }
    }

    @Execute(name = "msptbar")
    fun executeMsptbar(@Context player: Player) {
        val existingBar = bars.remove(player.uuid)

        if (existingBar != null) {
            player.hideBossBar(existingBar)
            player.sendMessage(Component.text("MSPT bar disabled.", NamedTextColor.RED))
            return
        }

        val bar = createBar(currentMspt)
        bars[player.uuid] = bar

        player.showBossBar(bar)
        player.sendMessage(Component.text("MSPT bar enabled.", NamedTextColor.GREEN))
    }

    private fun updateBars(mspt: Double) {
        val iterator = bars.entries.iterator()

        while (iterator.hasNext()) {
            val entry = iterator.next()
            val player = MinecraftServer.getConnectionManager().getOnlinePlayerByUuid(entry.key)

            if (player == null || !player.isOnline) {
                iterator.remove()
                continue
            }

            updateBar(entry.value, mspt)
        }
    }

    private fun createBar(mspt: Double): BossBar {
        return BossBar.bossBar(
            title(mspt),
            progress(mspt),
            color(mspt),
            BossBar.Overlay.PROGRESS
        )
    }

    private fun updateBar(bar: BossBar, mspt: Double) {
        bar.name(title(mspt))
        bar.progress(progress(mspt))
        bar.color(color(mspt))
    }

    private fun title(mspt: Double): Component {
        val tps = (1000.0 / mspt).coerceAtMost(20.0)
        return Component.text()
            .append(Component.text("MSPT: ", NamedTextColor.GRAY))
            .append(Component.text("%.2f".format(mspt), textColor(mspt)))
            .append(Component.text(" | TPS: ", NamedTextColor.GRAY))
            .append(Component.text("%.2f".format(tps), textColor(mspt)))
            .build()
    }

    private fun progress(mspt: Double): Float {
        // 50 ms = идеальные 20 TPS. Всё выше 50 ms считается lag.
        return (mspt / 50.0).coerceIn(0.0, 1.0).toFloat()
    }

    private fun color(mspt: Double): BossBar.Color {
        return when {
            mspt < 40.0 -> BossBar.Color.GREEN
            mspt < 50.0 -> BossBar.Color.YELLOW
            else -> BossBar.Color.RED
        }
    }

    private fun textColor(mspt: Double): NamedTextColor {
        return when {
            mspt < 40.0 -> NamedTextColor.GREEN
            mspt < 50.0 -> NamedTextColor.YELLOW
            else -> NamedTextColor.RED
        }
    }
}