package net.rsprox.protocol.v230.game.outgoing.encoder.codec.info

import net.rsprox.protocol.v230.game.outgoing.decoder.prot.GameServerProt

internal class NpcInfoSmallV5Encoder : NpcInfoEncoder(large = false) {
    override val prot: GameServerProt = GameServerProt.NPC_INFO_SMALL_V5
}
