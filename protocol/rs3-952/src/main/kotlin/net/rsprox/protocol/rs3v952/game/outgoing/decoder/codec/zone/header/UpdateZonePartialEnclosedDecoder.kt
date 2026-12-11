package net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.zone.header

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
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.zone.payload.LocAddChangeDecoder
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.zone.payload.LocAnimDecoder
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.zone.payload.LocCustomiseDecoder
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.zone.payload.LocDelDecoder
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.zone.payload.ObjAddV2Decoder
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.zone.payload.ObjAddV3Decoder
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.zone.payload.ObjCountV2Decoder
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.zone.payload.ObjCountV3Decoder
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.zone.payload.ObjDelDecoder
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.zone.payload.ObjRevealDecoder
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.zone.payload.ObjRevealV3Decoder
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.zone.payload.SoundAreaV2Decoder
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class UpdateZonePartialEnclosedDecoder : ProxyMessageDecoder<UpdateZonePartialEnclosed> {
    override val prot: ClientProt = GameServerProt.UPDATE_ZONE_PARTIAL_ENCLOSED

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateZonePartialEnclosed {
        val zoneZ = buffer.g1sAlt1()
        val level = buffer.g1()
        val zoneX = buffer.g1sAlt1()
        val selectors = mutableListOf<Int>()
        val packets =
            buildList {
                while (buffer.isReadable) {
                    val selector = buffer.g1()
                    selectors += selector
                    val decoder =
                        requireNotNull(decoders[selector]) {
                            "Unverified or invalid revision 952 zone selector $selector" +
                                " at byte ${buffer.buffer.readerIndex() - 1}"
                        }
                    add(decoder.decode(buffer, session) as IncomingServerGameMessage)
                }
            }
        return UpdateZonePartialEnclosed(level, zoneX, zoneZ, packets, selectors)
    }

    private companion object {
        // Selectors come from the revision 952 native dispatcher.
        val decoders: Map<Int, ProxyMessageDecoder<*>> =
            mapOf(
                0 to MapProjAnimHalfsqV2Decoder(GameServerProt.MAP_PROJANIM_HALFSQ_V2),
                1 to ObjDelDecoder(),
                2 to LocCustomiseDecoder(),
                3 to SoundAreaV2Decoder(),
                4 to ObjCountV3Decoder(),
                5 to ObjAddV3Decoder(),
                6 to LocDelDecoder(),
                7 to ObjRevealV3Decoder(),
                8 to MapAnimV2Decoder(GameServerProt.MAP_ANIM_V2),
                9 to MapProjAnimHalfsqDecoder(GameServerProt.MAP_PROJANIM_HALFSQ),
                10 to MapProjAnimDecoder(GameServerProt.MAP_PROJANIM),
                11 to MapAnimV1Decoder(GameServerProt.MAP_ANIM_V1),
                12 to ObjRevealDecoder(),
                13 to SoundAreaV1Decoder(GameServerProt.SOUND_AREA_V1),
                14 to ObjCountV2Decoder(),
                15 to LocAnimDecoder(),
                16 to LocPrefetchDecoder(GameServerProt.LOC_PREFETCH),
                17 to LocAddChangeDecoder(),
                18 to MapProjAnimV2Decoder(GameServerProt.MAP_PROJANIM_V2),
                19 to LocPrefetchDecoder(GameServerProt.LOC_PREFETCH),
                20 to ObjAddV2Decoder(),
            )
    }
}
