package net.rsprox.protocol.game.outgoing.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf

internal const val CLAN_SETTINGS_VERSION = 6

internal fun JagByteBuf.writeClanChannelMember(
    index: Int,
    rank: Int,
    world: Int,
    name: String,
) {
    p2(index)
    p1(rank)
    p2(world)
    p8(0L)
    pjstr(name)
}

internal fun JagByteBuf.writeClanSettingsName(
    hash: Long,
    name: String?,
) {
    if (hash == -1L) p1(0xFF) else p8(hash)
    pjstrnull(name)
}
