package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot

import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.Prot
import net.rsprot.protocol.ServerProt

internal enum class GameZoneProt(
    override val opcode: Int,
    override val size: Int,
) : ServerProt,
    ClientProt {
    OBJ_REVEAL(4, 8),
    SOUND_AREA_V2(6, 11),
    OBJ_ADD_V2(9, 6),
    OBJ_REVEAL_V3(20, Prot.VAR_BYTE),
}
