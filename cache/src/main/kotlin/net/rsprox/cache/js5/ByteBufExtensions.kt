package net.rsprox.cache.js5

import io.netty.buffer.ByteBuf

internal inline fun <T> ByteBuf.use(block: (ByteBuf) -> T): T {
    try {
        return block(this)
    } finally {
        release()
    }
}
