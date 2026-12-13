package net.rsprox.protocol.v241.game.outgoing.encoder.codec.info

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.AppearanceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.ChatExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.MoveSpeedExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.NameExtrasExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.ObjTypeCustomisation
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.PlayerResetExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.TemporaryMoveSpeedExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExactMoveExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.FaceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.FreezeExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.HeadbarExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.HitmarkExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SayExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SequenceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SpotanimExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.TintingExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.TransparencyExtendedInfo
import net.rsprox.protocol.toInt

private val playerExtensionOrder =
    listOf(
        0x10,
        0x100,
        0x20,
        0x8000,
        0x4,
        0x80000,
        0x2,
        0x4000,
        0x400,
        0x20000,
        0x1000,
        0x40,
        0x800,
        0x10000,
        0x8,
        0x40000,
    )

internal fun JagByteBuf.writePlayerExtensions(
    blocks: List<ExtendedInfo>,
    huffman: HuffmanCodec,
) {
    val ordered = orderedEntityBlocks(blocks, playerExtensionOrder, ::playerExtensionFlag)
    writeEntityMask(ordered.keys.fold(0, Int::or), 0x80, 0x2000)
    for (block in ordered.values) {
        when (block) {
            is SayExtendedInfo -> writeEntityString(block.text)
            is MoveSpeedExtendedInfo -> p1Alt1(block.speed)
            is FaceExtendedInfo -> writeFace(block) { p1Alt3(it) }
            is NameExtrasExtendedInfo -> {
                writeEntityString(block.beforeName)
                writeEntityString(block.afterName)
                writeEntityString(block.afterCombatLevel)
            }
            is SpotanimExtendedInfo -> {
                require(block.spotanims.size <= UByte.MAX_VALUE.toInt()) { "Too many spot animations" }
                p1Alt2(block.spotanims.size)
                for ((slot, anim) in block.spotanims) {
                    p1Alt2(slot)
                    p2Alt2(anim.id)
                    p4((anim.height shl 16) or anim.delay)
                    p1((anim.loop == true).toInt())
                }
            }
            is HeadbarExtendedInfo -> writeHeadbars(block.headbars, { p1(it) }, { p1Alt3(it) }, { p1Alt1(it) })
            is AppearanceExtendedInfo -> writeAppearance(block)
            is TemporaryMoveSpeedExtendedInfo -> p1Alt1(block.speed)
            is ChatExtendedInfo -> writeChat(block, huffman)
            is HitmarkExtendedInfo -> writeHitmarks(block) { p1(it) }
            is TintingExtendedInfo -> {
                p2(block.start)
                p2Alt1(block.end)
                p1Alt2(block.hue)
                p1(block.saturation)
                p1Alt2(block.lightness)
                p1Alt3(block.weight)
            }
            is SequenceExtendedInfo -> {
                p2Alt2(block.id)
                p1Alt1(block.delay)
            }
            is ExactMoveExtendedInfo -> {
                p1Alt1(block.deltaX1)
                p1(block.deltaZ1)
                p1Alt1(block.deltaX2)
                p1Alt3(block.deltaZ2)
                p2Alt1(block.delay1)
                p2Alt2(block.delay2)
                p2Alt2(block.direction)
            }
            is TransparencyExtendedInfo -> {
                p2Alt3(block.start)
                p2Alt3(block.end)
                p1Alt1(block.startTransparency)
                p1Alt1(block.endTransparency)
                p1Alt3(block.useStartTransparency.toInt())
            }
            is PlayerResetExtendedInfo -> p1(block.value)
            is FreezeExtendedInfo -> {
                p2Alt1(block.delay)
                p2Alt1(block.duration)
                p1Alt3(block.cancelSequence.toInt())
            }
        }
    }
}

private fun playerExtensionFlag(block: ExtendedInfo): Int =
    when (block) {
        is SayExtendedInfo -> 0x10
        is MoveSpeedExtendedInfo -> 0x100
        is FaceExtendedInfo -> 0x20
        is NameExtrasExtendedInfo -> 0x8000
        is SpotanimExtendedInfo -> 0x4
        is HeadbarExtendedInfo -> 0x80000
        is AppearanceExtendedInfo -> 0x2
        is TemporaryMoveSpeedExtendedInfo -> 0x4000
        is ChatExtendedInfo -> 0x400
        is HitmarkExtendedInfo -> 0x20000
        is TintingExtendedInfo -> 0x1000
        is SequenceExtendedInfo -> 0x40
        is ExactMoveExtendedInfo -> 0x800
        is TransparencyExtendedInfo -> 0x10000
        is PlayerResetExtendedInfo -> 0x8
        is FreezeExtendedInfo -> 0x40000
        else -> throw IllegalArgumentException("Unsupported player extension ${block::class.simpleName}")
    }

private fun JagByteBuf.writeAppearance(block: AppearanceExtendedInfo) {
    val scratch = Unpooled.buffer()
    try {
        JagByteBuf(scratch).writeAppearanceFields(block)
        require(scratch.readableBytes() <= 255) { "Encoded player appearance exceeds 255 bytes" }
        p1Alt2(scratch.readableBytes())
        pdataAlt1(scratch)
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
    val wear = custom.manWear != -1 || custom.womanWear != -1
    val head = custom.manHead != -1 || custom.womanHead != -1
    val colour = custom.overrideColour != null || custom.colour != null
    var flags = 0
    if (custom.recolours != null) flags = flags or 1
    if (custom.retextures != null) flags = flags or 2
    if (wear) flags = flags or 4
    if (head) flags = flags or 8
    if (colour) flags = flags or 16
    p1(flags)
    custom.recolours?.let { writeReplacements(it) }
    custom.retextures?.let { writeReplacements(it) }
    if (colour) {
        p1(requireNotNull(custom.overrideColour).toInt())
        p2(requireNotNull(custom.colour))
    }
    if (wear) {
        p4(custom.manWear)
        p4(custom.womanWear)
    }
    if (head) {
        p4(custom.manHead)
        p4(custom.womanHead)
    }
}

private fun JagByteBuf.writeReplacements(replacements: List<ObjTypeCustomisation.Replacement>) {
    require(replacements.size <= 255) { "Too many item customisations" }
    p1(replacements.size)
    for ((index, value) in replacements) {
        p1(index)
        p2(value)
    }
}

private fun JagByteBuf.writeChat(
    block: ChatExtendedInfo,
    huffman: HuffmanCodec,
) {
    val patternSize = if (block.colour in 13..20) block.colour - 12 else 0
    require((block.pattern?.size ?: 0) == patternSize) { "Player chat pattern does not match its colour" }
    p2Alt1((block.colour shl 8) or block.effects)
    p1Alt1(block.modIcon)
    p1Alt2(block.autotyper.toInt())
    val scratch = Unpooled.buffer()
    try {
        huffman.encode(scratch, block.text)
        require(scratch.readableBytes() <= 255) { "Encoded entity chat exceeds 255 bytes" }
        p1Alt1(scratch.readableBytes())
        pdataAlt1(scratch)
    } finally {
        scratch.release()
    }
    block.pattern?.forEach { p1Alt3(it.toInt()) }
}
