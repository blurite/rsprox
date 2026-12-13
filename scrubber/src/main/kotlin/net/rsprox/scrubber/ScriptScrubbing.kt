package net.rsprox.scrubber

import net.rsprox.protocol.game.outgoing.model.misc.player.RunClientScript

internal fun RecordingAliases.scriptArguments(message: RunClientScript): RunClientScript {
    val values =
        message.values.map { argument ->
            when (argument) {
                is String -> playerMentions(argument)
                is Array<*> -> {
                    val strings =
                        Array(argument.size) { index ->
                            playerMentions(argument[index] as String)
                        }
                    if (strings.contentEquals(argument)) {
                        argument
                    } else {
                        strings
                    }
                }
                else -> argument
            }
        }
    return RunClientScript(message.id, message.types, values)
}
