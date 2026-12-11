package net.rsprox.protocol.v242.game.outgoing.encoder.codec.info

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.FaceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.HeadbarExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.HitmarkExtendedInfo

internal fun JagByteBuf.writeEntityMask(
    mask: Int,
    short: Int,
    medium: Int,
    full: Int = 0,
) {
    var flags = mask
    if (mask ushr 8 != 0) flags = flags or short
    if (mask ushr 16 != 0) flags = flags or medium
    if (mask ushr 24 != 0) flags = flags or full
    p1(flags)
    if (flags and short != 0) p1(flags ushr 8)
    if (flags and medium != 0) p1(flags ushr 16)
    if (full != 0 && flags and full != 0) p1(flags ushr 24)
}

internal fun orderedEntityBlocks(
    blocks: List<ExtendedInfo>,
    order: List<Int>,
    flag: (ExtendedInfo) -> Int,
): Map<Int, ExtendedInfo> {
    val byFlag = blocks.associateBy(flag)
    require(byFlag.size == blocks.size && byFlag.keys.all { it in order }) { "Invalid or repeated entity extension" }
    return buildMap {
        for (code in order) {
            byFlag[code]?.let { put(code, it) }
        }
    }
}

internal fun JagByteBuf.writeFace(
    block: FaceExtendedInfo,
    npc: Boolean,
) {
    val kind =
        when (block.faceType) {
            is FaceExtendedInfo.EntityFaceType -> 0
            is FaceExtendedInfo.LocFaceType -> 1
            is FaceExtendedInfo.AngleFaceType -> 2
            FaceExtendedInfo.ResetFaceType -> 3
        }
    val flags = block.walkType.ordinal or (kind shl 3) or (if (block.instant) 0x40 else 0)
    if (npc) p1Alt1(flags) else p1Alt3(flags)
    when (val type = block.faceType) {
        is FaceExtendedInfo.EntityFaceType -> {
            pSmart1or2(type.entityType.ordinal)
            pSmart2or4null(type.index)
            pSmart1or2(type.fallbackAngle)
        }
        is FaceExtendedInfo.LocFaceType -> {
            pSmart1or2(type.x)
            pSmart1or2(type.z)
            pSmart1or2(type.sizeX or (type.sizeZ shl 4))
        }
        is FaceExtendedInfo.AngleFaceType -> pSmart1or2(type.angle)
        FaceExtendedInfo.ResetFaceType -> Unit
    }
}

internal fun JagByteBuf.writeHitmarks(
    block: HitmarkExtendedInfo,
    npc: Boolean,
) {
    require(block.hits.size <= 255) { "Too many hitmarks" }
    if (npc) p1Alt3(block.hits.size) else p1(block.hits.size)
    for (hit in block.hits) {
        require(hit.soakType == -1 && hit.soakValue == -1) { "Revision 242 hitmarks have no soak fields" }
        pSmart1or2(hit.type)
        pSmart1or2(hit.value)
        pSmart1or2(hit.delay)
        pSmart1or2(hit.limit)
    }
}

internal fun JagByteBuf.writeHeadbars(
    block: HeadbarExtendedInfo,
    npc: Boolean,
) {
    require(block.headbars.size <= 255) { "Too many headbars" }
    if (npc) p1(block.headbars.size) else p1Alt2(block.headbars.size)
    for (bar in block.headbars) {
        pSmart1or2(bar.type)
        if (bar.endTime == -1) {
            pSmart1or2(0x7FFF)
            continue
        }
        pSmart1or2(bar.endTime)
        pSmart1or2(bar.startTime)
        if (npc) p1Alt1(bar.startFill) else p1Alt3(bar.startFill)
        if (bar.endTime > 0) {
            if (npc) p1Alt3(bar.endFill) else p1Alt2(bar.endFill)
        } else {
            require(bar.endFill == bar.startFill) { "An immediate headbar update has one fill value" }
        }
    }
}

internal fun validateEntityExtensions(
    indices: List<Int>,
    extensions: Map<Int, List<ExtendedInfo>>,
) {
    val indexed = indices.toSet()
    require(indexed.size == indices.size) { "An entity cannot have multiple extension blocks in one tick" }
    require(extensions.all { (index, blocks) -> blocks.isEmpty() || index in indexed }) {
        "Entity extensions require a corresponding movement command"
    }
}

internal fun JagByteBuf.writeEntityString(value: String) {
    require('\u0000' !in value) { "Entity text cannot contain a string terminator" }
    pjstr(value)
}
