@file:Suppress("JAVA_MODULE_DOES_NOT_EXPORT_PACKAGE")

package net.rsprox.observer.reader

import net.rsprox.observer.macos.MacBroker
import net.rsprox.observer.macos.MachImage
import sun.jvm.hotspot.debugger.Address
import sun.jvm.hotspot.debugger.ReadResult
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest

internal class MacProcessMemory(
    pid: Int,
    identity: Long,
) : ProcessMemory() {
    private val memory = MacBroker.memory(pid, identity)
    private val image: MachImage

    init {
        try {
            val target = Path.of(memory.imagePath)
            val local = Path.of(System.getProperty("java.home"), "lib/server/libjvm.dylib")

            fun digest(path: Path): ByteArray {
                val hash = MessageDigest.getInstance("SHA-256")
                Files.newInputStream(path).use { input ->
                    val buffer = ByteArray(65536)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        hash.update(buffer, 0, count)
                    }
                }
                return hash.digest()
            }
            require(Files.isSameFile(target, local) || digest(target).contentEquals(digest(local))) {
                "Reader and client JVM binaries do not match."
            }
            image = MachImage(local)
        } catch (error: Exception) {
            memory.close()
            throw error
        }
    }

    override fun getOS(): String = "darwin"

    override fun lookup(
        objectName: String?,
        symbol: String,
    ): Address? =
        image.offset(symbol)?.let {
            newAddress(
                memory.imageBase + it + if (symbol.startsWith("_ZTV")) VTABLE_ADDRESS_POINT else 0,
            )
        }

    override fun readBytesFromProcess(
        address: Long,
        count: Long,
    ): ReadResult =
        try {
            ReadResult(memory.read(address, Math.toIntExact(count)))
        } catch (_: Exception) {
            ReadResult(address)
        }

    override fun writeBytesToProcess(
        address: Long,
        count: Long,
        bytes: ByteArray,
    ): Nothing = throw UnsupportedOperationException("The observer memory backend is read-only.")

    override fun detach(): Boolean {
        memory.close()
        clearCache()
        return true
    }

    private companion object {
        const val VTABLE_ADDRESS_POINT = 16L
    }
}
