package net.rsprox.scrubber

import net.rsprot.protocol.message.IncomingGameMessage
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage
import net.rsprox.protocol.rs3.game.incoming.model.unknown.RawUnknownClientPacket
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.unknown.RawUnknownServerPacket

/** One recording, including its lobby and game phases. Use from a single thread. */
public class RuneScapeNameScrubber private constructor(
    private val localPlayerIndex: Int,
    private val aliases: RecordingAliases,
) {
    public fun scrubPlayerName(name: String): String {
        return aliases.player(name)
    }

    public fun scrubText(text: String): String {
        return aliases.playerMentions(text)
    }

    public fun scrub(message: IncomingGameMessage): IncomingGameMessage {
        require(message !is RawUnknownClientPacket && message !is RawUnknownServerPacket) {
            "An undecoded RS3 packet cannot be scrubbed."
        }
        return if (message is IncomingServerGameMessage) {
            aliases.scrubRuneScapeServer(message, localPlayerIndex)
        } else {
            aliases.scrubRuneScapeClient(message)
        }
    }

    public companion object {
        public fun forRecording(
            localPlayerIndex: Int,
            packets: Sequence<IncomingGameMessage>,
            knownLocalNames: Sequence<String> = emptySequence(),
        ): RuneScapeNameScrubber {
            require(localPlayerIndex in 0..65534) { "Invalid RuneScape local player index" }
            val aliases = RecordingAliases()
            val scrubber = RuneScapeNameScrubber(localPlayerIndex, aliases)
            for (packet in packets) {
                if (packet is PlayerInfo) {
                    for ((index, update) in packet.updates) {
                        for (block in update.runeScapeExtensions()) {
                            if (block is PlayerExtendedInfo.Appearance) {
                                aliases.observePlayer(index, block.name, localPlayerIndex)
                            }
                        }
                    }
                }
                scrubber.scrub(packet)
            }
            for (name in knownLocalNames) {
                aliases.observePlayer(localPlayerIndex, name, localPlayerIndex)
            }
            aliases.finishCollecting()
            return scrubber
        }
    }
}
