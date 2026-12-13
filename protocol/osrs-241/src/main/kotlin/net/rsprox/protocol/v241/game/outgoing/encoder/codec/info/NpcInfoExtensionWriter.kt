package net.rsprox.protocol.v241.game.outgoing.encoder.codec.info

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.BaseAnimationSetExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.BodyCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.CombatLevelChangeExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.HeadCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.HeadIconCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.NameChangeExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.TransformationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.customisation.ModelCustomisation
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.customisation.ResetCustomisation
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.EnabledOpsExtendedInfo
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

private val npcExtensionOrder =
    listOf(
        0x4,
        0x80,
        0x200,
        0x1000000,
        0x800,
        0x80000,
        0x2000000,
        0x8,
        0x100000,
        0x4000,
        0x1000,
        0x20,
        0x800000,
        0x40,
        0x8000,
        0x400,
        0x100,
        0x2,
        0x10000,
        0x400000,
    )

internal fun JagByteBuf.writeNpcExtensions(blocks: List<ExtendedInfo>) {
    val ordered = orderedEntityBlocks(blocks, npcExtensionOrder, ::npcExtensionFlag)
    writeEntityMask(ordered.keys.fold(0, Int::or), 0x10, 0x2000, 0x40000)
    for (block in ordered.values) {
        when (block) {
            is SpotanimExtendedInfo -> {
                require(block.spotanims.size <= UByte.MAX_VALUE.toInt()) { "Too many spot animations" }
                p1Alt3(block.spotanims.size)
                for ((slot, anim) in block.spotanims) {
                    p1Alt2(slot)
                    p2Alt3(anim.id)
                    p4Alt1((anim.height shl 16) or anim.delay)
                    p1((anim.loop == true).toInt())
                }
            }
            is FreezeExtendedInfo -> {
                p2Alt1(block.delay)
                p2(block.duration)
                p1Alt2(block.cancelSequence.toInt())
            }
            is ExactMoveExtendedInfo -> {
                p1Alt3(block.deltaX1)
                p1(block.deltaZ1)
                p1Alt1(block.deltaX2)
                p1Alt1(block.deltaZ2)
                p2Alt3(block.delay1)
                p2Alt3(block.delay2)
                p2Alt3(block.direction)
            }
            is BodyCustomisationExtendedInfo ->
                when {
                    block.format == BodyCustomisationExtendedInfo.Format.V3 -> writeBodyCustomisationV3(block)
                    block.format == BodyCustomisationExtendedInfo.Format.V2 -> writeBodyCustomisationV2(block)
                    block.format == BodyCustomisationExtendedInfo.Format.V4 -> writeBodyCustomisationV4(block)
                    block.format == null -> writeBodyCustomisationV4(block)
                    else -> error("Unsupported BodyCustomisation format")
                }
            is CombatLevelChangeExtendedInfo -> p4(block.level)
            is HeadCustomisationExtendedInfo -> writeHeadCustomisation(block)
            is HeadbarExtendedInfo -> writeHeadbars(block.headbars, { p1(it) }, { p1Alt3(it) }, { p1(it) })
            is SequenceExtendedInfo -> {
                p2Alt1(block.id)
                p1Alt1(block.delay)
            }
            is TintingExtendedInfo -> {
                p2Alt1(block.start)
                p2(block.end)
                p1Alt1(block.hue)
                p1Alt1(block.saturation)
                p1Alt2(block.lightness)
                p1Alt3(block.weight)
            }
            is FaceExtendedInfo -> writeFace(block) { p1Alt2(it) }
            is HeadIconCustomisationExtendedInfo -> writeHeadIcons(block)
            is SayExtendedInfo -> writeEntityString(block.text)
            is TransparencyExtendedInfo -> {
                p2Alt1(block.start)
                p2(block.end)
                p1Alt2(block.startTransparency)
                p1Alt3(block.endTransparency)
                p1(block.useStartTransparency.toInt())
            }
            is NameChangeExtendedInfo -> writeEntityString(block.name)
            is EnabledOpsExtendedInfo -> p1Alt1(block.value)
            is TransformationExtendedInfo -> p2Alt2(block.id)
            is HitmarkExtendedInfo -> writeHitmarks(block) { p1Alt3(it) }
            is BaseAnimationSetExtendedInfo -> {
                val animations =
                    listOf(
                        block.turnLeftAnim,
                        block.turnRightAnim,
                        block.walkAnim,
                        block.walkAnimBack,
                        block.walkAnimLeft,
                        block.walkAnimRight,
                        block.runAnim,
                        block.runAnimBack,
                        block.runAnimLeft,
                        block.runAnimRight,
                        block.crawlAnim,
                        block.crawlAnimBack,
                        block.crawlAnimLeft,
                        block.crawlAnimRight,
                        block.readyAnim,
                    )
                p4Alt1(animations.foldIndexed(0) { index, mask, id -> if (id == null) mask else mask or (1 shl index) })
                for ((index, id) in animations.withIndex()) {
                    if (id == null) continue
                    when (index) {
                        0, 4, 5, 7 -> p2Alt1(id)
                        2, 3, 10 -> p2Alt2(id)
                        6, 8, 12 -> p2Alt3(id)
                        else -> p2(id)
                    }
                }
            }
        }
    }
}

private fun npcExtensionFlag(block: ExtendedInfo): Int =
    when (block) {
        is SpotanimExtendedInfo -> 0x4
        is FreezeExtendedInfo -> 0x80
        is ExactMoveExtendedInfo -> 0x200
        is BodyCustomisationExtendedInfo ->
            when {
                block.format == BodyCustomisationExtendedInfo.Format.V3 -> 0x1000000
                block.format == BodyCustomisationExtendedInfo.Format.V2 -> 0x100000
                block.format == BodyCustomisationExtendedInfo.Format.V4 -> 0x1000
                block.format == null -> 0x1000
                else -> error("Unsupported BodyCustomisation format")
            }
        is CombatLevelChangeExtendedInfo -> 0x800
        is HeadCustomisationExtendedInfo -> 0x80000
        is HeadbarExtendedInfo -> 0x2000000
        is SequenceExtendedInfo -> 0x8
        is TintingExtendedInfo -> 0x4000
        is FaceExtendedInfo -> 0x20
        is HeadIconCustomisationExtendedInfo -> 0x800000
        is SayExtendedInfo -> 0x40
        is TransparencyExtendedInfo -> 0x8000
        is NameChangeExtendedInfo -> 0x400
        is EnabledOpsExtendedInfo -> 0x100
        is TransformationExtendedInfo -> 0x2
        is HitmarkExtendedInfo -> 0x10000
        is BaseAnimationSetExtendedInfo -> 0x400000
        else -> throw IllegalArgumentException("Unsupported npc extension ${block::class.simpleName}")
    }

private fun JagByteBuf.writeHeadIcons(block: HeadIconCustomisationExtendedInfo) {
    require(block.groups.size == 8 && block.indices.size == 8) { "NPC head icons require eight slots" }
    var flags = 0
    for (slot in 0..<8) {
        if (block.groups[slot] != -1 || block.indices[slot] != -1) flags = flags or (1 shl slot)
    }
    p1(flags)
    for (slot in 0..<8) {
        if (flags and (1 shl slot) != 0) {
            pSmart2or4null(block.groups[slot])
            pSmart1or2null(block.indices[slot])
        }
    }
}

private fun JagByteBuf.writeBodyCustomisationV3(block: BodyCustomisationExtendedInfo) {
    if (block.type == ResetCustomisation) {
        p1Alt3(1)
        return
    }
    val custom = block.type as ModelCustomisation
    val composition = block.playerComposition
    p1Alt3(custom.flags(custom.mirror == true) or if (composition != null) 32 else 0)
    custom.models?.let { writeCustomisationList(it, { p1Alt1(it) }, { p4Alt1(it) }) }
    custom.recolours?.let { writeCustomisationList(it, { p1Alt2(it) }, { p2Alt3(it) }) }
    custom.retextures?.let { writeCustomisationList(it, { p1(it) }, { p2Alt1(it) }) }
    if (composition != null) {
        p1Alt2(composition.bodyType)
        writeCustomisationList(composition.identKit, { p1Alt1(it) }, { p2Alt2(it) })
    }
}

private fun JagByteBuf.writeHeadCustomisation(block: HeadCustomisationExtendedInfo) {
    if (block.type == ResetCustomisation) {
        p1Alt3(1)
        return
    }
    val custom = block.type as ModelCustomisation
    p1Alt3(custom.flags(custom.mirror != null))
    custom.models?.let { writeCustomisationList(it, { p1(it) }, { p4Alt1(it) }) }
    custom.recolours?.forEach { p2(it) }
    custom.retextures?.forEach { p2Alt1(it) }
    custom.mirror?.let { p1Alt3(it.toInt()) }
}

private fun JagByteBuf.writeBodyCustomisationV2(block: BodyCustomisationExtendedInfo) {
    if (block.type == ResetCustomisation) {
        p1(1)
        return
    }
    val custom = block.type as ModelCustomisation
    p1(custom.flags(custom.mirror != null))
    custom.models?.let { writeCustomisationList(it, { p1Alt2(it) }, { p4Alt1(it) }) }
    custom.recolours?.forEach { p2Alt1(it) }
    custom.retextures?.forEach { p2Alt2(it) }
    custom.mirror?.let { p1Alt3(it.toInt()) }
}

private fun JagByteBuf.writeBodyCustomisationV4(block: BodyCustomisationExtendedInfo) {
    if (block.type == ResetCustomisation) {
        p1Alt1(1)
        return
    }
    val custom = block.type as ModelCustomisation
    val composition = block.playerComposition
    p1Alt1(custom.flags(custom.mirror == true) or if (composition != null) 32 else 0)
    custom.models?.let { writeCustomisationList(it, { p1Alt3(it) }, { p4(it) }) }
    val colour = custom.recolAll
    if (colour != null || custom.recolours != null) {
        p1((colour != null).toInt())
        if (colour != null) p2Alt3(colour)
        if (colour == null || colour == 65535) {
            writeCustomisationList(requireNotNull(custom.recolours), { p1Alt1(it) }, { p2Alt1(it) })
        }
    }
    custom.retextures?.let { writeCustomisationList(it, { p1(it) }, { p2Alt1(it) }) }
    if (composition != null) {
        p1Alt2(composition.bodyType)
        writeCustomisationList(composition.identKit, { p1Alt1(it) }, { p2Alt3(it) })
    }
}

private fun ModelCustomisation.flags(mirror: Boolean): Int {
    var flags = 0
    if (models != null) flags = flags or 2
    if (recolours != null || recolAll != null) flags = flags or 4
    if (retextures != null) flags = flags or 8
    if (mirror) flags = flags or 16
    return flags
}

private inline fun writeCustomisationList(
    values: List<Int>,
    writeCount: (Int) -> Unit,
    writeValue: (Int) -> Unit,
) {
    require(values.size <= 255) { "Too many NPC customisation entries" }
    writeCount(values.size)
    values.forEach(writeValue)
}
