package net.rsprox.protocol.rs3.game.outgoing.model.interfaces

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public data class IfOpenSubActivePlayer(
    public val legacyWord0: Int?,
    public val legacyWord1: Int?,
    public val playerIndex: Int,
    public val destinationCombinedId: CombinedId,
    public val legacyWord2: Int?,
    public val legacyWord3: Int?,
    public val interfaceId: Int,
    public val layer: Int,
    // Native-skipped bytes in revisions which no longer read the legacy words.
    public val reserved: List<Int> = emptyList(),
) : IncomingServerGameMessage
