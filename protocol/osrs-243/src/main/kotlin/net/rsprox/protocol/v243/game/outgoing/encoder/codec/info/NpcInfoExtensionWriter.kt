package net.rsprox.protocol.v243.game.outgoing.encoder.codec.info

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.BaseAnimationSetExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.BodyCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.CombatLevelChangeExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.HeadCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.HeadIconCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.NameChangeExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.TransformationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.EnabledOpsExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExactMoveExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.FaceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.FreezeExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.HeadbarExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.HitmarkExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.OpaqueEntityInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SayExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SequenceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SpotanimExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.TintingExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.TransparencyExtendedInfo
import net.rsprox.protocol.toInt

private val npcExtensionOrder =
    listOf(
        0x80000,
        0x800,
        0x20,
        0x80,
        0x40,
        0x800000,
        0x2000000,
        0x10,
        0x1,
        0x400,
        0x100000,
        0x8,
        0x2,
        0x4000,
        0x40000,
        0x100,
        0x10000,
        0x20000,
        0x1000000,
        0x200,
        0x8000,
        0x400000,
        0x1000,
    )

internal fun JagByteBuf.writeNpcExtensions(blocks: List<ExtendedInfo>) {
    val ordered = orderedEntityBlocks(blocks, npcExtensionOrder, ::npcExtensionFlag)
    writeEntityMask(ordered.keys.fold(0, Int::or), 0x4, 0x2000, 0x200000)
    for (block in ordered.values) {
        when (block) {
            is HeadCustomisationExtendedInfo -> writeHeadCustomisation(block)
            is EnabledOpsExtendedInfo -> p1Alt1(block.value)
            is FreezeExtendedInfo -> {
                p2Alt1(block.delay)
                p2Alt2(block.duration)
                p1(block.cancelSequence.toInt())
            }
            is SayExtendedInfo -> writeEntityString(block.text)
            is OpaqueEntityInfo -> {
                if (block.flag == 0x40000) p1(block.value) else p3(block.value)
            }
            is BodyCustomisationExtendedInfo -> writeBodyCustomisation(block)
            is SpotanimExtendedInfo -> {
                require(block.spotanims.size <= 255) { "Too many NPC spot animations" }
                p1Alt2(block.spotanims.size)
                for ((slot, anim) in block.spotanims) {
                    p1Alt2(slot)
                    p2Alt2(anim.id)
                    p4Alt1((anim.height shl 16) or anim.delay)
                    p1Alt3((anim.loop == true).toInt())
                }
            }
            is TransformationExtendedInfo -> p2Alt1(block.id)
            is ExactMoveExtendedInfo -> {
                p1(block.deltaX1)
                p1Alt1(block.deltaZ1)
                p1Alt2(block.deltaX2)
                p1Alt1(block.deltaZ2)
                p2Alt3(block.delay1)
                p2(block.delay2)
                p2Alt3(block.direction)
            }
            is BaseAnimationSetExtendedInfo -> writeBaseAnimations(block)
            is FaceExtendedInfo -> writeFace(block, npc = true)
            is SequenceExtendedInfo -> {
                p2Alt3(block.id)
                p1(block.delay)
            }
            is TransparencyExtendedInfo -> {
                p2Alt2(block.start)
                p2Alt2(block.end)
                p1Alt3(block.startTransparency)
                p1(block.endTransparency)
                p1(block.useStartTransparency.toInt())
            }
            is HitmarkExtendedInfo -> writeHitmarks(block, npc = true)
            is HeadIconCustomisationExtendedInfo -> writeHeadIcons(block)
            is HeadbarExtendedInfo -> writeHeadbars(block, npc = true)
            is CombatLevelChangeExtendedInfo -> p4(block.level)
            is NameChangeExtendedInfo -> writeEntityString(block.name)
            is TintingExtendedInfo -> {
                p2Alt2(block.start)
                p2(block.end)
                p1Alt3(block.hue)
                p1(block.saturation)
                p1Alt1(block.lightness)
                p1Alt1(block.weight)
            }
        }
    }
}

private fun npcExtensionFlag(block: ExtendedInfo): Int =
    when (block) {
        is HeadCustomisationExtendedInfo -> 0x80000
        is EnabledOpsExtendedInfo -> 0x800
        is FreezeExtendedInfo -> 0x20
        is SayExtendedInfo -> 0x80
        is OpaqueEntityInfo ->
            block.flag.also {
                require(it == 0x40 || it == 0x40000 || it == 0x400000) { "Unknown NPC extension $it" }
            }
        is BodyCustomisationExtendedInfo ->
            when (block.format) {
                BodyCustomisationExtendedInfo.Format.V1 -> error("NPC body customisation V1 is unavailable in OSRS 243")
                BodyCustomisationExtendedInfo.Format.V2 -> 0x800000
                BodyCustomisationExtendedInfo.Format.V3 -> 0x2000000
                BodyCustomisationExtendedInfo.Format.V4, null -> 0x4000
            }
        is SpotanimExtendedInfo -> 0x10
        is TransformationExtendedInfo -> 0x1
        is ExactMoveExtendedInfo -> 0x400
        is BaseAnimationSetExtendedInfo -> 0x100000
        is FaceExtendedInfo -> 0x8
        is SequenceExtendedInfo -> 0x2
        is TransparencyExtendedInfo -> 0x100
        is HitmarkExtendedInfo -> 0x10000
        is HeadIconCustomisationExtendedInfo -> 0x20000
        is HeadbarExtendedInfo -> 0x1000000
        is CombatLevelChangeExtendedInfo -> 0x200
        is NameChangeExtendedInfo -> 0x8000
        is TintingExtendedInfo -> 0x1000
        else -> throw IllegalArgumentException("Unsupported NPC extension ${block::class.simpleName}")
    }

private fun JagByteBuf.writeBaseAnimations(block: BaseAnimationSetExtendedInfo) {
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
            5, 11, 12 -> p2Alt1(id)
            3, 8 -> p2Alt2(id)
            6, 7, 9, 13 -> p2Alt3(id)
            else -> p2(id)
        }
    }
}

private fun JagByteBuf.writeHeadIcons(block: HeadIconCustomisationExtendedInfo) {
    require(block.groups.size == 8 && block.indices.size == 8) { "NPC head icons require eight slots" }
    var flags = 0
    for (slot in 0..<8) {
        if (block.groups[slot] != -1 || block.indices[slot] != -1) flags = flags or (1 shl slot)
    }
    p1Alt1(flags)
    for (slot in 0..<8) {
        if (flags and (1 shl slot) != 0) {
            pSmart2or4null(block.groups[slot])
            pSmart1or2null(block.indices[slot])
        }
    }
}
