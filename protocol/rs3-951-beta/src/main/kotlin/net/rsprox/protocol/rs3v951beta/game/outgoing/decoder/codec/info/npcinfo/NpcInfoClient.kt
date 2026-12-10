package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.info.npcinfo

import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.bitbuffer.BitBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.cache.rs3PacketDefinitions
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.info.npcinfo.NpcInfoState
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.info.npcinfo.npcMorphVariables
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.info.npcinfo.readNpcBits
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.info.npcinfo.readSignedNpcBits
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.info.playerinfo.localPlayerCoordinate
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.session.attribute

private var Session.npcInfo: NpcInfoState? by attribute()
private var Session.npcCoordinateBits: Int? by attribute()

internal fun Session.initializeNpcInfo(
    coordinateBits: Int,
    initial: Boolean,
) {
    require(coordinateBits in 1..31) { "Unsupported NPC coordinate width $coordinateBits" }
    npcCoordinateBits = coordinateBits
    if (initial) npcInfo = NpcInfoState(::decodeAddition, NpcExtendedInfoDecoder::decode)
}

/** The repository holds this stateless adapter; actor history belongs to the connection. */
public class NpcInfoClient : ProxyMessageDecoder<NpcInfo> {
    override val prot: ClientProt = GameServerProt.NPC_INFO_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): NpcInfo {
        return checkNotNull(session.npcInfo) { "NPC_INFO_V2 requires the initial rebuild" }.decode(
            buffer,
            session.localPlayerCoordinate(),
            checkNotNull(session.npcCoordinateBits),
            session.rs3PacketDefinitions,
            session.npcMorphVariables(),
        )
    }
}

private fun decodeAddition(
    bits: BitBuf,
    coordinateBits: Int,
): NpcInfoState.Addition {
    val level = bits.readNpcBits(2)
    val id = bits.readNpcBits(16)
    val z = bits.readSignedNpcBits(coordinateBits)
    val x = bits.readSignedNpcBits(coordinateBits)
    val direction = bits.readNpcBits(3)
    val hasMask = bits.readNpcBits(1) != 0
    val teleport = bits.readNpcBits(1) != 0
    return NpcInfoState.Addition(id, x, z, level, direction, teleport, hasMask)
}
