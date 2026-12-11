package net.rsprox.protocol.v242.game.outgoing.encoder.codec.info

import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt

internal class NpcInfoSmallV6Encoder : NpcInfoEncoder(large = false) {
    override val prot: GameServerProt = GameServerProt.NPC_INFO_SMALL_V6
}
