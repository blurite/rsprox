package net.rsprox.protocol.v225.game.outgoing.encoder.codec.info

import net.rsprox.protocol.v225.game.outgoing.decoder.prot.GameServerProt

internal class NpcInfoSmallV4Encoder : NpcInfoEncoder(large = false) {
    override val prot: GameServerProt = GameServerProt.NPC_INFO_SMALL_V4
}
