package net.rsprox.observer.macos

import org.newsclub.net.unix.AFUNIXSocket
import org.newsclub.net.unix.AFUNIXSocketAddress
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress

/** The SA JVM stays unprivileged; only the installed broker owns Mach/BPF access. */
public object MacBroker {
    private class Connection(
        val socket: AFUNIXSocket,
        val input: DataInputStream,
        val output: DataOutputStream,
    ) : AutoCloseable {
        override fun close(): Unit = socket.close()
    }

    private fun connect(
        role: Int,
        pid: Int,
        identity: Long,
    ): Connection {
        val socket = AFUNIXSocket.newInstance()
        try {
            try {
                socket.connect(AFUNIXSocketAddress.of(MacProtocol.socket), 2000)
            } catch (error: IOException) {
                throw MacPermissionException(true, "Enable the macOS capture service to observe this client.")
            }
            require(socket.peerCredentials.uid == 0L) { "The macOS capture service is not running as administrator." }
            socket.soTimeout = 15_000
            val input = DataInputStream(BufferedInputStream(socket.inputStream))
            val output = DataOutputStream(BufferedOutputStream(socket.outputStream))
            output.writeInt(MacProtocol.MAGIC)
            output.writeInt(MacProtocol.VERSION)
            output.writeByte(role)
            output.writeInt(pid)
            output.writeLong(identity)
            output.flush()
            when (input.readUnsignedByte()) {
                MacProtocol.OK -> Unit
                MacProtocol.PERMISSION -> throw MacPermissionException(false, input.readUTF())
                else -> {
                    val message = input.readUTF()
                    val oldService =
                        when (message) {
                            "This capture service supports RuneLite and HDOS only.",
                            "This capture service supports RuneLite only.",
                            "This process is not a supported macOS client.",
                            "Executable memory requires a native OSRS client.",
                            -> true
                            else -> false
                        }
                    if (role == MacProtocol.EXECUTABLE_MEMORY && oldService) {
                        throw MacPermissionException(
                            false,
                            "Reinstall the macOS capture component to add native client support.",
                        )
                    }
                    if (message == "This capture service supports RuneLite only.") {
                        throw MacPermissionException(
                            false,
                            "Reinstall the macOS capture component to add HDOS support.",
                        )
                    }
                    throw IOException(message)
                }
            }
            return Connection(socket, input, output)
        } catch (error: Exception) {
            socket.close()
            throw error
        }
    }

    public class Memory internal constructor(
        pid: Int,
        identity: Long,
        role: Int,
    ) : AutoCloseable {
        private val connection = connect(role, pid, identity)
        private val input = connection.input
        private val output = connection.output
        public val imageBase: Long
        public val imagePath: String

        init {
            try {
                imageBase = input.readLong()
                imagePath = input.readUTF()
            } catch (error: Exception) {
                connection.close()
                throw error
            }
        }

        @Synchronized
        public fun read(
            address: Long,
            count: Int,
        ): ByteArray {
            require(address > 0 && count in 1..MacProtocol.MAX_READ)
            output.writeByte(MacProtocol.READ)
            output.writeLong(address)
            output.writeInt(count)
            output.flush()
            if (input.readUnsignedByte() != MacProtocol.OK) throw IOException(input.readUTF())
            return ByteArray(count).also(input::readFully)
        }

        override fun close(): Unit = connection.close()
    }

    public fun memory(
        pid: Int,
        identity: Long,
    ): Memory = Memory(pid, identity, MacProtocol.MEMORY)

    public fun executableMemory(
        pid: Int,
        identity: Long,
    ): Memory = Memory(pid, identity, MacProtocol.EXECUTABLE_MEMORY)

    public data class Packet(
        public val source: InetSocketAddress,
        public val destination: InetSocketAddress,
        public val sequence: Long,
        public val flags: Int,
        public val payload: ByteArray,
    )

    public class Capture internal constructor(
        pid: Int,
        identity: Long,
        maximumBytes: Int,
    ) : AutoCloseable {
        private val connection = connect(MacProtocol.CAPTURE, pid, identity)
        private val input = connection.input

        init {
            try {
                require(maximumBytes in 1024 * 1024..MacProtocol.MAX_BUFFER)
                connection.output.writeInt(maximumBytes)
                connection.output.flush()
                when (input.readUnsignedByte()) {
                    MacProtocol.READY -> Unit
                    MacProtocol.CAPTURE_LOSS -> throw MacCaptureLossException(input.readUTF())
                    else -> throw IOException(input.readUTF())
                }
            } catch (error: Exception) {
                connection.close()
                throw error
            }
        }

        public fun next(): Packet? {
            when (input.readUnsignedByte()) {
                MacProtocol.HEARTBEAT -> return null
                MacProtocol.STOPPED -> throw java.io.EOFException("The client has closed.")
                MacProtocol.FAILED -> throw IOException(input.readUTF())
                MacProtocol.CAPTURE_LOSS -> throw MacCaptureLossException(input.readUTF())
                MacProtocol.PACKET -> Unit
                else -> throw IOException("Invalid macOS capture event.")
            }

            fun endpoint(): InetSocketAddress {
                val size = input.readUnsignedByte()
                require(size == 4 || size == 16)
                val address = InetAddress.getByAddress(ByteArray(size).also(input::readFully))
                val port = input.readUnsignedShort()
                require(port != 0)
                return InetSocketAddress(address, port)
            }
            val source = endpoint()
            val destination = endpoint()
            val sequence = Integer.toUnsignedLong(input.readInt())
            val flags = input.readUnsignedByte()
            val size = input.readInt()
            require(size in 0..MacProtocol.MAX_PACKET)
            return Packet(source, destination, sequence, flags, ByteArray(size).also(input::readFully))
        }

        override fun close(): Unit = connection.close()
    }

    public fun capture(
        pid: Int,
        identity: Long,
        maximumBytes: Int,
    ): Capture = Capture(pid, identity, maximumBytes)
}
