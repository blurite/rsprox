package net.rsprox.proxy.server

import io.netty.channel.Channel
import io.netty.channel.ChannelHandlerContext
import io.netty.channel.SimpleChannelInboundHandler
import net.rsprot.buffer.extensions.g2
import net.rsprot.buffer.extensions.gjstr
import net.rsprot.buffer.extensions.p2
import net.rsprot.buffer.extensions.p4
import net.rsprot.buffer.extensions.pjstr
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprox.proxy.channel.getBinaryBlob
import net.rsprox.proxy.recording.PacketSanitizer
import net.rsprox.proxy.worlds.WorldListProvider
import net.rsprox.shared.StreamDirection

public class ServerGameHandler(
    private val clientChannel: Channel,
    private val worldListProvider: WorldListProvider,
) : SimpleChannelInboundHandler<ServerPacket<*>>() {
    private val sanitizer = PacketSanitizer()

    override fun channelRead0(
        ctx: ChannelHandlerContext,
        msg: ServerPacket<*>,
    ) {
        try {
            val new = redirectTraffic(ctx, msg)
            try {
                clientChannel.writeAndFlush(new.encode(ctx.alloc()))
            } finally {
                if (new != msg) {
                    new.payload.release()
                }
            }
            val blob = ctx.channel().getBinaryBlob()
            sanitizer.sanitizeServer(ctx.channel(), clientChannel, msg, blob.header.revision)
            blob.append(
                StreamDirection.SERVER_TO_CLIENT,
                msg.encode(ctx.alloc(), mod = false),
                ctx.channel(),
            )
        } finally {
            msg.payload.release()
        }
    }

    private fun redirectTraffic(
        ctx: ChannelHandlerContext,
        msg: ServerPacket<*>,
    ): ServerPacket<*> {
        if (msg.prot.toString() != "LOGOUT_TRANSFER") {
            return msg
        }
        val buf = msg.payload.toJagByteBuf()
        val host = buf.gjstr()
        val id = buf.g2()
        val properties = buf.g4()
        val world =
            checkNotNull(worldListProvider.get().getTargetWorld(host)) {
                "Unable to find world at host address $host, id $id, properties $properties"
            }
        val encoded = ctx.alloc().buffer()
        // Redirect the world to one of our local hosts
        encoded.pjstr(world.localHostAddress.toString())
        encoded.p2(id)
        encoded.p4(properties)
        // Make a clean copy here as we don't want to modify the logged host
        return msg.copy(encoded)
    }
}
