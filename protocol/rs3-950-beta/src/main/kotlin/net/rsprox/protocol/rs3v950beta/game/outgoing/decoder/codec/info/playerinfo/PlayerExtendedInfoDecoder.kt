package net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.codec.info.playerinfo

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprox.cache.api.rs3.Rs3AppearanceDefinitions
import net.rsprox.protocol.common.g2OrMinusOne
import net.rsprox.protocol.rs3.common.g1sAlt2Wrapped
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.info.readSpotanimRemovals
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo
import net.rsprox.protocol.rs3v950beta.buffer.readNativeString

/** Revision-950 beta native mask order and getter selectors. */
internal object PlayerExtendedInfoDecoder {
    private enum class Mask(
        val bit: Int,
    ) {
        SEQUENCE(18),
        UNUSED_13(13),
        VARP_DELTA(25),
        SAY_V1(27),
        EXACT_MOVE(14),
        VARP_FULL(21),
        SAY_V2(19),
        PLAYER_STATUS(7),
        HITMARKS_AND_HEADBARS_V1(5),
        HEAD_ICONS(1),
        UNUSED_2(2),
        HITMARKS_AND_HEADBARS_V2(24),
        ATTACHMENTS(23),
        UNUSED_12(12),
        UNUSED_15(15),
        SPOTANIMS(26),
        APPEARANCE(17),
        UNUSED_16(16),
        UNUSED_10(10),
        UNUSED_9(9),
        FACE_ENTITY(3),
        FACE_ANGLE(0),
        CLAN_MEMBER(6),
        TINTING(22),
        ;

        val flag: Int = 1 shl bit
    }

    private const val SAY_FLAG = 0x1

    private val continuationBits = intArrayOf(4, 8, 20)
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
            // Note(revision): beta reads/discards these fields. Their bit numbers are not live-950 identities.
            Mask.UNUSED_9 ->
                PlayerExtendedInfo.UnusedFields(
                    mask.bit,
                    listOf(buffer.g1Alt2(), buffer.g1Alt2(), buffer.g2()),
                )
            Mask.UNUSED_10 ->
                PlayerExtendedInfo.UnusedFields(
                    mask.bit,
                    listOf(buffer.g2(), buffer.g4Alt3(), buffer.g1()),
                )
            Mask.UNUSED_12 ->
                PlayerExtendedInfo.UnusedFields(
                    mask.bit,
                    listOf(buffer.g2Alt2(), buffer.g4Alt3(), buffer.g1Alt1()),
                )
            Mask.UNUSED_13 -> PlayerExtendedInfo.UnusedFields(mask.bit, listOf(buffer.g2(), buffer.g4(), buffer.g1()))
            Mask.UNUSED_15 ->
                PlayerExtendedInfo.UnusedFields(
                    mask.bit,
                    listOf(buffer.g2Alt3(), buffer.g4(), buffer.g1()),
                )
            Mask.UNUSED_16 ->
                PlayerExtendedInfo.UnusedFields(
                    mask.bit,
                    listOf(buffer.g2(), buffer.g4Alt2(), buffer.g1Alt1()),
                )
            Mask.UNUSED_2 ->
                PlayerExtendedInfo.UnusedFields(
                    mask.bit,
                    listOf(buffer.g1(), buffer.g2(), buffer.g2Alt3(), buffer.g2Alt1()),
                )
            Mask.SEQUENCE -> PlayerExtendedInfo.Sequence(List(4) { buffer.gSmart2or4null() }, buffer.g1Alt1())
            Mask.CLAN_MEMBER -> PlayerExtendedInfo.ClanMember(buffer.g1Alt2() == 1)
            Mask.FACE_ENTITY -> PlayerExtendedInfo.FaceEntity(buffer.g3Alt1())
            Mask.VARP_DELTA -> PlayerVariableMaskDecoder.decode(buffer, full = false)
            Mask.HITMARKS_AND_HEADBARS_V1 -> PlayerHitMaskDecoder.decode(buffer, wide = false)
            Mask.HEAD_ICONS -> decodeHeadIcons(buffer)
            Mask.SAY_V2 -> PlayerExtendedInfo.SayV2(buffer.readNativeString(), buffer.g1() and SAY_FLAG != 0)
            Mask.EXACT_MOVE ->
                PlayerExtendedInfo.ExactMove(
                    deltaX1 = buffer.g1s(),
                    deltaZ1 = buffer.g1sAlt3(),
                    deltaX2 = buffer.g1sAlt2Wrapped(),
                    deltaZ2 = buffer.g1sAlt3(),
                    deltaLevel1 = buffer.g1s(),
                    deltaLevel2 = buffer.g1sAlt2Wrapped(),
                    delay1 = buffer.g2Alt1(),
                    delay2 = buffer.g2Alt1(),
                    angle = buffer.g2Alt2(),
                )
            Mask.TINTING ->
                PlayerExtendedInfo.Tinting(
                    hue = buffer.g1Alt3(),
                    saturation = buffer.g1Alt1(),
                    lightness = buffer.g1Alt1(),
                    weight = buffer.g1Alt3(),
                    start = buffer.g2Alt1(),
                    end = buffer.g2Alt3(),
                )
            Mask.VARP_FULL -> PlayerVariableMaskDecoder.decode(buffer, full = true)
            Mask.HITMARKS_AND_HEADBARS_V2 -> PlayerHitMaskDecoder.decode(buffer, wide = true)
            Mask.ATTACHMENTS -> PlayerAttachmentMaskDecoder.decode(buffer)
            Mask.PLAYER_STATUS -> PlayerExtendedInfo.PlayerStatus(buffer.g1Alt2())
            Mask.SAY_V1 -> PlayerExtendedInfo.SayV1(buffer.readNativeString())
            Mask.FACE_ANGLE -> PlayerExtendedInfo.FaceAngle(buffer.g2Alt2())
            Mask.APPEARANCE -> decodeAppearance(buffer, definitions)
        }
    }

    private fun decodeSpotanims(buffer: JagByteBuf): PlayerExtendedInfo.Spotanims {
        val removals = buffer.readSpotanimRemovals()
        val additions =
            List(buffer.g1()) {
                PlayerExtendedInfo.Spotanim(
                    buffer.g1Alt3(),
                    buffer.g2Alt3(),
                    buffer.g4(),
                    buffer.g1Alt2(),
                    buffer.g3Alt3(),
                )
            }
        return PlayerExtendedInfo.Spotanims(removals, additions)
    }

    private fun decodeAppearance(
        buffer: JagByteBuf,
        definitions: Rs3AppearanceDefinitions?,
    ): PlayerExtendedInfo {
        val length = buffer.g1Alt3()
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
        val length = buffer.g1Alt1()
        require(length <= buffer.readableBytes()) { "Truncated player head-icon envelope" }
        // The native mask skips the embedded decoder entirely for a zero-length envelope.
        if (length == 0) return PlayerExtendedInfo.HeadIcons(update = false, slots = emptyList())
        val bytes = ByteArray(length)
        for (index in bytes.indices) bytes[index] = buffer.g1Alt1().toByte()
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
