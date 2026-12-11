package net.rsprox.protocol.game.outgoing.encoder.codec.friendchat

import net.rsprot.compression.Base37

internal fun encodeChannelName(name: String): Long {
    return Base37.encode(name.replace('\u00A0', ' '))
}
