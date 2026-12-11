package net.rsprox.protocol.game.outgoing.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsFull
import net.rsprox.protocol.toInt

@Consistent
public class ClanSettingsFullEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ClanSettingsFull> {
    override fun encode(
        buffer: JagByteBuf,
        message: ClanSettingsFull,
    ) {
        buffer.p1(message.clanType)
        val update = message.update as? ClanSettingsFull.ClanSettingsFullJoinUpdate ?: return
        // The decoded model omits the original version. Version six represents every retained field.
        buffer.p1(CLAN_SETTINGS_VERSION)
        buffer.p1(update.flags)
        buffer.p4(update.updateNum)
        buffer.p4(update.creationTime)
        require(
            update.affinedMembers.size <= UShort.MAX_VALUE.toInt() &&
                update.bannedMembers.size <= UByte.MAX_VALUE.toInt(),
        ) {
            "Too many clan members or bans"
        }
        buffer.p2(update.affinedMembers.size)
        buffer.p1(update.bannedMembers.size)
        buffer.pjstr(update.clanName)
        buffer.p4(0)
        buffer.p1(update.allowUnaffined.toInt())
        buffer.p1(update.talkRank)
        buffer.p1(update.kickRank)
        buffer.p1(update.lootshareRank)
        buffer.p1(update.coinshareRank)
        val hashes = update.flags and ClanSettingsFull.FLAG_HAS_AFFINED_HASHES != 0
        for (member in update.affinedMembers) {
            if (hashes) buffer.p8(member.hash) else buffer.pjstrnull(member.name)
            buffer.p1(member.rank)
            buffer.p4(member.extraInfo)
            buffer.p2(member.joinRuneDay)
            buffer.p1(member.muted.toInt())
        }
        for (member in update.bannedMembers) {
            if (hashes) buffer.p8(member.hash) else buffer.pjstrnull(member.name)
        }
        require(update.settings.size <= UShort.MAX_VALUE.toInt()) { "Too many clan settings" }
        buffer.p2(update.settings.size)
        for (setting in update.settings) {
            when (setting) {
                is ClanSettingsFull.IntClanSetting -> {
                    buffer.p4(setting.id)
                    buffer.p4(setting.value)
                }
                is ClanSettingsFull.LongClanSetting -> {
                    buffer.p4(setting.id or (1 shl 30))
                    buffer.p8(setting.value)
                }
                is ClanSettingsFull.StringClanSetting -> {
                    buffer.p4(setting.id or (2 shl 30))
                    buffer.pjstr(setting.value)
                }
            }
        }
    }
}
