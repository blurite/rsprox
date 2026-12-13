package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.ChatFilterSettings
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class ChatFilterSettingsEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, ChatFilterSettings> {
    override fun encode(
        buffer: JagByteBuf,
        message: ChatFilterSettings,
    ) {
        buffer.p1Alt3(message.publicChatFilter)
        buffer.p1Alt2(message.tradeChatFilter)
    }
}
