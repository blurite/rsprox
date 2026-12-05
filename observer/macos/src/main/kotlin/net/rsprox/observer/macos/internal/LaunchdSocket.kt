package net.rsprox.observer.macos.internal

import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.ptr.LongByReference
import com.sun.jna.ptr.PointerByReference
import net.rsprox.observer.macos.MacProtocol
import org.newsclub.net.unix.AFUNIXServerSocket
import org.newsclub.net.unix.FileDescriptorCast
import java.io.IOException

/** launchd owns the listening socket between requests, without keeping a JVM running. */
internal object LaunchdSocket {
    @Suppress("ktlint:standard:function-naming")
    private interface Api : Library {
        fun launch_activate_socket(
            name: String,
            descriptors: PointerByReference,
            count: LongByReference,
        ): Int

        fun close(descriptor: Int): Int

        fun free(pointer: Pointer)
    }

    fun open(): AFUNIXServerSocket {
        val api = Native.load("System", Api::class.java)
        val descriptors = PointerByReference()
        val count = LongByReference()
        val result = api.launch_activate_socket(MacProtocol.ACTIVATION_SOCKET, descriptors, count)
        if (result != 0) throw IOException("launchd could not activate macOS capture (error $result).")
        val array = descriptors.value ?: throw IOException("launchd returned no capture socket.")
        try {
            if (count.value != 1L) {
                repeat(Math.toIntExact(count.value)) { api.close(array.getInt(it * Int.SIZE_BYTES.toLong())) }
                throw IOException("launchd returned an unexpected number of capture sockets.")
            }
            val descriptor = array.getInt(0)
            try {
                return FileDescriptorCast.unsafeUsing(descriptor).`as`(AFUNIXServerSocket::class.java).apply {
                    // Closing our descriptor must leave launchd's listener available for the next launch.
                    isDeleteOnClose = false
                }
            } catch (error: Exception) {
                api.close(descriptor)
                throw error
            }
        } finally {
            api.free(array)
        }
    }
}
