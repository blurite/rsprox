package net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo

import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo

/** The raw legacy chat block present in some player info packets. */
public data class LegacyChatExtendedInfo(
    public val header: Int,
    public val payload: ByteArray,
) : ExtendedInfo {
    override fun equals(other: Any?): Boolean =
        other is LegacyChatExtendedInfo && header == other.header && payload.contentEquals(other.payload)

    override fun hashCode(): Int = 31 * header + payload.contentHashCode()
}
