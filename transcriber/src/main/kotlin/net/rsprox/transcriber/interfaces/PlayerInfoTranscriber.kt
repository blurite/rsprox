package net.rsprox.transcriber.interfaces

import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2

public fun interface PlayerInfoTranscriber {
    public fun playerInfoV2(message: PlayerInfoV2)
}
