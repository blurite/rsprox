package net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo

/** An unrecognized extension whose size and flag are defined by the packet revision. */
public data class OpaqueEntityInfo(
    val flag: Int,
    val value: Int,
) : ExtendedInfo
