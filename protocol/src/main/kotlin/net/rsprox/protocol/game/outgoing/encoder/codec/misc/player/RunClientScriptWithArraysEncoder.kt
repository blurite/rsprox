package net.rsprox.protocol.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.player.RunClientScript

@Consistent
public class RunClientScriptWithArraysEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, RunClientScript> {
    override fun encode(
        buffer: JagByteBuf,
        message: RunClientScript,
    ) {
        buffer.pjstr(message.types.concatToString())
        for (index in message.types.indices.reversed()) {
            val value = message.values[index]
            when (message.types[index]) {
                'W' -> {
                    val ints = value as IntArray
                    buffer.pVarInt2(ints.size)
                    for (int in ints) buffer.pVarInt2s(int)
                }
                'X' -> {
                    val strings = value as Array<*>
                    buffer.pVarInt2(strings.size)
                    for (string in strings) buffer.pjstr(string as String)
                }
                's' -> buffer.pjstr(value as String)
                '\u00CF' -> throw IllegalArgumentException("This revision does not send long script arguments")
                else -> buffer.p4(value as Int)
            }
        }
        buffer.p4(message.id)
    }
}
