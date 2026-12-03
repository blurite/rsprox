package net.rsprox.patch.native

import java.security.MessageDigest

internal object NativeBranding {
    @OptIn(ExperimentalStdlibApi::class)
    fun edits(
        source: ByteArray,
        executable: NativeExecutable,
        domain: String?,
        name: String?,
        reservedEdits: List<NativeEdit>,
        warnings: MutableList<String>,
    ): List<NativeEdit> {
        if (domain == null && name == null) return emptyList()
        require(listOfNotNull(domain, name).all { it.isNotBlank() && '\u0000' !in it }) {
            "Client name and site domain must be nonempty and contain no NUL bytes"
        }

        val hash = MessageDigest.getInstance("SHA-256").digest(source).toHexString()
        val sites = approvedBuilds[hash]
        if (sites == null) {
            warnings += "Skipped client branding because this executable has no approved branding sites"
            return emptyList()
        }

        val section = executable.strings
        return sites.mapNotNull { site ->
            val replacement =
                when (site.field) {
                    Field.LOGIN_GREETING -> name?.let { "Welcome to $it" }
                    Field.SUPPORT_LINK -> domain?.let { "https://support.$it/hc/en-gb" }
                } ?: return@mapNotNull null
            if (replacement == site.original) return@mapNotNull null

            val expected = site.original.encodeToByteArray()
            val end = site.offset + expected.size
            val matches =
                site.offset in section.start until section.end &&
                    end < section.end &&
                    (site.offset == section.start || source[site.offset - 1] == 0.toByte()) &&
                    source[end] == 0.toByte() &&
                    expected.indices.all { source[site.offset + it] == expected[it] }
            if (!matches || reservedEdits.any { it.offset <= end && site.offset < it.end }) {
                warnings +=
                    "Skipped client branding for ${site.field.label} because its approved slot could not be verified"
                return@mapNotNull null
            }

            val bytes = replacement.encodeToByteArray()
            if (bytes.size > expected.size) {
                warnings += "Skipped client branding for ${site.field.label} because the replacement did not fit"
                return@mapNotNull null
            }
            val payload = bytes.copyOf(expected.size)
            payload.fill(site.padding, bytes.size)
            NativeEdit("client branding", section, site.offset, payload)
        }
    }

    private enum class Field(
        val label: String,
    ) {
        LOGIN_GREETING("the login greeting"),
        SUPPORT_LINK("the login support link"),
    }

    private data class Site(
        val field: Field,
        val offset: Int,
        val original: String,
        val padding: Byte = 0,
    )

    // Hashes pin the reviewed consumers as well as the bytes in the string section.
    private val approvedBuilds =
        mapOf(
            // OSRS Windows 243.1. The greeting initializers at 0xC414 and 0xCAA4 read a C string.
            // The login help handler at 0xA86F9 also reads a C string.
            "e470c533a26e78793e2bd326dab0ee6424475558a38719595f464a8bca534e4e" to
                listOf(
                    Site(Field.LOGIN_GREETING, 0xC12580, "Welcome to Old School RuneScape"),
                    Site(Field.SUPPORT_LINK, 0xBAC2C8, "https://support.runescape.com/hc/en-gb"),
                ),
            // OSRS macOS 243.1. The greeting initializers at 0xA5D9F8 and 0xA5E2DE copy 31 bytes.
            // The login help handler at 0x7DF117 reads a C string.
            "f391adaf287904ba2aaae28de3255714066497b6d7f583728e5d127d7405a9ef" to
                listOf(
                    Site(
                        Field.LOGIN_GREETING,
                        0x10F0CD1,
                        "Welcome to Old School RuneScape",
                        padding = ' '.code.toByte(),
                    ),
                    Site(Field.SUPPORT_LINK, 0x10EC890, "https://support.runescape.com/hc/en-gb"),
                ),
        )
}
