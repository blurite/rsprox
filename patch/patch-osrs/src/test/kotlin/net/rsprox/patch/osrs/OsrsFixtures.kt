package net.rsprox.patch.osrs

import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import kotlin.test.assertEquals

internal data class OsrsFixture(
    val platform: OsrsPlatform,
    val revision: String,
    val directory: Path,
    val sha256: String,
    val rsaSha256: String,
) {
    val wireRevision: Int get() = revision.substringBefore('.').toInt()

    fun readExecutable(
        path: Path =
            directory.resolve(
                if (platform ==
                    OsrsPlatform.WINDOWS
                ) {
                    "osclient.exe"
                } else {
                    "osclient"
                },
            ),
    ): ByteArray {
        val source = Files.readAllBytes(path)
        assertEquals(sha256, sha256(source), "$platform $revision input hash")
        return source
    }

    override fun toString(): String = "$platform $revision"
}

internal fun pinnedOsrsFixtures(): List<OsrsFixture> {
    val directory = Path.of(checkNotNull(System.getProperty("rsprox.osrs.fixtureDirectory")))
    val manifest = checkNotNull(OsrsFixture::class.java.getResourceAsStream("/osrs-fixtures.csv"))
    return manifest.bufferedReader().useLines { rows ->
        rows
            .drop(1)
            .map { row ->
                val (platform, revision, sha256, rsaSha256) = row.split(',')
                OsrsFixture(
                    OsrsPlatform.valueOf(platform.uppercase()),
                    revision,
                    directory.resolve(platform).resolve(revision),
                    sha256,
                    rsaSha256,
                )
            }.toList()
    }
}

@OptIn(ExperimentalStdlibApi::class)
internal fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes).toHexString()
