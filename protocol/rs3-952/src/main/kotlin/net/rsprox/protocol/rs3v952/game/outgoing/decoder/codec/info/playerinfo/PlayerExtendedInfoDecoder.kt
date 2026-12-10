package net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.info.playerinfo

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprox.cache.api.rs3.Rs3AppearanceDefinitions
import net.rsprox.protocol.common.g2OrMinusOne
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.info.readSpotanimRemovals
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo
import net.rsprox.protocol.rs3v952.buffer.readNativeString

/** Revision-952 native mask order and getter selectors. */
internal object PlayerExtendedInfoDecoder {
    private enum class Mask(
        val bit: Int,
    ) {
        SPOTANIMS(27),
        PLAYER_STATUS(10),
        HITMARKS_AND_HEADBARS_V1(6),
        SEQUENCE(0),
        APPEARANCE(5),
        SAY_V1(9),
        FACE_ENTITY(3),
        UNUSED_17(17),
        VARP_FULL(23),
        CLAN_MEMBER(18),
        FACE_ANGLE(7),
        UNUSED_13(13),
        VARP_DELTA(19),
        UNUSED_8(8),
        HITMARKS_AND_HEADBARS_V2(24),
        TINTING(16),
        HEAD_ICONS(15),
        UNUSED_20(20),
        EXACT_MOVE(1),
        UNUSED_14(14),
        UNUSED_25(25),
        ATTACHMENTS(26),
        UNUSED_4(4),
        SAY_V2(21),
        ;

        val flag: Int = 1 shl bit
    }

    private const val SAY_FLAG = 0x1

    private val continuationBits = intArrayOf(2, 11, 22)
    private val knownBits =
        continuationBits.fold(Mask.entries.fold(0) { bits, mask -> bits or mask.flag }) { bits, bit ->
            bits or (1 shl bit)
        }

    fun decode(
        buffer: JagByteBuf,
        definitions: Rs3AppearanceDefinitions? = null,
    ): List<PlayerExtendedInfo> {
        var mask = buffer.g1()
        for ((byte, bit) in continuationBits.withIndex()) {
            if (mask and (1 shl bit) == 0) break
            mask = mask or (buffer.g1() shl ((byte + 1) * 8))
        }
        require(mask and knownBits.inv() == 0) { "Unknown player mask bits: 0x${mask.toUInt().toString(16)}" }
        return buildList {
            for (key in Mask.entries) {
                if (mask and key.flag != 0) {
                    add(decodeMask(buffer, key, definitions))
                }
            }
        }
    }

    private fun decodeMask(
        buffer: JagByteBuf,
        mask: Mask,
        definitions: Rs3AppearanceDefinitions?,
    ): PlayerExtendedInfo {
        return when (mask) {
            Mask.SPOTANIMS -> decodeSpotanims(buffer)
            Mask.PLAYER_STATUS -> PlayerExtendedInfo.PlayerStatus(buffer.g1())
            Mask.HITMARKS_AND_HEADBARS_V1 -> PlayerHitMaskDecoder.decode(buffer, wide = false)
            Mask.SEQUENCE -> PlayerExtendedInfo.Sequence(List(4) { buffer.gSmart2or4null() }, buffer.g1Alt2())
            Mask.APPEARANCE -> decodeAppearance(buffer, definitions)
            Mask.SAY_V1 -> PlayerExtendedInfo.SayV1(buffer.readNativeString())
            Mask.FACE_ENTITY -> PlayerExtendedInfo.FaceEntity(buffer.g3Alt2())
            Mask.UNUSED_17 ->
                PlayerExtendedInfo.UnusedFields(
                    mask.bit,
                    listOf(buffer.g2Alt3(), buffer.g4Alt2(), buffer.g1Alt3()),
                )
            Mask.VARP_FULL -> PlayerVariableMaskDecoder.decode(buffer, full = true)
            Mask.CLAN_MEMBER -> PlayerExtendedInfo.ClanMember(buffer.g1Alt3() == 1)
            Mask.FACE_ANGLE -> PlayerExtendedInfo.FaceAngle(buffer.g2Alt1())
            Mask.UNUSED_13 ->
                PlayerExtendedInfo.UnusedFields(
                    mask.bit,
                    listOf(buffer.g2Alt1(), buffer.g4Alt1(), buffer.g1Alt3()),
                )
            Mask.VARP_DELTA -> PlayerVariableMaskDecoder.decode(buffer, full = false)
            Mask.UNUSED_8 ->
                PlayerExtendedInfo.UnusedFields(
                    mask.bit,
                    listOf(buffer.g2Alt1(), buffer.g4Alt3(), buffer.g1Alt3()),
                )
            Mask.HITMARKS_AND_HEADBARS_V2 -> PlayerHitMaskDecoder.decode(buffer, wide = true)
            Mask.TINTING ->
                PlayerExtendedInfo.Tinting(
                    hue = buffer.g1Alt3(),
                    saturation = buffer.g1Alt2(),
                    lightness = buffer.g1Alt2(),
                    weight = buffer.g1Alt3(),
                    start = buffer.g2(),
                    end = buffer.g2(),
                )
            Mask.HEAD_ICONS -> decodeHeadIcons(buffer)
            Mask.UNUSED_20 ->
                PlayerExtendedInfo.UnusedFields(
                    mask.bit,
                    listOf(buffer.g1Alt3(), buffer.g2(), buffer.g2(), buffer.g2Alt1()),
                )
            Mask.EXACT_MOVE ->
                PlayerExtendedInfo.ExactMove(
                    deltaX1 = buffer.g1sAlt1(),
                    deltaZ1 = buffer.g1sAlt1(),
                    deltaX2 = buffer.g1sAlt1(),
                    deltaZ2 = buffer.g1sAlt1(),
                    deltaLevel1 = buffer.g1s(),
                    deltaLevel2 = buffer.g1sAlt3(),
                    delay1 = buffer.g2Alt3(),
                    delay2 = buffer.g2Alt2(),
                    angle = buffer.g2(),
                )
            Mask.UNUSED_14 ->
                PlayerExtendedInfo.UnusedFields(
                    mask.bit,
                    listOf(buffer.g1Alt2(), buffer.g1Alt3(), buffer.g2Alt3()),
                )
            Mask.UNUSED_25 ->
                PlayerExtendedInfo.UnusedFields(
                    mask.bit,
                    listOf(buffer.g2(), buffer.g4Alt2(), buffer.g1Alt3()),
                )
            Mask.ATTACHMENTS -> PlayerAttachmentMaskDecoder.decode(buffer)
            Mask.UNUSED_4 ->
                PlayerExtendedInfo.UnusedFields(
                    mask.bit,
                    listOf(buffer.g2Alt1(), buffer.g4(), buffer.g1Alt2()),
                )
            Mask.SAY_V2 -> PlayerExtendedInfo.SayV2(buffer.readNativeString(), buffer.g1() and SAY_FLAG != 0)
        }
    }

    private fun decodeSpotanims(buffer: JagByteBuf): PlayerExtendedInfo.Spotanims {
        val removals = buffer.readSpotanimRemovals()
        val additions =
            List(buffer.g1()) {
                PlayerExtendedInfo.Spotanim(
                    buffer.g1Alt3(),
                    buffer.g2Alt3(),
                    buffer.g4Alt3(),
                    buffer.g1(),
                    buffer.g3Alt2(),
                )
            }
        return PlayerExtendedInfo.Spotanims(removals, additions)
    }

    private fun decodeAppearance(
        buffer: JagByteBuf,
        definitions: Rs3AppearanceDefinitions?,
    ): PlayerExtendedInfo {
        val length = buffer.g1()
        require(length <= buffer.readableBytes()) { "Truncated player appearance: $length bytes required" }
        val payload = ByteArray(length)
        for (index in payload.indices.reversed()) payload[index] = buffer.g1().toByte()
        return if (definitions == null) {
            PlayerExtendedInfo.UndecodedAppearance(payload)
        } else {
            try {
                PlayerAppearanceDecoder.decode(payload, definitions)
            } catch (failure: Exception) {
                // The independent, length-bounded envelope is consumed exactly. A profile failure
                // must be visible, but does not invalidate subsequent movement/mask framing.
                PlayerExtendedInfo.UndecodedAppearance(
                    payload,
                    "${failure.javaClass.simpleName}: ${failure.message}",
                )
            }
        }
    }

    private fun decodeHeadIcons(buffer: JagByteBuf): PlayerExtendedInfo.HeadIcons {
        val length = buffer.g1Alt2()
        require(length <= buffer.readableBytes()) { "Truncated player head-icon envelope" }
        // The native mask skips the embedded decoder entirely for a zero-length envelope.
        if (length == 0) return PlayerExtendedInfo.HeadIcons(update = false, slots = emptyList())
        val bytes = ByteArray(length)
        for (index in bytes.indices.reversed()) bytes[index] = buffer.g1().toByte()
        val storage = Unpooled.wrappedBuffer(bytes)
        try {
            val inner = storage.toJagByteBuf()
            val presence = inner.g1()
            val slots =
                buildList {
                    for (slot in 0..7) {
                        if (presence and (1 shl slot) == 0) continue
                        add(
                            PlayerExtendedInfo.HeadIcon(
                                slot,
                                inner.g1(),
                                inner.g2OrMinusOne(),
                                inner.gSmart2or4(),
                                inner.gSmart2or4(),
                                inner.gSmart2or4(),
                                inner.gSmart2or4(),
                            ),
                        )
                    }
                }
            // The native motion reader reads only the presence-selected records, not the entire blob.
            // Unused tail bytes are legal inside this already-consumed, length-bounded envelope.
            // Keep slot-read bounds and the enclosing PLAYER_INFO consumption check strict.
            return PlayerExtendedInfo.HeadIcons(update = true, slots = slots)
        } finally {
            storage.release()
        }
    }
}
