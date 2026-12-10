package net.rsprox.protocol.rs3.game.outgoing.model.misc.player

import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

/**
 * Coordinates are the transmitted offsets, before the client applies its scene origin and scale.
 * Type is signed; destinationLocalX 255 disables the source coordinate, but destinationLocalZ is still transmitted.
 */
public data class SetMapFlag(
    public val targetLocalX: Int,
    public val targetType: Int,
    public val destinationLevel: Int,
    public val destinationLocalZ: Int,
    public val targetId: Int,
    public val destinationLocalX: Int,
    public val targetLocalZ: Int,
) : IncomingServerGameMessage
