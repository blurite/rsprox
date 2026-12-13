package net.rsprox.protocol.v232.game.outgoing.encoder.codec.info

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.AppearanceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.ChatExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.MoveSpeedExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.NameExtrasExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.ObjTypeCustomisation
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.TemporaryMoveSpeedExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExactMoveExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.FaceAngleExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.FacePathingEntityExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.HitExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SayExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SequenceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SpotanimExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.TintingExtendedInfo
import net.rsprox.protocol.toInt

private val playerExtensionOrder =
    listOf(
        0x1,
        0x2000,
        0x4,
        0x800,
        0x40,
        0x8000,
        0x10000,
        0x4000,
        0x1000,
        0x2,
        0x10,
        0x80,
        0x200,
    )

internal fun JagByteBuf.writePlayerExtensions(
    blocks: List<ExtendedInfo>,
    huffman: HuffmanCodec,
) {
    val ordered = orderedEntityBlocks(blocks, playerExtensionOrder, ::playerExtensionFlag)
    writeEntityMask(ordered.keys.fold(0, Int::or), 0x20, 0x400)
    for (block in ordered.values) {
        when (block) {
            is SayExtendedInfo -> writeEntityString(block.text)
            is ChatExtendedInfo -> writeChat(block, huffman)
            is AppearanceExtendedInfo -> writeAppearance(block)
            is NameExtrasExtendedInfo -> {
                writeEntityString(block.beforeName)
                writeEntityString(block.afterName)
                writeEntityString(block.afterCombatLevel)
            }
            is SequenceExtendedInfo -> {
                p2Alt2(block.id)
                p1Alt3(block.delay)
            }
            is TintingExtendedInfo -> {
                p2(block.start)
                p2(block.end)
                p1Alt2(block.hue)
                p1Alt3(block.saturation)
                p1Alt3(block.lightness)
                p1Alt3(block.weight)
            }
            is SpotanimExtendedInfo -> {
                require(block.spotanims.size <= UByte.MAX_VALUE.toInt()) { "Too many spot animations" }
                p1Alt2(block.spotanims.size)
                for ((slot, anim) in block.spotanims) {
                    p1Alt3(slot)
                    p2Alt2(anim.id)
                    p4Alt2((anim.height shl 16) or anim.delay)
                }
            }
            is MoveSpeedExtendedInfo -> p1Alt1(block.speed)
            is ExactMoveExtendedInfo -> {
                p1Alt1(block.deltaX1)
                p1(block.deltaZ1)
                p1Alt3(block.deltaX2)
                p1Alt2(block.deltaZ2)
                p2Alt2(block.delay1)
                p2(block.delay2)
                p2(block.direction)
            }
            is HitExtendedInfo -> {
                writeLegacyHits(block) { p1Alt3(it) }
                writeHeadbars(block.headbars, { p1(it) }, { p1(it) }, { p1Alt2(it) })
            }
            is FaceAngleExtendedInfo -> p2Alt2(block.angle)
            is FacePathingEntityExtendedInfo -> {
                p2Alt3(block.index)
                p1Alt2(block.index ushr 16)
            }
            is TemporaryMoveSpeedExtendedInfo -> p1Alt3(block.speed)
        }
    }
}

private fun playerExtensionFlag(block: ExtendedInfo): Int =
    when (block) {
        is SayExtendedInfo -> 0x1
        is ChatExtendedInfo -> 0x2000
        is AppearanceExtendedInfo -> 0x4
        is NameExtrasExtendedInfo -> 0x800
        is SequenceExtendedInfo -> 0x40
        is TintingExtendedInfo -> 0x8000
        is SpotanimExtendedInfo -> 0x10000
        is MoveSpeedExtendedInfo -> 0x4000
        is ExactMoveExtendedInfo -> 0x1000
        is HitExtendedInfo -> 0x2
        is FaceAngleExtendedInfo -> 0x10
        is FacePathingEntityExtendedInfo -> 0x80
        is TemporaryMoveSpeedExtendedInfo -> 0x200
        else -> throw IllegalArgumentException("Unsupported player extension ${block::class.simpleName}")
    }

private fun JagByteBuf.writeChat(
    block: ChatExtendedInfo,
    huffman: HuffmanCodec,
) {
    val patternSize = if (block.colour in 13..20) block.colour - 12 else 0
    require((block.pattern?.size ?: 0) == patternSize) { "Player chat pattern does not match its colour" }
    p2Alt3((block.colour shl 8) or block.effects)
    p1Alt1(block.modIcon)
    p1Alt3(block.autotyper.toInt())
    val scratch = Unpooled.buffer()
    try {
        huffman.encode(scratch, block.text)
        require(scratch.readableBytes() <= 255) { "Encoded entity chat exceeds 255 bytes" }
        p1Alt3(scratch.readableBytes())
        pdataAlt1(scratch)
    } finally {
        scratch.release()
    }
    block.pattern?.forEach { p1Alt1(it.toInt()) }
}

private fun JagByteBuf.writeAppearance(block: AppearanceExtendedInfo) {
    val scratch = Unpooled.buffer()
    try {
        JagByteBuf(scratch).writeAppearanceFields(block)
        require(scratch.readableBytes() <= 255) { "Encoded player appearance exceeds 255 bytes" }
        p1Alt2(scratch.readableBytes())
        pdataAlt2(scratch)
    } finally {
        scratch.release()
    }
}

private fun JagByteBuf.writeAppearanceFields(block: AppearanceExtendedInfo) {
    require(block.identKit.size == 12 && block.interfaceIdentKit.size == 12 && block.colours.size == 5) {
        "Invalid player equipment or colours"
    }
    p1(block.gender)
    p1(block.skullIcon)
    p1(block.overheadIcon)
    if (block.transformedNpcId >= 0) {
        p2(0xFFFF)
        p2(block.transformedNpcId)
    } else {
        require(block.identKit.first() != 0xFFFF) { "The first identity kit value is reserved for NPC transformations" }
        for (id in block.identKit) writeIdentityKit(id)
    }
    for (id in block.interfaceIdentKit) writeIdentityKit(id)
    for (colour in block.colours) p1(colour)
    p2(block.readyAnim)
    p2(block.turnAnim)
    p2(block.walkAnim)
    p2(block.walkAnimBack)
    p2(block.walkAnimLeft)
    p2(block.walkAnimRight)
    p2(block.runAnim)
    writeEntityString(block.name)
    p1(block.combatLevel)
    p2(block.skillLevel)
    p1(block.hidden.toInt())
    val slots = block.objTypeCustomisation
    require(slots == null || slots.size == 12) { "Invalid player customisation slots" }
    var flags = if (block.forceModelRefresh) 0x8000 else 0
    slots?.forEachIndexed { index, custom -> if (custom != null) flags = flags or (1 shl (12 - index)) }
    p2(flags)
    slots?.forEach { custom -> if (custom != null) writeItemCustomisation(custom) }
    writeEntityString(block.beforeName)
    writeEntityString(block.afterName)
    writeEntityString(block.afterCombatLevel)
    p1(block.textGender)
}

private fun JagByteBuf.writeIdentityKit(id: Int) {
    require(id == 0 || id in 256..65535) { "Invalid identity kit value $id" }
    if (id == 0) p1(0) else p2(id)
}

private fun JagByteBuf.writeItemCustomisation(custom: ObjTypeCustomisation) {
    require(
        custom.recolours == null && custom.retextures == null && custom.overrideColour == null && custom.colour == null,
    ) {
        "This revision uses packed replacement indices"
    }
    val wear = custom.manWear != -1 || custom.womanWear != -1
    val head = custom.manHead != -1 || custom.womanHead != -1
    var flags = 0
    if (custom.recolIndices != -1) flags = flags or 1
    if (custom.retexIndices != -1) flags = flags or 2
    if (wear) flags = flags or 4
    if (head) flags = flags or 8
    p1(flags)
    if (custom.recolIndices != -1) writePackedReplacements(custom.recolIndices, custom.recol1, custom.recol2)
    if (custom.retexIndices != -1) writePackedReplacements(custom.retexIndices, custom.retex1, custom.retex2)
    if (wear) {
        p2(custom.manWear)
        p2(custom.womanWear)
    }
    if (head) {
        p2(custom.manHead)
        p2(custom.womanHead)
    }
}

private fun JagByteBuf.writePackedReplacements(
    indices: Int,
    first: Int,
    second: Int,
) {
    p1(indices)
    if (indices and 15 != 15) p2(first)
    if (indices ushr 4 and 15 != 15) p2(second)
}
