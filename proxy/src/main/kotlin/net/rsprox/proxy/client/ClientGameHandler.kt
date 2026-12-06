package net.rsprox.proxy.client

import io.netty.channel.Channel
import io.netty.channel.ChannelHandlerContext
import io.netty.channel.SimpleChannelInboundHandler
import net.rsprox.proxy.channel.getBinaryBlob
import net.rsprox.proxy.recording.PacketSanitizer
import net.rsprox.shared.StreamDirection

public class ClientGameHandler(
    private val serverChannel: Channel,
) : SimpleChannelInboundHandler<ClientPacket<*>>() {
    private val sanitizer = PacketSanitizer()

    override fun channelRead0(
        ctx: ChannelHandlerContext,
        msg: ClientPacket<*>,
    ) {
        try {
            serverChannel.writeAndFlush(msg.encode(ctx.alloc()))
            val blob = ctx.channel().getBinaryBlob()
            sanitizer.sanitizeClient(ctx.channel(), msg, blob.header.revision)
            blob.append(
                StreamDirection.CLIENT_TO_SERVER,
                msg.encode(ctx.alloc(), mod = false),
                serverChannel,
            )
        } finally {
            msg.payload.release()
        }
    }
}
