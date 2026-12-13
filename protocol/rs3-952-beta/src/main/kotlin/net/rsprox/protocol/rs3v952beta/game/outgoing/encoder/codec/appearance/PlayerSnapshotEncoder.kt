package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.appearance

import net.rsprot.buffer.JagByteBuf
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.appearance.writeAppearanceBody
import net.rsprox.protocol.rs3.game.outgoing.model.appearance.PlayerSnapshot
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class PlayerSnapshotEncoder(
    override val prot: GameServerProt,
    private val definitions: Rs3PacketDefinitions?,
) : MessageEncoder<GameServerProt, PlayerSnapshot> {
    override fun encode(
        buffer: JagByteBuf,
        message: PlayerSnapshot,
    ) {
        buffer.p1(message.snapshotIndex)
        buffer.p1(message.appearanceFlags)
        buffer.writeAppearanceBody(message.appearance, requireNotNull(definitions))
    }
}
