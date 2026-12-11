package net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisPreloadSoundGroup
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class VorbisPreloadSoundGroupDecoder : ProxyMessageDecoder<VorbisPreloadSoundGroup> {
    override val prot: ClientProt = GameServerProt.VORBIS_PRELOAD_SOUND_GROUP

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): VorbisPreloadSoundGroup {
        val group = buffer.g2()
        return VorbisPreloadSoundGroup(
            group = group,
        )
    }
}
