package net.rsprox.proxy.accounts

import net.rsprox.shared.account.JagexAccountStore.ImportFailure
import net.rsprox.shared.account.JagexCharacter
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RuneLiteCredentialsTest {
    @Test
    fun `reads RuneLite text as UTF-8 and limits launch variables to launcher keys`() {
        withProperties(
            """
            JX_SESSION_ID=test-session
            JX_CHARACTER_ID=42
            JX_DISPLAY_NAME=Piñata
            JX_REFRESH_TOKEN=
            JAVA_TOOL_OPTIONS=ignored
            JX_UNRECOGNIZED=ignored
            """.trimIndent(),
        ) { path ->
            val session = RuneLiteCredentials.readSession(path)
            assertEquals("test-session", session.sessionId)
            assertEquals(42, session.characterId)
            assertEquals(
                mapOf(
                    "JX_SESSION_ID" to "test-session",
                    "JX_CHARACTER_ID" to "42",
                    "JX_DISPLAY_NAME" to "Piñata",
                    "JX_REFRESH_TOKEN" to "",
                ),
                RuneLiteCredentials.readEnvironment(path),
            )
        }
    }

    @Test
    fun `rejects files without a usable session and character pair`() {
        for (contents in listOf(
            "JX_ACCESS_TOKEN=test-access\nJX_REFRESH_TOKEN=test-refresh",
            "JX_SESSION_ID=test-session\nJX_CHARACTER_ID=invalid",
            "JX_SESSION_ID=test,session\nJX_CHARACTER_ID=42",
            "JX_SESSION_ID=test\\u000asession\nJX_CHARACTER_ID=42",
        )) {
            withProperties(contents) { path ->
                assertFailsWith<ImportFailure> { RuneLiteCredentials.readSession(path) }
            }
        }
    }

    @Test
    fun `exports UTF-8 launcher properties and preserves an existing destination`() {
        val directory = Files.createTempDirectory("runelite-export-test-")
        val path = directory.resolve("credentials.properties")
        val character = JagexCharacter(accountId = 42, displayName = "Piñata", userHash = 0)
        try {
            RuneLiteCredentials.write(path, "test-session", character)
            assertEquals(
                mapOf(
                    "JX_SESSION_ID" to "test-session",
                    "JX_CHARACTER_ID" to "42",
                    "JX_DISPLAY_NAME" to "Piñata",
                    "JX_ACCESS_TOKEN" to "",
                    "JX_REFRESH_TOKEN" to "",
                ),
                RuneLiteCredentials.readEnvironment(path),
            )
            assertEquals(42, RuneLiteCredentials.readSession(path).characterId)

            val saved = Files.readString(path)
            assertFailsWith<FileAlreadyExistsException> {
                RuneLiteCredentials.write(path, "test-replacement", character)
            }
            assertEquals(saved, Files.readString(path))
        } finally {
            Files.deleteIfExists(path)
            Files.deleteIfExists(directory)
        }
    }

    private fun withProperties(
        contents: String,
        check: (Path) -> Unit,
    ) {
        val path = Files.createTempFile("runelite-credential-test-", ".properties")
        try {
            Files.writeString(path, contents)
            check(path)
        } finally {
            Files.deleteIfExists(path)
        }
    }
}
