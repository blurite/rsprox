package net.rsprox.protocol.v239.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.player.ChatFilterSettings
import net.rsprox.protocol.v239.game.outgoing.decoder.prot.GameServerProt

internal class ChatFilterSettingsEncoder : MessageEncoder<GameServerProt, ChatFilterSettings> {
    override val prot: GameServerProt = GameServerProt.CHAT_FILTER_SETTINGS

    override fun encode(
        buffer: JagByteBuf,
        message: ChatFilterSettings,
    ) {
        buffer.p1Alt1(message.publicChatFilter)
        buffer.p1Alt3(message.tradeChatFilter)
    }
}
