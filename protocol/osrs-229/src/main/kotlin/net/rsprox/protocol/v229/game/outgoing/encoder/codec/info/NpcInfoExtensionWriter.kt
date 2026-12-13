package net.rsprox.protocol.v229.game.outgoing.encoder.codec.info

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.BaseAnimationSetExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.BodyCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.CombatLevelChangeExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.FaceCoordExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.HeadCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.HeadIconCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.NameChangeExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.TransformationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.customisation.ModelCustomisation
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.customisation.ResetCustomisation
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.EnabledOpsExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExactMoveExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.FacePathingEntityExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.HitExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SayExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SequenceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SpotanimExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.TintingExtendedInfo
import net.rsprox.protocol.toInt

private val npcExtensionOrder =
    listOf(
        0x2,
        0x100,
        0x4,
        0x20,
        0x4000,
        0x40000,
        0x8,
        0x80,
        0x10000,
        0x1000,
        0x20000,
        0x2000,
        0x200,
        0x40,
        0x8000,
        0x800,
    )

internal fun JagByteBuf.writeNpcExtensions(blocks: List<ExtendedInfo>) {
    val ordered = orderedEntityBlocks(blocks, npcExtensionOrder, ::npcExtensionFlag)
    writeEntityMask(ordered.keys.fold(0, Int::or), 0x10, 0x400)
    for (block in ordered.values) {
        when (block) {
            is HitExtendedInfo -> {
                writeLegacyHits(block) { p1Alt3(it) }
                writeHeadbars(block.headbars, { p1Alt3(it) }, { p1Alt2(it) }, { p1Alt2(it) })
            }
            is TintingExtendedInfo -> {
                p2Alt2(block.start)
                p2Alt2(block.end)
                p1(block.hue)
                p1Alt3(block.saturation)
                p1(block.lightness)
                p1Alt2(block.weight)
            }
            is SayExtendedInfo -> writeEntityString(block.text)
            is SequenceExtendedInfo -> {
                p2Alt2(block.id)
                p1(block.delay)
            }
            is EnabledOpsExtendedInfo -> p1Alt2(block.value)
            is SpotanimExtendedInfo -> {
                require(block.spotanims.size <= UByte.MAX_VALUE.toInt()) { "Too many spot animations" }
                p1Alt1(block.spotanims.size)
                for ((slot, anim) in block.spotanims) {
                    p1Alt1(slot)
                    p2Alt2(anim.id)
                    p4Alt2((anim.height shl 16) or anim.delay)
                }
            }
            is FacePathingEntityExtendedInfo -> {
                p2Alt2(block.index)
                p1Alt3(block.index ushr 16)
            }
            is TransformationExtendedInfo -> p2(block.id)
            is HeadIconCustomisationExtendedInfo -> writeHeadIcons(block)
            is NameChangeExtendedInfo -> writeEntityString(block.name)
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
                        3 -> p2Alt1(id)
                        4, 11 -> p2Alt2(id)
                        5, 7, 9, 10, 14 -> p2Alt3(id)
                        else -> p2(id)
                    }
                }
            }
            is CombatLevelChangeExtendedInfo -> p4Alt3(block.level)
            is HeadCustomisationExtendedInfo -> writeHeadCustomisation(block)
            is FaceCoordExtendedInfo -> {
                p2Alt2(block.x)
                p2Alt3(block.z)
                p1(block.instant.toInt())
            }
            is BodyCustomisationExtendedInfo -> writeLegacyBodyCustomisation(block)
            is ExactMoveExtendedInfo -> {
                p1Alt2(block.deltaX1)
                p1(block.deltaZ1)
                p1Alt1(block.deltaX2)
                p1Alt3(block.deltaZ2)
                p2Alt3(block.delay1)
                p2Alt3(block.delay2)
                p2Alt3(block.direction)
            }
        }
    }
}

private fun npcExtensionFlag(block: ExtendedInfo): Int =
    when (block) {
        is HitExtendedInfo -> 0x2
        is TintingExtendedInfo -> 0x100
        is SayExtendedInfo -> 0x4
        is SequenceExtendedInfo -> 0x20
        is EnabledOpsExtendedInfo -> 0x4000
        is SpotanimExtendedInfo -> 0x40000
        is FacePathingEntityExtendedInfo -> 0x8
        is TransformationExtendedInfo -> 0x80
        is HeadIconCustomisationExtendedInfo -> 0x10000
        is NameChangeExtendedInfo -> 0x1000
        is BaseAnimationSetExtendedInfo -> 0x20000
        is CombatLevelChangeExtendedInfo -> 0x2000
        is HeadCustomisationExtendedInfo -> 0x200
        is FaceCoordExtendedInfo -> 0x40
        is BodyCustomisationExtendedInfo -> 0x8000
        is ExactMoveExtendedInfo -> 0x800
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

private fun JagByteBuf.writeHeadCustomisation(block: HeadCustomisationExtendedInfo) {
    if (block.type == ResetCustomisation) {
        p1(1)
        return
    }
    val custom = block.type as ModelCustomisation
    p1(custom.flags(custom.mirror != null))
    custom.models?.let { writeCustomisationList(it, { p1(it) }, { p2Alt2(it) }) }
    custom.recolours?.forEach { p2Alt3(it) }
    custom.retextures?.forEach { p2Alt3(it) }
    custom.mirror?.let { p1Alt2(it.toInt()) }
}

private fun JagByteBuf.writeLegacyBodyCustomisation(block: BodyCustomisationExtendedInfo) {
    if (block.type == ResetCustomisation) {
        p1Alt1(1)
        return
    }
    val custom = block.type as ModelCustomisation
    p1Alt1(custom.flags(custom.mirror != null))
    custom.models?.let { writeCustomisationList(it, { p1Alt3(it) }, { p2Alt1(it) }) }
    custom.recolours?.forEach { p2Alt3(it) }
    custom.retextures?.forEach { p2(it) }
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
