package net.rsprox.proxy.config

import net.rsprox.proxy.worlds.WorldFlag
import java.net.URL

@JvmInline
public value class JavConfig(
    public val text: String,
) {
    public constructor(url: URL) : this(parseText(url))

    public fun getRevision(): Int {
        return getParam(REVISION_PARAM)
            ?.toIntOrNull()
            ?: throw IllegalStateException("Jav config does not support revision.")
    }

    public fun getWorldListUrl(): String {
        return getParam(WORLD_LIST_PARAM)
            ?: throw IllegalStateException("Jav config does not support world list.")
    }

    public fun getCodebase(): String {
        return text
            .lineSequence()
            .first { line ->
                line.startsWith("codebase=")
            }.substring(9)
    }

    public fun replaceWorldListUrl(replacement: String): JavConfig {
        return toBuilder()
            .replaceParam(WORLD_LIST_PARAM, replacement)
            .build()
    }

    public fun replaceCodebase(replacement: String): JavConfig {
        return toBuilder()
            .replaceProperty(CODEBASE, replacement)
            .build()
    }

    public fun replaceJagexAuthUrl(replacement: String): JavConfig {
        return toBuilder()
            .replaceParam(JAGEX_AUTH_PARAM, replacement)
            .build()
    }

    public fun replaceRuneScapeAuthUrl(replacement: String): JavConfig {
        return toBuilder()
            .replaceParam(RUNESCAPE_AUTH_PARAM, replacement)
            .build()
    }

    public fun replaceInitialWorld(worldId: Int): JavConfig {
        return toBuilder()
            .replaceParam(INITIAL_WORLD_PARAM, worldId)
            .build()
    }

    public fun replaceRevision(revision: Int): JavConfig {
        return toBuilder()
            .replaceParam(REVISION_PARAM, revision)
            .build()
    }

    public fun replaceModeWhat(value: Int): JavConfig {
        return toBuilder()
            .replaceParam(MODEWHAT_PARAM, value)
            .build()
    }

    public fun replaceWorldProperties(properties: Int): JavConfig {
        return toBuilder()
            .replaceParam(MEMBERS_PARAM, properties and WorldFlag.MEMBERS.bitflag != 0)
            .replaceParam(WORLD_PROPERTIES_PARAM, properties)
            .build()
    }

    private fun toBuilder(): JavConfigBuilder {
        return JavConfigBuilder(this)
    }

    private fun getParam(id: Int): String? {
        val prefix = "param=$id="
        val line =
            text
                .lineSequence()
                .firstOrNull { line -> line.startsWith(prefix) }
                ?: return null
        return line.substring(prefix.length)
    }

    public companion object {
        public const val OFFICIAL_URL: String = "https://oldschool.config.runescape.com/jav_config.ws"

        private const val MEMBERS_PARAM: Int = 3
        private const val WORLD_PROPERTIES_PARAM: Int = 5
        private const val REVISION_PARAM: Int = 25
        private const val INITIAL_WORLD_PARAM: Int = 12
        private const val WORLD_LIST_PARAM: Int = 17
        private const val JAGEX_AUTH_PARAM: Int = 11
        private const val RUNESCAPE_AUTH_PARAM: Int = 22
        private const val MODEWHAT_PARAM: Int = 15
        private const val CODEBASE = "codebase"

        private fun parseText(url: URL): String {
            return url.readText(Charsets.UTF_8)
        }
    }
}
