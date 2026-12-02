package net.rsprox.proxy.accounts

import com.sun.jna.platform.win32.Crypt32Util
import com.sun.jna.platform.win32.WinCrypt
import net.rsprox.proxy.rsa.Rsa.useAtomicBufferedWriter
import net.rsprox.proxy.util.OperatingSystem
import net.rsprox.proxy.util.getOperatingSystem
import java.io.IOException
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.nio.file.Path
import java.nio.file.StandardOpenOption.SYNC
import java.nio.file.StandardOpenOption.TRUNCATE_EXISTING
import java.nio.file.StandardOpenOption.WRITE
import java.nio.file.attribute.PosixFilePermissions
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

internal class JagexAccountFile(
    private val path: Path,
) {
    private val os = getOperatingSystem()
    private val header = "${HEADER_PREFIX}v1-${os.shortName}:"

    fun read(): Contents? {
        if (Files.notExists(path)) return null
        val text = Files.readString(path)
        if (!text.startsWith(HEADER_PREFIX)) return Contents(text, legacy = true)
        if (!text.startsWith(header)) throw IOException("Unsupported Jagex account file format or platform")
        val payload = Base64.getDecoder().decode(text.substring(header.length).trimEnd())
        val cleartext =
            if (os == OperatingSystem.WINDOWS) {
                Crypt32Util.cryptUnprotectData(payload, WinCrypt.CRYPTPROTECT_UI_FORBIDDEN)
            } else {
                if (payload.size < IV_SIZE + TAG_SIZE_BITS / 8) throw IOException("Incomplete Jagex account file")
                val iv = payload.copyOfRange(0, IV_SIZE)
                cipher(Cipher.DECRYPT_MODE, iv).doFinal(payload, IV_SIZE, payload.size - IV_SIZE)
            }
        return try {
            Contents(cleartext.toString(Charsets.UTF_8), legacy = false)
        } finally {
            cleartext.fill(0)
        }
    }

    fun write(text: String) {
        val cleartext = text.ifEmpty { "\n" }.toByteArray(Charsets.UTF_8)
        val payload =
            try {
                if (os == OperatingSystem.WINDOWS) {
                    Crypt32Util.cryptProtectData(cleartext, WinCrypt.CRYPTPROTECT_UI_FORBIDDEN)
                } else {
                    val iv = ByteArray(IV_SIZE).also(random::nextBytes)
                    iv + cipher(Cipher.ENCRYPT_MODE, iv).doFinal(cleartext)
                }
            } finally {
                cleartext.fill(0)
            }
        path.toAbsolutePath().useAtomicBufferedWriter { writer ->
            writer.write(header)
            writer.write(Base64.getEncoder().encodeToString(payload))
        }
    }

    private fun cipher(
        mode: Int,
        iv: ByteArray,
    ): Cipher {
        val create = mode == Cipher.ENCRYPT_MODE
        val key = if (os == OperatingSystem.MAC) MacJagexAccountKey.read(create) else unixKey(create)
        return try {
            Cipher.getInstance("AES/GCM/NoPadding").apply {
                init(mode, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG_SIZE_BITS, iv))
            }
        } finally {
            key.fill(0)
        }
    }

    internal data class Contents(
        val text: String,
        val legacy: Boolean,
    )

    private companion object {
        const val HEADER_PREFIX = "rsprox-jagex-accounts-"
        const val IV_SIZE = 12
        const val TAG_SIZE_BITS = 128
        const val KEY_SIZE = 32
        val random = SecureRandom()

        fun unixKey(create: Boolean): ByteArray {
            // Store the key separately so copying the RSProx configuration omits it.
            val dataHome =
                System.getenv("XDG_DATA_HOME")?.let(Path::of)?.takeIf(Path::isAbsolute)
                    ?: Path.of(System.getProperty("user.home"), ".local", "share")
            val keyPath = dataHome.resolve("rsprox/jagex-accounts.key")
            val permissions = PosixFilePermissions.fromString("rw-------")
            if (create && Files.notExists(keyPath, NOFOLLOW_LINKS)) {
                Files.createDirectories(keyPath.parent)
                val temporary =
                    Files.createTempFile(
                        keyPath.parent,
                        ".jagex-key-",
                        ".tmp",
                        PosixFilePermissions.asFileAttribute(permissions),
                    )
                val key = ByteArray(KEY_SIZE).also(random::nextBytes)
                try {
                    Files.write(temporary, key, WRITE, TRUNCATE_EXISTING, SYNC)
                    // Publish the full key without replacing a key created by another process.
                    Files.createLink(keyPath, temporary)
                } catch (_: FileAlreadyExistsException) {
                    // Read the other process's key below.
                } finally {
                    key.fill(0)
                    Files.deleteIfExists(temporary)
                }
            }
            if (Files.getPosixFilePermissions(keyPath, NOFOLLOW_LINKS) != permissions) {
                throw IOException("The Jagex account key must have owner-only read and write permissions")
            }
            return Files.newInputStream(keyPath, NOFOLLOW_LINKS).use { stream ->
                val key = stream.readNBytes(KEY_SIZE + 1)
                if (key.size != KEY_SIZE) {
                    key.fill(0)
                    throw IOException("Invalid Jagex account key")
                }
                key
            }
        }
    }
}
