package net.rsprox.protocol.v223.game.outgoing.encoder.codec.info

import net.rsprox.protocol.v223.game.outgoing.decoder.prot.GameServerProt

internal class NpcInfoLargeV4Encoder : NpcInfoEncoder(large = true) {
    override val prot: GameServerProt = GameServerProt.NPC_INFO_LARGE_V4
}
