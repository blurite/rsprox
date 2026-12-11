package net.rsprox.protocol.v242.game.outgoing.encoder.codec.info

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.BodyCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.HeadCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.customisation.ModelCustomisation
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.customisation.ResetCustomisation
import net.rsprox.protocol.toInt

internal fun JagByteBuf.writeHeadCustomisation(block: HeadCustomisationExtendedInfo) {
    val custom = block.type
    if (custom == ResetCustomisation) {
        p1Alt2(1)
        return
    }
    custom as ModelCustomisation
    p1Alt2(custom.flags(custom.mirror != null))
    custom.models?.let { writeCustomisationList(it, { p1Alt2(it) }, { p4Alt1(it) }) }
    custom.recolours?.forEach { p2Alt2(it) }
    custom.retextures?.forEach { p2Alt3(it) }
    custom.mirror?.let { p1Alt3(it.toInt()) }
}

internal fun JagByteBuf.writeBodyCustomisation(block: BodyCustomisationExtendedInfo) {
    val custom = block.type
    if (custom == ResetCustomisation) {
        when (block.format) {
            BodyCustomisationExtendedInfo.Format.V1 -> error("NPC body customisation V1 is unavailable in OSRS 242")
            BodyCustomisationExtendedInfo.Format.V2 -> p1Alt2(1)
            BodyCustomisationExtendedInfo.Format.V3 -> p1(1)
            BodyCustomisationExtendedInfo.Format.V4, null -> p1Alt1(1)
        }
        return
    }
    custom as ModelCustomisation
    when (block.format) {
        BodyCustomisationExtendedInfo.Format.V1 -> error("NPC body customisation V1 is unavailable in OSRS 242")
        BodyCustomisationExtendedInfo.Format.V2 -> {
            p1Alt2(custom.flags(custom.mirror != null))
            custom.models?.let { writeCustomisationList(it, { p1Alt1(it) }, { p4Alt1(it) }) }
            custom.recolours?.forEach { p2(it) }
            custom.retextures?.forEach { p2(it) }
            custom.mirror?.let { p1Alt2(it.toInt()) }
        }
        BodyCustomisationExtendedInfo.Format.V3 -> {
            val composition = block.playerComposition
            p1(custom.flags(custom.mirror == true) or if (composition != null) 32 else 0)
            custom.models?.let { writeCustomisationList(it, { p1(it) }, { p4Alt2(it) }) }
            custom.recolours?.let { writeCustomisationList(it, { p1Alt1(it) }, { p2Alt3(it) }) }
            custom.retextures?.let { writeCustomisationList(it, { p1Alt1(it) }, { p2(it) }) }
            if (composition != null) {
                p1Alt3(composition.bodyType)
                writeCustomisationList(composition.identKit, { p1Alt3(it) }, { p2Alt1(it) })
            }
        }
        BodyCustomisationExtendedInfo.Format.V4, null -> {
            val composition = block.playerComposition
            p1Alt1(custom.flags(custom.mirror == true) or if (composition != null) 32 else 0)
            custom.models?.let { writeCustomisationList(it, { p1(it) }, { p4Alt3(it) }) }
            val colour = custom.recolAll
            if (colour != null || custom.recolours != null) {
                p1Alt1((colour != null).toInt())
                if (colour != null) p2Alt2(colour)
                if (colour == null || colour == 65535) {
                    writeCustomisationList(requireNotNull(custom.recolours), { p1Alt1(it) }, { p2Alt1(it) })
                }
            }
            custom.retextures?.let { writeCustomisationList(it, { p1Alt1(it) }, { p2Alt3(it) }) }
            if (composition != null) {
                p1Alt3(composition.bodyType)
                writeCustomisationList(composition.identKit, { p1Alt3(it) }, { p2Alt1(it) })
            }
        }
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
