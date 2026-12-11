package net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.codec.account

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.account.CreateSuggestNameError
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class CreateSuggestNameErrorDecoder : ProxyMessageDecoder<CreateSuggestNameError> {
    override val prot: ClientProt = GameServerProt.CREATE_SUGGEST_NAME_ERROR

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): CreateSuggestNameError {
        val response = buffer.g1()
        return CreateSuggestNameError(
            response,
        )
    }
}
