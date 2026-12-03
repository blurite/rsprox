package net.rsprox.proxy.accounts

import net.rsprox.shared.account.JagexAccountStore.ImportFailure
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.jupiter.api.condition.EnabledOnOs
import org.junit.jupiter.api.condition.OS
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@EnabledOnOs(OS.WINDOWS)
class RuneLiteAccountImportTest {
    @TempDir
    lateinit var directory: Path

    @Test
    fun `persists the selected character and preserves it when a later import fails`() {
        val client =
            OkHttpClient
                .Builder()
                .addInterceptor { chain ->
                    val request = chain.request()
                    assertEquals("/game-session/v1/accounts", request.url.encodedPath)
                    val status =
                        when (request.header("Authorization")) {
                            "Bearer test-session" -> 200
                            "Bearer test-expired" -> 401
                            else -> error("Unexpected test session")
                        }
                    Response
                        .Builder()
                        .request(request)
                        .protocol(Protocol.HTTP_1_1)
                        .code(status)
                        .message("Test response")
                        .body(
                            """[{"accountId":1,"displayName":"Piñata","userHash":123},{"accountId":2,"displayName":"Other","userHash":456}]"""
                                .toResponseBody(),
                        ).build()
                }.build()
        val accountPath = directory.resolve("accounts")
        val credentials = directory.resolve("credentials.properties")
        Files.writeString(credentials, "JX_SESSION_ID=test-session\nJX_CHARACTER_ID=1")

        val store = DefaultJagexAccountStore.load(accountPath, client)
        store.importRuneLiteCredentials(credentials)

        val saved = Files.readString(accountPath)
        assertTrue(saved.startsWith("rsprox-jagex-accounts-"))
        assertFalse(saved.contains("test-session"))
        val reopened = DefaultJagexAccountStore.load(accountPath, client)
        val imported = reopened.accounts.single()
        assertEquals(1, reopened.selectedCharacterId)
        assertEquals(1, imported.importedCharacterId)
        assertEquals("Piñata", imported.characters.single().displayName)

        val exported = directory.resolve("exported.properties")
        reopened.exportRuneLiteCredentials(imported, imported.characters.single(), exported)
        val exportedSession = RuneLiteCredentials.readSession(exported)
        assertEquals("test-session", exportedSession.sessionId)
        assertEquals(1, exportedSession.characterId)

        Files.writeString(credentials, "JX_SESSION_ID=test-expired\nJX_CHARACTER_ID=1")
        assertFailsWith<ImportFailure> { reopened.importRuneLiteCredentials(credentials) }
        Files.writeString(credentials, "JX_SESSION_ID=test-session\nJX_CHARACTER_ID=3")
        assertFailsWith<ImportFailure> { reopened.importRuneLiteCredentials(credentials) }
        assertEquals(saved, Files.readString(accountPath))
        assertEquals(imported, reopened.accounts.single())
    }
}
