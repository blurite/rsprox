package net.rsprox.proxy.accounts

import net.rsprox.proxy.rsa.Rsa.useTempFile
import net.rsprox.shared.account.JagexAccountStore.ImportFailure
import net.rsprox.shared.account.JagexCharacter
import java.nio.file.Files
import java.nio.file.Path
import java.util.Properties

internal object RuneLiteCredentials {
    fun readSession(path: Path): Session {
        val properties = read(path)
        val sessionId = properties.getProperty(SESSION_ID)
        val characterId = properties.getProperty(CHARACTER_ID)?.toIntOrNull()
        if (sessionId.isNullOrEmpty() || characterId == null || characterId <= 0) {
            throw ImportFailure("This file needs a Jagex session ID and character ID.")
        }
        if (sessionId.any { it !in '!'..'~' || it == ',' }) {
            throw ImportFailure("The Jagex session ID in this file is invalid.")
        }
        return Session(sessionId, characterId)
    }

    fun readEnvironment(path: Path): Map<String, String> {
        val properties = read(path)
        return buildMap {
            for (name in launcherKeys) {
                val value = properties.getProperty(name) ?: continue
                if ('\u0000' !in value) put(name, value)
            }
        }
    }

    fun write(
        path: Path,
        sessionId: String,
        character: JagexCharacter,
    ) {
        val properties =
            Properties().apply {
                putAll(launchEnvironment(sessionId, character.accountId.toString(), character.displayName.orEmpty()))
            }
        val destination = path.toAbsolutePath()
        destination.parent.useTempFile(".runelite-credentials-", ".tmp") { temporary ->
            Files.newBufferedWriter(temporary, Charsets.UTF_8).use {
                properties.store(it, "Contains a Jagex account session")
            }
            Files.move(temporary, destination)
        }
    }

    fun launchEnvironment(
        sessionId: String,
        characterId: String,
        displayName: String,
    ): Map<String, String> =
        mapOf(
            SESSION_ID to sessionId,
            CHARACTER_ID to characterId,
            "JX_DISPLAY_NAME" to displayName,
            "JX_ACCESS_TOKEN" to "",
            "JX_REFRESH_TOKEN" to "",
        )

    private fun read(path: Path): Properties =
        Properties().apply {
            Files.newBufferedReader(path, Charsets.UTF_8).use { load(it) }
        }

    class Session(
        val sessionId: String,
        val characterId: Int,
    )

    private const val SESSION_ID = "JX_SESSION_ID"
    private const val CHARACTER_ID = "JX_CHARACTER_ID"
    private val launcherKeys =
        listOf(SESSION_ID, CHARACTER_ID, "JX_DISPLAY_NAME", "JX_ACCESS_TOKEN", "JX_REFRESH_TOKEN")
}
