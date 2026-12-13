package net.rsprox.protocol.v236.game.outgoing.encoder.codec.info

import net.rsprox.protocol.v236.game.outgoing.decoder.prot.GameServerProt

internal class NpcInfoLargeV5Encoder : NpcInfoEncoder(large = true) {
    override val prot: GameServerProt = GameServerProt.NPC_INFO_LARGE_V5
}
