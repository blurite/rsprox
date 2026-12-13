package net.rsprox.protocol.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.client.HiscoreReply

@Consistent
public class HiscoreReplyEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, HiscoreReply> {
    override fun encode(
        buffer: JagByteBuf,
        message: HiscoreReply,
    ) {
        buffer.p1(message.requestId)
        when (val response = message.response) {
            is HiscoreReply.FailedHiscoreReply -> {
                buffer.p1(1)
                buffer.pjstr(response.reason)
            }
            is HiscoreReply.SuccessfulHiscoreReply -> {
                buffer.p1(0)
                buffer.p1(response.version)
                require(response.statResults.size <= UByte.MAX_VALUE.toInt()) { "Too many hiscore stats" }
                buffer.p1(response.statResults.size)
                response.statResults.forEach { buffer.writeHiscoreResult(it) }
                buffer.p4(response.overallRank)
                buffer.p8(response.overallExperience)
                require(response.activityResults.size <= UShort.MAX_VALUE.toInt()) { "Too many hiscore activities" }
                buffer.p2(response.activityResults.size)
                response.activityResults.forEach { buffer.writeHiscoreResult(it) }
            }
        }
    }
}

private fun JagByteBuf.writeHiscoreResult(result: HiscoreReply.HiscoreResult) {
    p2(result.id)
    p4(result.rank)
    p4(result.result)
}
