package net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.HintArrow
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class HintArrowDecoder : ProxyMessageDecoder<HintArrow> {
    override val prot: ClientProt = GameServerProt.HINT_ARROW

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): HintArrow {
        val header = buffer.g1()
        val kind = header and KIND_MASK
        val payload =
            when (kind) {
                CLEAR -> HintArrow.Clear(List(CLEAR_RESERVED_LENGTH) { buffer.g1() })
                NPC, PLAYER ->
                    HintArrow.Actor(
                        sprite = buffer.g1(),
                        index = buffer.g2(),
                        parameter = buffer.g2(),
                        reserved = List(ACTOR_RESERVED_LENGTH) { buffer.g1() },
                        parameter32 = buffer.g4(),
                    )
                in FIRST_TILE_KIND..LAST_TILE_KIND ->
                    HintArrow.Location(
                        sprite = buffer.g1(),
                        level = buffer.g1(),
                        x = buffer.g2(),
                        z = buffer.g2(),
                        height = buffer.g1(),
                        range = buffer.g2(),
                        parameter32 = buffer.g4(),
                    )
                else -> HintArrow.Other(buffer.g1(), buffer.g4(), List(OTHER_RESERVED_LENGTH) { buffer.g1() })
            }
        return HintArrow(header ushr SLOT_SHIFT, kind, payload)
    }

    private companion object {
        const val KIND_MASK = 0x1F
        const val SLOT_SHIFT = 5
        const val CLEAR = 0
        const val NPC = 1
        const val PLAYER = 10
        const val FIRST_TILE_KIND = 2
        const val LAST_TILE_KIND = 7
        const val CLEAR_RESERVED_LENGTH = 13
        const val ACTOR_RESERVED_LENGTH = 4
        const val OTHER_RESERVED_LENGTH = 8
    }
}
