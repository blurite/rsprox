package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.zone.header

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.zone.payload.LocPrefetchDecoder
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.zone.payload.MapAnimV1Decoder
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.zone.payload.MapAnimV2Decoder
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.zone.payload.MapProjAnimDecoder
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.zone.payload.MapProjAnimHalfsqDecoder
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.zone.payload.MapProjAnimHalfsqV2Decoder
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.zone.payload.MapProjAnimV2Decoder
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.zone.payload.SoundAreaV1Decoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.header.UpdateZonePartialEnclosed
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.zone.payload.LocAddChangeDecoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.zone.payload.LocAnimDecoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.zone.payload.LocCustomiseDecoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.zone.payload.LocDelDecoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.zone.payload.ObjAddV2Decoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.zone.payload.ObjAddV3Decoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.zone.payload.ObjCountV2Decoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.zone.payload.ObjCountV3Decoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.zone.payload.ObjDelDecoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.zone.payload.ObjRevealDecoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.zone.payload.ObjRevealV3Decoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.zone.payload.SoundAreaV2Decoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class UpdateZonePartialEnclosedDecoder : ProxyMessageDecoder<UpdateZonePartialEnclosed> {
    override val prot: ClientProt = GameServerProt.UPDATE_ZONE_PARTIAL_ENCLOSED

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateZonePartialEnclosed {
        val zoneZ = buffer.g1sAlt3()
        val level = buffer.g1Alt1()
        val zoneX = buffer.g1s()
        val selectors = mutableListOf<Int>()
        val packets =
            buildList {
                while (buffer.isReadable) {
                    val selector = buffer.g1()
                    selectors += selector
                    val decoder =
                        requireNotNull(decoders[selector]) {
                            "Invalid 952 beta zone selector $selector at byte ${buffer.buffer.readerIndex() - 1}"
                        }
                    add(decoder.decode(buffer, session) as IncomingServerGameMessage)
                }
            }
        return UpdateZonePartialEnclosed(level, zoneX, zoneZ, packets, selectors)
    }

    private companion object {
        val decoders: Map<Int, ProxyMessageDecoder<*>> =
            mapOf(
                0 to LocAddChangeDecoder(),
                1 to LocDelDecoder(),
                2 to MapAnimV2Decoder(GameServerProt.MAP_ANIM_V2),
                3 to MapProjAnimHalfsqV2Decoder(GameServerProt.MAP_PROJANIM_HALFSQ_V2),
                4 to ObjRevealDecoder(),
                5 to MapAnimV1Decoder(GameServerProt.MAP_ANIM_V1),
                6 to SoundAreaV2Decoder(),
                7 to MapProjAnimDecoder(GameServerProt.MAP_PROJANIM),
                8 to ObjAddV3Decoder(),
                9 to ObjAddV2Decoder(),
                10 to LocAnimDecoder(),
                11 to ObjCountV2Decoder(),
                12 to LocCustomiseDecoder(),
                13 to MapProjAnimV2Decoder(GameServerProt.MAP_PROJANIM_V2),
                14 to LocPrefetchDecoder(GameServerProt.LOC_PREFETCH),
                15 to MapProjAnimHalfsqDecoder(GameServerProt.MAP_PROJANIM_HALFSQ),
                16 to LocPrefetchDecoder(GameServerProt.LOC_PREFETCH),
                17 to ObjDelDecoder(),
                18 to SoundAreaV1Decoder(GameServerProt.SOUND_AREA_V1),
                19 to ObjCountV3Decoder(),
                20 to ObjRevealV3Decoder(),
            )
    }
}
