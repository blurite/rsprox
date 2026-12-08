package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot

import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.Prot

internal enum class GameZoneProt(
    override val opcode: Int,
    override val size: Int,
) : ClientProt {
    SOUND_AREA_V2(3, 11),
    OBJ_REVEAL_V3(7, Prot.VAR_BYTE),
    OBJ_REVEAL(12, 8),
    OBJ_ADD_V2(20, 6),
}
