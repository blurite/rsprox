package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.RunClientScript
import net.rsprox.protocol.rs3v952beta.buffer.readNativeString
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class RunClientScriptDecoder : ProxyMessageDecoder<RunClientScript> {
    override val prot: ClientProt = GameServerProt.RUNCLIENTSCRIPT

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): RunClientScript {
        val types = buffer.readNativeString()
        val values = ArrayDeque<Any>(types.length)
        for (char in types.reversed()) {
            when (char) {
                's' -> values.addFirst(buffer.readNativeString())
                'l' -> values.addFirst(buffer.g8())
                else -> values.addFirst(buffer.g4())
            }
        }
        val id = buffer.g4()
        return RunClientScript(
            id,
            types.toCharArray(),
            values,
        )
    }
}
