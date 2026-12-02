package net.rsprox.proxy.connection

import io.netty.channel.Channel
import net.rsprot.crypto.xtea.XteaKey
import net.rsprox.proxy.binary.BinaryBlob
import kotlin.time.TimeMark

public class ProxyConnection(
    public val clientChannel: Channel,
    public val serverChannel: Channel,
    public val blob: BinaryBlob,
    internal val sessionKey: XteaKey,
) {
    internal var disconnectedAt: TimeMark? = null
}
