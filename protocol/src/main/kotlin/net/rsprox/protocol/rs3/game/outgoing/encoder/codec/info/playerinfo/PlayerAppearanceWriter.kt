package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.info.playerinfo

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprox.cache.api.rs3.Rs3AppearanceDefinitions
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.appearance.writeAppearanceBody
import net.rsprox.protocol.rs3.game.outgoing.model.appearance.AppearanceBody
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo

public fun encodePlayerAppearance(
    appearance: PlayerExtendedInfo,
    definitions: Rs3AppearanceDefinitions?,
): ByteArray {
    return when (appearance) {
        is PlayerExtendedInfo.Appearance ->
            encodePlayerEnvelope {
                writeAppearance(appearance, requireNotNull(definitions))
            }
        is PlayerExtendedInfo.UndecodedAppearance -> appearance.payload
        else -> error("Expected a player appearance")
    }
}

public fun encodePlayerHeadIcons(icons: PlayerExtendedInfo.HeadIcons): ByteArray {
    if (!icons.update) {
        require(icons.slots.isEmpty() && icons.trailingBytes.isEmpty())
        return ByteArray(0)
    }
    val slots = icons.slots.sortedBy(PlayerExtendedInfo.HeadIcon::slot)
    var presence = 0
    for (icon in slots) {
        require(icon.slot in 0..<Byte.SIZE_BITS && presence and (1 shl icon.slot) == 0)
        presence = presence or (1 shl icon.slot)
    }
    return encodePlayerEnvelope {
        p1(presence)
        for (icon in slots) {
            p1(icon.spriteIndex)
            p2(icon.id)
            pSmart2or4(icon.flags)
            pSmart2or4(icon.fadeInDuration)
            pSmart2or4(icon.fadeOutDuration)
            pSmart2or4(icon.restartKey)
        }
        for (byte in icons.trailingBytes) {
            p1(byte)
        }
    }
}

private fun JagByteBuf.writeAppearance(
    appearance: PlayerExtendedInfo.Appearance,
    definitions: Rs3AppearanceDefinitions,
) {
    p1(appearance.flags)
    if (appearance.flags and TITLE_FLAG != 0) {
        pSmart1or2(requireNotNull(appearance.title))
    }
    if (appearance.flags and NAME_ICONS_FLAG != 0) {
        require(appearance.icons.size <= UByte.MAX_VALUE.toInt())
        p1(appearance.icons.size)
        for (icon in appearance.icons) {
            p2(icon.sprite)
            p1(icon.flags)
        }
    }
    p1(appearance.visibility)
    writeAppearanceBody(
        AppearanceBody(
            appearance.npc,
            appearance.npcTeam,
            appearance.equipment,
            appearance.customisations,
            appearance.primaryColours,
            appearance.secondaryColours,
            appearance.renderAnimationSet,
        ),
        definitions,
    )
    pStringCp1252(appearance.name)
    p1(appearance.combatLevel)
    if (appearance.flags and SKILL_LEVEL_FLAG != 0) {
        p2(requireNotNull(appearance.skillLevel))
    } else {
        p1(requireNotNull(appearance.effectiveCombatLevel))
        p1(requireNotNull(appearance.combatColourParameter))
    }
    val backgroundSound = appearance.backgroundSound
    p1(backgroundSound?.range ?: 0)
    if (backgroundSound != null) {
        p2(backgroundSound.stationary)
        p2(backgroundSound.crawl)
        p2(backgroundSound.walk)
        p2(backgroundSound.run)
        p1(backgroundSound.volume)
    }
}

private inline fun encodePlayerEnvelope(write: JagByteBuf.() -> Unit): ByteArray {
    val buffer = Unpooled.buffer()
    try {
        JagByteBuf(buffer).write()
        val length = buffer.readableBytes()
        require(length <= UByte.MAX_VALUE.toInt()) { "Player extension envelope has $length bytes" }
        return ByteArray(length).also(buffer::readBytes)
    } finally {
        buffer.release()
    }
}

private const val TITLE_FLAG = 0x40
private const val NAME_ICONS_FLAG = 0x2
private const val SKILL_LEVEL_FLAG = 0x4
