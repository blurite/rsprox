package net.rsprox.protocol.v239.game.outgoing.encoder.codec.info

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
        0x800000,
        0x8000,
        0x400000,
        0x1000,
        0x80000,
        0x200,
        0x2000000,
        0x1000000,
        0x80,
        0x2,
        0x100,
        0x400,
        0x100000,
        0x20,
        0x20000,
        0x40000,
        0x4000,
        0x1,
        0x8,
    )

internal fun JagByteBuf.writeNpcExtensions(blocks: List<ExtendedInfo>) {
    val ordered = orderedEntityBlocks(blocks, npcExtensionOrder, ::npcExtensionFlag)
    writeEntityMask(ordered.keys.fold(0, Int::or), 0x40, 0x800, 0x200000)
    for (block in ordered.values) {
        when (block) {
            is BodyCustomisationExtendedInfo ->
                when {
                    block.format == BodyCustomisationExtendedInfo.Format.V2 -> writeBodyCustomisationV2(block)
                    block.format == BodyCustomisationExtendedInfo.Format.V3 -> writeBodyCustomisationV3(block)
                    block.format == null -> writeBodyCustomisationV3(block)
                    else -> error("Unsupported BodyCustomisation format")
                }
            is CombatLevelChangeExtendedInfo -> p4Alt1(block.level)
            is HeadIconCustomisationExtendedInfo -> writeHeadIcons(block)
            is EnabledOpsExtendedInfo -> p1Alt2(block.value)
            is HitmarkExtendedInfo -> writeHitmarks(block) { p1Alt1(it) }
            is ExactMoveExtendedInfo -> {
                p1Alt3(block.deltaX1)
                p1(block.deltaZ1)
                p1Alt1(block.deltaX2)
                p1(block.deltaZ2)
                p2Alt3(block.delay1)
                p2Alt2(block.delay2)
                p2Alt2(block.direction)
            }
            is HeadbarExtendedInfo -> writeHeadbars(block.headbars, { p1Alt2(it) }, { p1Alt1(it) }, { p1Alt3(it) })
            is SequenceExtendedInfo -> {
                p2(block.id)
                p1Alt2(block.delay)
            }
            is SayExtendedInfo -> writeEntityString(block.text)
            is TintingExtendedInfo -> {
                p2Alt1(block.start)
                p2Alt2(block.end)
                p1(block.hue)
                p1Alt1(block.saturation)
                p1Alt1(block.lightness)
                p1Alt1(block.weight)
            }
            is TransparencyExtendedInfo -> {
                p2Alt3(block.start)
                p2(block.end)
                p1Alt1(block.startTransparency)
                p1Alt2(block.endTransparency)
                p1Alt2(block.useStartTransparency.toInt())
            }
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
                        0, 4, 10, 14 -> p2(id)
                        3, 11, 13 -> p2Alt1(id)
                        8, 9, 12 -> p2Alt2(id)
                        else -> p2Alt3(id)
                    }
                }
            }
            is FreezeExtendedInfo -> {
                p2(block.delay)
                p2(block.duration)
                p1Alt2(block.cancelSequence.toInt())
            }
            is HeadCustomisationExtendedInfo -> writeHeadCustomisation(block)
            is SpotanimExtendedInfo -> {
                require(block.spotanims.size <= UByte.MAX_VALUE.toInt()) { "Too many spot animations" }
                p1Alt2(block.spotanims.size)
                for ((slot, anim) in block.spotanims) {
                    p1(slot)
                    p2(anim.id)
                    p4Alt2((anim.height shl 16) or anim.delay)
                }
            }
            is NameChangeExtendedInfo -> writeEntityString(block.name)
            is TransformationExtendedInfo -> p2Alt3(block.id)
            is FaceExtendedInfo -> writeFace(block) { p1Alt1(it) }
        }
    }
}

private fun npcExtensionFlag(block: ExtendedInfo): Int =
    when (block) {
        is BodyCustomisationExtendedInfo ->
            when {
                block.format == BodyCustomisationExtendedInfo.Format.V2 -> 0x800000
                block.format == BodyCustomisationExtendedInfo.Format.V3 -> 0x2000000
                block.format == null -> 0x2000000
                else -> error("Unsupported BodyCustomisation format")
            }
        is CombatLevelChangeExtendedInfo -> 0x8000
        is HeadIconCustomisationExtendedInfo -> 0x400000
        is EnabledOpsExtendedInfo -> 0x1000
        is HitmarkExtendedInfo -> 0x80000
        is ExactMoveExtendedInfo -> 0x200
        is HeadbarExtendedInfo -> 0x1000000
        is SequenceExtendedInfo -> 0x80
        is SayExtendedInfo -> 0x2
        is TintingExtendedInfo -> 0x100
        is TransparencyExtendedInfo -> 0x400
        is BaseAnimationSetExtendedInfo -> 0x100000
        is FreezeExtendedInfo -> 0x20
        is HeadCustomisationExtendedInfo -> 0x20000
        is SpotanimExtendedInfo -> 0x40000
        is NameChangeExtendedInfo -> 0x4000
        is TransformationExtendedInfo -> 0x1
        is FaceExtendedInfo -> 0x8
        else -> throw IllegalArgumentException("Unsupported npc extension ${block::class.simpleName}")
    }

private fun JagByteBuf.writeHeadIcons(block: HeadIconCustomisationExtendedInfo) {
    require(block.groups.size == 8 && block.indices.size == 8) { "NPC head icons require eight slots" }
    var flags = 0
    for (slot in 0..<8) {
        if (block.groups[slot] != -1 || block.indices[slot] != -1) flags = flags or (1 shl slot)
    }
    p1Alt3(flags)
    for (slot in 0..<8) {
        if (flags and (1 shl slot) != 0) {
            pSmart2or4null(block.groups[slot])
            pSmart1or2null(block.indices[slot])
        }
    }
}

private fun JagByteBuf.writeBodyCustomisationV2(block: BodyCustomisationExtendedInfo) {
    if (block.type == ResetCustomisation) {
        p1(1)
        return
    }
    val custom = block.type as ModelCustomisation
    p1(custom.flags(custom.mirror != null))
    custom.models?.let { writeCustomisationList(it, { p1(it) }, { p4Alt1(it) }) }
    custom.recolours?.forEach { p2(it) }
    custom.retextures?.forEach { p2Alt1(it) }
    custom.mirror?.let { p1(it.toInt()) }
}

private fun JagByteBuf.writeBodyCustomisationV3(block: BodyCustomisationExtendedInfo) {
    if (block.type == ResetCustomisation) {
        p1Alt2(1)
        return
    }
    val custom = block.type as ModelCustomisation
    val composition = block.playerComposition
    p1Alt2(custom.flags(custom.mirror == true) or if (composition != null) 32 else 0)
    custom.models?.let { writeCustomisationList(it, { p1Alt1(it) }, { p4(it) }) }
    custom.recolours?.let { writeCustomisationList(it, { p1Alt2(it) }, { p2Alt1(it) }) }
    custom.retextures?.let { writeCustomisationList(it, { p1Alt2(it) }, { p2Alt3(it) }) }
    if (composition != null) {
        p1Alt1(composition.bodyType)
        writeCustomisationList(composition.identKit, { p1Alt1(it) }, { p2(it) })
    }
}

private fun JagByteBuf.writeHeadCustomisation(block: HeadCustomisationExtendedInfo) {
    if (block.type == ResetCustomisation) {
        p1Alt1(1)
        return
    }
    val custom = block.type as ModelCustomisation
    p1Alt1(custom.flags(custom.mirror != null))
    custom.models?.let { writeCustomisationList(it, { p1Alt3(it) }, { p4Alt2(it) }) }
    custom.recolours?.forEach { p2Alt2(it) }
    custom.retextures?.forEach { p2Alt2(it) }
    custom.mirror?.let { p1Alt2(it.toInt()) }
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
