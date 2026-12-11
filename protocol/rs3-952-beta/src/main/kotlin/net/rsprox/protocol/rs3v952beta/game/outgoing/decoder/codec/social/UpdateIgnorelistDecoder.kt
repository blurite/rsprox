package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.buffer.gStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateIgnorelist
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class UpdateIgnorelistDecoder : ProxyMessageDecoder<UpdateIgnorelist> {
    override val prot: ClientProt = GameServerProt.UPDATE_IGNORELIST

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateIgnorelist {
        val ignores = mutableListOf<UpdateIgnorelist.Ignore>()
        while (buffer.isReadable) {
            val flags = buffer.g1()
            val name = buffer.gStringCp1252()
            val previousName = buffer.gStringCp1252()
            val note = buffer.gStringCp1252()
            ignores += UpdateIgnorelist.Ignore(flags, name, previousName, note)
        }
        return UpdateIgnorelist(ignores)
    }
}
