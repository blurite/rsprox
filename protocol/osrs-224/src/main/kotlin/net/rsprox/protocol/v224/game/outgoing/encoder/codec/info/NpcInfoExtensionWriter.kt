package net.rsprox.protocol.v224.game.outgoing.encoder.codec.info

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.BaseAnimationSetExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.BodyCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.CombatLevelChangeExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.FaceCoordExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.HeadCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.HeadIconCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.NameChangeExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.OldSpotanimExtendedInfo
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
        0x4,
        0x100,
        0x10000,
        0x200,
        0x20000,
        0x4000,
        0x40000,
        0x2000,
        0x1,
        0x8,
        0x800,
        0x1000,
        0x2,
        0x10,
        0x20,
        0x400,
        0x80,
    )

internal fun JagByteBuf.writeNpcExtensions(blocks: List<ExtendedInfo>) {
    val ordered = orderedEntityBlocks(blocks, npcExtensionOrder, ::npcExtensionFlag)
    writeEntityMask(ordered.keys.fold(0, Int::or), 0x40, 0x8000)
    for (block in ordered.values) {
        when (block) {
            is FacePathingEntityExtendedInfo -> {
                p2Alt2(block.index)
                p1(block.index ushr 16)
            }
            is CombatLevelChangeExtendedInfo -> p4Alt1(block.level)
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
                        0, 2, 3, 6 -> p2(id)
                        1, 7, 13, 14 -> p2Alt3(id)
                        8, 11 -> p2Alt2(id)
                        else -> p2Alt1(id)
                    }
                }
            }
            is TintingExtendedInfo -> {
                p2(block.start)
                p2Alt2(block.end)
                p1Alt2(block.hue)
                p1Alt1(block.saturation)
                p1(block.lightness)
                p1Alt3(block.weight)
            }
            is HeadIconCustomisationExtendedInfo -> writeHeadIcons(block)
            is BodyCustomisationExtendedInfo -> writeLegacyBodyCustomisation(block)
            is SpotanimExtendedInfo -> {
                require(block.spotanims.size <= UByte.MAX_VALUE.toInt()) { "Too many spot animations" }
                p1Alt1(block.spotanims.size)
                for ((slot, anim) in block.spotanims) {
                    p1Alt2(slot)
                    p2Alt2(anim.id)
                    p4Alt2((anim.height shl 16) or anim.delay)
                }
            }
            is NameChangeExtendedInfo -> writeEntityString(block.name)
            is FaceCoordExtendedInfo -> {
                p2Alt1(block.x)
                p2Alt3(block.z)
                p1Alt3(block.instant.toInt())
            }
            is HitExtendedInfo -> {
                writeLegacyHits(block) { p1Alt2(it) }
                writeHeadbars(block.headbars, { p1Alt2(it) }, { p1Alt2(it) }, { p1Alt3(it) })
            }
            is ExactMoveExtendedInfo -> {
                p1Alt1(block.deltaX1)
                p1Alt3(block.deltaZ1)
                p1Alt3(block.deltaX2)
                p1Alt3(block.deltaZ2)
                p2Alt3(block.delay1)
                p2Alt1(block.delay2)
                p2Alt1(block.direction)
            }
            is HeadCustomisationExtendedInfo -> writeHeadCustomisation(block)
            is TransformationExtendedInfo -> p2(block.id)
            is SequenceExtendedInfo -> {
                p2(block.id)
                p1Alt1(block.delay)
            }
            is OldSpotanimExtendedInfo -> {
                p2Alt3(block.id)
                p4((block.height shl 16) or block.delay)
            }
            is EnabledOpsExtendedInfo -> p1Alt1(block.value)
            is SayExtendedInfo -> writeEntityString(block.text)
        }
    }
}

private fun npcExtensionFlag(block: ExtendedInfo): Int =
    when (block) {
        is FacePathingEntityExtendedInfo -> 0x4
        is CombatLevelChangeExtendedInfo -> 0x100
        is BaseAnimationSetExtendedInfo -> 0x10000
        is TintingExtendedInfo -> 0x200
        is HeadIconCustomisationExtendedInfo -> 0x20000
        is BodyCustomisationExtendedInfo -> 0x4000
        is SpotanimExtendedInfo -> 0x40000
        is NameChangeExtendedInfo -> 0x2000
        is FaceCoordExtendedInfo -> 0x1
        is HitExtendedInfo -> 0x8
        is ExactMoveExtendedInfo -> 0x800
        is HeadCustomisationExtendedInfo -> 0x1000
        is TransformationExtendedInfo -> 0x2
        is SequenceExtendedInfo -> 0x10
        is OldSpotanimExtendedInfo -> 0x20
        is EnabledOpsExtendedInfo -> 0x400
        is SayExtendedInfo -> 0x80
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

private fun JagByteBuf.writeLegacyBodyCustomisation(block: BodyCustomisationExtendedInfo) {
    if (block.type == ResetCustomisation) {
        p1Alt2(1)
        return
    }
    val custom = block.type as ModelCustomisation
    p1Alt2(custom.flags(custom.mirror != null))
    custom.models?.let { writeCustomisationList(it, { p1Alt2(it) }, { p2Alt1(it) }) }
    custom.recolours?.forEach { p2Alt3(it) }
    custom.retextures?.forEach { p2Alt2(it) }
    custom.mirror?.let { p1Alt2(it.toInt()) }
}

private fun JagByteBuf.writeHeadCustomisation(block: HeadCustomisationExtendedInfo) {
    if (block.type == ResetCustomisation) {
        p1Alt1(1)
        return
    }
    val custom = block.type as ModelCustomisation
    p1Alt1(custom.flags(custom.mirror != null))
    custom.models?.let { writeCustomisationList(it, { p1Alt2(it) }, { p2Alt1(it) }) }
    custom.recolours?.forEach { p2(it) }
    custom.retextures?.forEach { p2(it) }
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
