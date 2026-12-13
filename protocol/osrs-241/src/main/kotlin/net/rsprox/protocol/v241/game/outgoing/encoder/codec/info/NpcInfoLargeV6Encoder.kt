package net.rsprox.protocol.v241.game.outgoing.encoder.codec.info

import net.rsprox.protocol.v241.game.outgoing.decoder.prot.GameServerProt

internal class NpcInfoLargeV6Encoder : NpcInfoEncoder(large = true) {
    override val prot: GameServerProt = GameServerProt.NPC_INFO_LARGE_V6
}
