package net.rsprox.protocol.v238.game.outgoing.encoder.codec.info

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
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.FaceAngleExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.FaceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.FacePathingEntityExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.HeadbarExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.HitmarkExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SayExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SequenceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SpotanimExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.TintingExtendedInfo
import net.rsprox.protocol.toInt

private val npcExtensionOrder =
    listOf(
        0x10,
        0x2000,
        0x400000,
        0x8,
        0x800,
        0x8000,
        0x200000,
        0x1000000,
        0x40000,
        0x20,
        0x400,
        0x10000,
        0x1,
        0x80,
        0x100000,
        0x800000,
        0x80000,
        0x4000,
    )

internal fun JagByteBuf.writeNpcExtensions(blocks: List<ExtendedInfo>) {
    val ordered = orderedEntityBlocks(blocks, npcExtensionOrder, ::npcExtensionFlag)
    writeEntityMask(ordered.keys.fold(0, Int::or), 0x2, 0x100, 0x20000)
    for (block in ordered.values) {
        when (block) {
            is FacePathingEntityExtendedInfo -> {
                p2(block.index)
                p1Alt2(block.index ushr 16)
            }
            is CombatLevelChangeExtendedInfo -> p4Alt2(block.level)
            is FaceAngleExtendedInfo -> {
                p2Alt1(block.angle)
                p1Alt2((block.instant == true).toInt())
            }
            is SequenceExtendedInfo -> {
                p2Alt3(block.id)
                p1Alt3(block.delay)
            }
            is NameChangeExtendedInfo -> writeEntityString(block.name)
            is EnabledOpsExtendedInfo -> p1(block.value)
            is SpotanimExtendedInfo -> {
                require(block.spotanims.size <= UByte.MAX_VALUE.toInt()) { "Too many spot animations" }
                p1Alt3(block.spotanims.size)
                for ((slot, anim) in block.spotanims) {
                    p1Alt3(slot)
                    p2(anim.id)
                    p4Alt1((anim.height shl 16) or anim.delay)
                }
            }
            is HeadbarExtendedInfo -> writeHeadbars(block.headbars, { p1Alt1(it) }, { p1(it) }, { p1Alt3(it) })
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
                p4(animations.foldIndexed(0) { index, mask, id -> if (id == null) mask else mask or (1 shl index) })
                for ((index, id) in animations.withIndex()) {
                    if (id == null) continue
                    when (index) {
                        1, 2, 6, 12 -> p2(id)
                        3, 9 -> p2Alt1(id)
                        7, 8 -> p2Alt2(id)
                        else -> p2Alt3(id)
                    }
                }
            }
            is SayExtendedInfo -> writeEntityString(block.text)
            is ExactMoveExtendedInfo -> {
                p1Alt3(block.deltaX1)
                p1(block.deltaZ1)
                p1Alt2(block.deltaX2)
                p1Alt1(block.deltaZ2)
                p2Alt3(block.delay1)
                p2(block.delay2)
                p2Alt2(block.direction)
            }
            is HitmarkExtendedInfo -> writeHitmarks(block) { p1(it) }
            is TransformationExtendedInfo -> p2Alt1(block.id)
            is FaceExtendedInfo -> writeFace(block) { p1Alt3(it) }
            is HeadIconCustomisationExtendedInfo -> writeHeadIcons(block)
            is BodyCustomisationExtendedInfo -> writeBodyCustomisationV2(block)
            is HeadCustomisationExtendedInfo -> writeHeadCustomisation(block)
            is TintingExtendedInfo -> {
                p2Alt3(block.start)
                p2Alt3(block.end)
                p1Alt3(block.hue)
                p1Alt2(block.saturation)
                p1Alt3(block.lightness)
                p1(block.weight)
            }
        }
    }
}

private fun npcExtensionFlag(block: ExtendedInfo): Int =
    when (block) {
        is FacePathingEntityExtendedInfo -> 0x10
        is CombatLevelChangeExtendedInfo -> 0x2000
        is FaceAngleExtendedInfo -> 0x400000
        is SequenceExtendedInfo -> 0x8
        is NameChangeExtendedInfo -> 0x800
        is EnabledOpsExtendedInfo -> 0x8000
        is SpotanimExtendedInfo -> 0x200000
        is HeadbarExtendedInfo -> 0x1000000
        is BaseAnimationSetExtendedInfo -> 0x40000
        is SayExtendedInfo -> 0x20
        is ExactMoveExtendedInfo -> 0x400
        is HitmarkExtendedInfo -> 0x10000
        is TransformationExtendedInfo -> 0x1
        is FaceExtendedInfo -> 0x80
        is HeadIconCustomisationExtendedInfo -> 0x100000
        is BodyCustomisationExtendedInfo -> 0x800000
        is HeadCustomisationExtendedInfo -> 0x80000
        is TintingExtendedInfo -> 0x4000
        else -> throw IllegalArgumentException("Unsupported npc extension ${block::class.simpleName}")
    }

private fun JagByteBuf.writeHeadIcons(block: HeadIconCustomisationExtendedInfo) {
    require(block.groups.size == 8 && block.indices.size == 8) { "NPC head icons require eight slots" }
    var flags = 0
    for (slot in 0..<8) {
        if (block.groups[slot] != -1 || block.indices[slot] != -1) flags = flags or (1 shl slot)
    }
    p1Alt2(flags)
    for (slot in 0..<8) {
        if (flags and (1 shl slot) != 0) {
            pSmart2or4null(block.groups[slot])
            pSmart1or2null(block.indices[slot])
        }
    }
}

private fun JagByteBuf.writeBodyCustomisationV2(block: BodyCustomisationExtendedInfo) {
    if (block.type == ResetCustomisation) {
        p1Alt1(1)
        return
    }
    val custom = block.type as ModelCustomisation
    p1Alt1(custom.flags(custom.mirror != null))
    custom.models?.let { writeCustomisationList(it, { p1(it) }, { p4Alt3(it) }) }
    custom.recolours?.forEach { p2Alt1(it) }
    custom.retextures?.forEach { p2Alt2(it) }
    custom.mirror?.let { p1(it.toInt()) }
}

private fun JagByteBuf.writeHeadCustomisation(block: HeadCustomisationExtendedInfo) {
    if (block.type == ResetCustomisation) {
        p1Alt2(1)
        return
    }
    val custom = block.type as ModelCustomisation
    p1Alt2(custom.flags(custom.mirror != null))
    custom.models?.let { writeCustomisationList(it, { p1Alt2(it) }, { p4Alt1(it) }) }
    custom.recolours?.forEach { p2Alt2(it) }
    custom.retextures?.forEach { p2Alt2(it) }
    custom.mirror?.let { p1Alt3(it.toInt()) }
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
