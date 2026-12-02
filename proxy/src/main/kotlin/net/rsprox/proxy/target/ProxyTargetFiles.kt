package net.rsprox.proxy.target

import net.rsprox.proxy.config.CONFIGURATION_PATH
import java.io.InputStream
import java.net.URL
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING

internal val PROXY_TARGETS_FILE: Path = CONFIGURATION_PATH.resolve("proxy-targets.yaml")
internal val ALT_PROXY_TARGETS_FILE: Path = CONFIGURATION_PATH.resolve("proxy-targets.yml")

internal fun URL.openProxyTargetStream(): InputStream =
    openConnection()
        .apply {
            connectTimeout = 5_000
            readTimeout = 10_000
        }.getInputStream()

internal fun Path.writeProxyTargetFile(write: (Path) -> Unit) {
    val temporary = Files.createTempFile(parent, ".proxy-target-", ".tmp")
    try {
        write(temporary)
        try {
            Files.move(temporary, this, ATOMIC_MOVE, REPLACE_EXISTING)
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(temporary, this, REPLACE_EXISTING)
        }
    } finally {
        Files.deleteIfExists(temporary)
    }
}
