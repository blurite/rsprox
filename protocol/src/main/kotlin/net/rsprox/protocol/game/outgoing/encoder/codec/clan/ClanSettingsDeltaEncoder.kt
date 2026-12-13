package net.rsprox.protocol.game.outgoing.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsDelta
import net.rsprox.protocol.toInt

@Consistent
public class ClanSettingsDeltaEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ClanSettingsDelta> {
    override fun encode(
        buffer: JagByteBuf,
        message: ClanSettingsDelta,
    ) {
        buffer.p1(message.clanType)
        buffer.p8(message.owner)
        buffer.p4(message.updateNum)
        for (update in message.updates) {
            when (update) {
                is ClanSettingsDelta.ClanSettingsDeltaAddMemberUpdate -> {
                    buffer.p1(1)
                    buffer.writeClanSettingsName(update.hash, update.name)
                }
                is ClanSettingsDelta.ClanSettingsDeltaSetMemberRankUpdate -> {
                    buffer.p1(2)
                    buffer.p2(update.index)
                    buffer.p1(update.rank)
                }
                is ClanSettingsDelta.ClanSettingsDeltaAddBannedUpdate -> {
                    buffer.p1(3)
                    buffer.writeClanSettingsName(update.hash, update.name)
                }
                is ClanSettingsDelta.ClanSettingsDeltaBaseSettingsUpdate -> {
                    buffer.p1(4)
                    buffer.p1(update.allowUnaffined.toInt())
                    buffer.p1(update.talkRank)
                    buffer.p1(update.kickRank)
                    buffer.p1(update.lootshareRank)
                    buffer.p1(update.coinshareRank)
                }
                is ClanSettingsDelta.ClanSettingsDeltaDeleteMemberUpdate -> {
                    buffer.p1(5)
                    buffer.p2(update.index)
                }
                is ClanSettingsDelta.ClanSettingsDeltaDeleteBannedUpdate -> {
                    buffer.p1(6)
                    buffer.p2(update.index)
                }
                is ClanSettingsDelta.ClanSettingsDeltaSetMemberExtraInfoUpdate -> {
                    buffer.p1(7)
                    buffer.p2(update.index)
                    buffer.p4(update.value)
                    buffer.p1(update.startBit)
                    buffer.p1(update.endBit)
                }
                is ClanSettingsDelta.ClanSettingsDeltaSetIntSettingUpdate -> {
                    buffer.p1(8)
                    buffer.p4(update.setting)
                    buffer.p4(update.value)
                }
                is ClanSettingsDelta.ClanSettingsDeltaSetLongSettingUpdate -> {
                    buffer.p1(9)
                    buffer.p4(update.setting)
                    buffer.p8(update.value)
                }
                is ClanSettingsDelta.ClanSettingsDeltaSetStringSettingUpdate -> {
                    buffer.p1(10)
                    buffer.p4(update.setting)
                    buffer.pjstr(update.value)
                }
                is ClanSettingsDelta.ClanSettingsDeltaSetVarbitSettingUpdate -> {
                    buffer.p1(11)
                    buffer.p4(update.setting)
                    buffer.p4(update.value)
                    buffer.p1(update.startBit)
                    buffer.p1(update.endBit)
                }
                is ClanSettingsDelta.ClanSettingsDeltaSetClanNameUpdate -> {
                    buffer.p1(12)
                    buffer.pjstr(update.clanName)
                    buffer.p4(0)
                }
                is ClanSettingsDelta.ClanSettingsDeltaAddMemberV2Update -> {
                    buffer.p1(13)
                    buffer.writeClanSettingsName(update.hash, update.name)
                    buffer.p2(update.joinRuneDay)
                }
                is ClanSettingsDelta.ClanSettingsDeltaSetMemberMutedUpdate -> {
                    buffer.p1(14)
                    buffer.p2(update.index)
                    buffer.p1(update.muted.toInt())
                }
                is ClanSettingsDelta.ClanSettingsDeltaSetClanOwnerUpdate -> {
                    buffer.p1(15)
                    buffer.p2(update.index)
                }
            }
        }
        buffer.p1(0)
    }
}
