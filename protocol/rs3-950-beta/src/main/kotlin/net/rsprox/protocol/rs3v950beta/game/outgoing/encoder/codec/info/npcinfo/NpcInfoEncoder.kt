package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.info.npcinfo

import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.bitbuffer.BitBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.info.npcinfo.writeNpcMovement
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.NpcUpdateType
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.toInt

internal class NpcInfoEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, NpcInfo> {
    override fun encode(
        buffer: JagByteBuf,
        message: NpcInfo,
    ) {
        buffer.writeNpcMovement(message, ::writeAddition)
        for ((index, reserved) in message.extensionBlocks) {
            val extensions =
                when (val update = message.updates[index]) {
                    is NpcUpdateType.Active -> update.extendedInfo
                    is NpcUpdateType.Add -> update.extendedInfo
                    else -> error("Expected an active NPC update for index $index")
                }
            buffer.p2(reserved)
            NpcExtendedInfoEncoder.encode(buffer, extensions)
        }
    }

    private fun writeAddition(
        bits: BitBuf,
        addition: NpcUpdateType.Add,
        hasExtensions: Boolean,
        coordinateBits: Int,
    ) {
        val coordinateMask = (1 shl coordinateBits) - 1
        bits.pBits(3, addition.direction)
        bits.pBits(coordinateBits, addition.deltaX and coordinateMask)
        bits.pBits(1, hasExtensions.toInt())
        bits.pBits(2, addition.level)
        bits.pBits(1, addition.teleport.toInt())
        bits.pBits(coordinateBits, addition.deltaZ and coordinateMask)
        bits.pBits(16, addition.id)
    }
}
