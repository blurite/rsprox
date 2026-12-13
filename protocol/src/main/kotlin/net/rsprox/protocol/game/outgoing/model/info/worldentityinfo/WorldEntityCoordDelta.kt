package net.rsprox.protocol.game.outgoing.model.info.worldentityinfo

/** Coordinate and angle components with the two-bit width of each component in the packet. */
public data class WorldEntityCoordDelta(
    val widthCodes: Int,
    val x: Int,
    val y: Int,
    val z: Int,
    val angle: Int,
)
