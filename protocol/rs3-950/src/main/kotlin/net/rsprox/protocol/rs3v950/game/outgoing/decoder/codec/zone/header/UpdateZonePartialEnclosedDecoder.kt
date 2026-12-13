package net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.zone.header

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
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.zone.payload.LocAddChangeDecoder
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.zone.payload.LocAnimDecoder
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.zone.payload.LocCustomiseDecoder
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.zone.payload.LocDelDecoder
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.zone.payload.ObjAddDecoder
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.zone.payload.ObjCountDecoder
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.zone.payload.ObjDelDecoder
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.zone.payload.ObjRevealDecoder
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.zone.payload.SoundAreaV2Decoder
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class UpdateZonePartialEnclosedDecoder : ProxyMessageDecoder<UpdateZonePartialEnclosed> {
    override val prot: ClientProt = GameServerProt.UPDATE_ZONE_PARTIAL_ENCLOSED

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateZonePartialEnclosed {
        val level = buffer.g1Alt3()
        val zoneX = buffer.g1sAlt2()
        val zoneZ = buffer.g1s()
        val selectors = mutableListOf<Int>()
        val packets =
            buildList {
                while (buffer.isReadable) {
                    val index = buffer.g1()
                    selectors += index
                    val decoder =
                        requireNotNull(IndexedZoneProtDecoder.byIndexOrNull(index)) {
                            "Unknown revision 950 zone selector $index at byte ${buffer.buffer.readerIndex() - 1}"
                        }
                    add(decoder.decoder.decode(buffer, session) as IncomingServerGameMessage)
                }
            }
        return UpdateZonePartialEnclosed(level, zoneX, zoneZ, packets, selectors)
    }

    private enum class IndexedZoneProtDecoder(
        val index: Int,
        val decoder: ProxyMessageDecoder<*>,
    ) {
        OBJ_ADD_V2(0, ObjAddDecoder()),
        SOUND_AREA_V2(1, SoundAreaV2Decoder()),
        MAP_ANIM_V2(2, MapAnimV2Decoder(GameServerProt.MAP_ANIM_V2)),
        LOC_PREFETCH(3, LocPrefetchDecoder(GameServerProt.LOC_PREFETCH)),
        SOUND_AREA_V1(4, SoundAreaV1Decoder(GameServerProt.SOUND_AREA_V1)),
        MAP_PROJANIM_HALFSQ(5, MapProjAnimHalfsqDecoder(GameServerProt.MAP_PROJANIM_HALFSQ)),
        OBJ_COUNT_V2(6, ObjCountDecoder()),
        LOC_CUSTOMISE(7, LocCustomiseDecoder()),
        LOC_ADD_CHANGE(8, LocAddChangeDecoder()),
        OBJ_REVEAL_V2(9, ObjRevealDecoder()), // zone only
        OBJ_DEL_V2(10, ObjDelDecoder()),
        MAP_ANIM_V1(11, MapAnimV1Decoder(GameServerProt.MAP_ANIM_V1)),
        LOC_DEL(12, LocDelDecoder()),
        LOC_ANIM(13, LocAnimDecoder()),
        LOC_PREFETCH_VARIABLE(14, LocPrefetchDecoder(GameServerProt.LOC_PREFETCH)),
        MAP_PROJANIM(15, MapProjAnimDecoder(GameServerProt.MAP_PROJANIM)),
        MAP_PROJANIM_V2(16, MapProjAnimV2Decoder(GameServerProt.MAP_PROJANIM_V2)),
        MAP_PROJANIM_HALFSQ_V2(17, MapProjAnimHalfsqV2Decoder(GameServerProt.MAP_PROJANIM_HALFSQ_V2)),
        ;

        companion object {
            private val VALUES = entries.toTypedArray()

            fun byIndexOrNull(index: Int): IndexedZoneProtDecoder? {
                return VALUES.getOrNull(index)
            }
        }
    }
}
