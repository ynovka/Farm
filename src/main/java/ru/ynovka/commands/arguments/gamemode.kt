package ru.ynovka.commands.arguments

import dev.rollczi.litecommands.argument.Argument
import dev.rollczi.litecommands.argument.parser.ParseResult
import dev.rollczi.litecommands.argument.resolver.ArgumentResolver
import dev.rollczi.litecommands.invocation.Invocation
import dev.rollczi.litecommands.suggestion.SuggestionContext
import dev.rollczi.litecommands.suggestion.SuggestionResult
import net.minestom.server.command.CommandSender
import net.minestom.server.entity.GameMode

class GameModeArgument : ArgumentResolver<CommandSender, GameMode>() {

    override fun parse(
        invocation: Invocation<CommandSender>,
        context: Argument<GameMode>,
        argument: String
    ): ParseResult<GameMode> {
        val gameMode = when (argument.lowercase()) {
            "survival", "0" -> GameMode.SURVIVAL
            "creative", "1" -> GameMode.CREATIVE
            "adventure", "2" -> GameMode.ADVENTURE
            "spectator", "3" -> GameMode.SPECTATOR
            else -> return ParseResult.failure("Unknown gamemode: $argument")
        }

        return ParseResult.success(gameMode)
    }

    override fun suggest(
        invocation: Invocation<CommandSender>,
        argument: Argument<GameMode>,
        context: SuggestionContext
    ): SuggestionResult {
        return SuggestionResult.of(
            "survival",
            "creative",
            "adventure",
            "spectator"
        )
    }
}