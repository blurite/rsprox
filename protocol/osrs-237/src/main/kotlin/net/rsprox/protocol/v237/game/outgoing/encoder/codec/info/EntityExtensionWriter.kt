package net.rsprox.protocol.v237.game.outgoing.encoder.codec.info

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.Headbar
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.HitExtendedInfo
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

internal fun JagByteBuf.writeHitmarks(
    block: HitmarkExtendedInfo,
    writeCount: (Int) -> Unit,
) {
    require(block.hits.size <= 255) { "Too many hitmarks" }
    writeCount(block.hits.size)
    for (hit in block.hits) {
        require(hit.soakType == -1 && hit.soakValue == -1) { "Revision 237 hitmarks have no soak fields" }
        pSmart1or2(hit.type)
        pSmart1or2(hit.value)
        pSmart1or2(hit.delay)
        pSmart1or2(hit.limit)
    }
}

internal fun JagByteBuf.writeHeadbars(
    headbars: List<Headbar>,
    writeCount: (Int) -> Unit,
    writeStart: (Int) -> Unit,
    writeEnd: (Int) -> Unit,
) {
    require(headbars.size <= 255) { "Too many headbars" }
    writeCount(headbars.size)
    for (bar in headbars) {
        pSmart1or2(bar.type)
        if (bar.endTime == -1) {
            pSmart1or2(0x7FFF)
            continue
        }
        pSmart1or2(bar.endTime)
        pSmart1or2(bar.startTime)
        writeStart(bar.startFill)
        if (bar.endTime > 0) {
            writeEnd(bar.endFill)
        } else {
            require(bar.endFill == bar.startFill) { "An immediate headbar update has one fill value" }
        }
    }
}

internal fun JagByteBuf.writeLegacyHits(
    block: HitExtendedInfo,
    writeCount: (Int) -> Unit,
) {
    require(block.hits.size <= 255) { "Too many legacy hits" }
    writeCount(block.hits.size)
    for (hit in block.hits) {
        require(hit.limit == -1) { "Legacy hits have no limit field" }
        when {
            hit.type == 0x7FFE -> pSmart1or2(0x7FFE)
            hit.soakType != -1 || hit.soakValue != -1 -> {
                pSmart1or2(0x7FFF)
                pSmart1or2(hit.type)
                pSmart1or2(hit.value)
                pSmart1or2(hit.soakType)
                pSmart1or2(hit.soakValue)
            }
            else -> {
                pSmart1or2(hit.type)
                pSmart1or2(hit.value)
            }
        }
        pSmart1or2(hit.delay)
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
