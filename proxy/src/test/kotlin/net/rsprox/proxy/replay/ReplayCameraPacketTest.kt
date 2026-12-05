package net.rsprox.proxy.replay

import io.netty.buffer.Unpooled
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprox.protocol.game.outgoing.model.camera.CamTargetV3
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v239.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.proxy.huffman.HuffmanProvider
import net.rsprox.proxy.plugin.DecoderLoader
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ReplayCameraPacketTest {
    @Test
    fun `r239 camera can target ships in the upper half of the world entity range`() {
        HuffmanProvider.load()
        val loader = DecoderLoader()
        loader.load(ReplayCacheProvider, 239)
        val decoder = loader.getDecoder(239, ReplayCacheProvider)
        val session = Session(939, AttributeMap())
        val targets = mapOf(3794 to byteArrayOf(0, 0, 14, -46, -2), 4045 to byteArrayOf(0, 0, 15, -51, -2))

        for ((expected, bytes) in targets) {
            val payload = Unpooled.wrappedBuffer(bytes)
            try {
                val message =
                    decoder.decodeServerPacket(
                        GameServerProt.CAM_TARGET_V3.opcode,
                        payload.toJagByteBuf(),
                        session,
                    )
                val target = assertIs<CamTargetV3.WorldEntityTarget>(assertIs<CamTargetV3>(message).type)
                assertEquals(expected, target.index)
                assertEquals(0, payload.readableBytes())
            } finally {
                payload.release()
            }
        }
    }
}
