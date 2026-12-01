package net.rsprox.gui.auth

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import io.netty.handler.codec.http.QueryStringDecoder
import java.awt.Desktop
import java.io.IOException
import java.net.URI
import java.security.SecureRandom
import java.util.Base64
import java.util.concurrent.CompletableFuture
import javax.swing.SwingUtilities

public class JagexAuthenticator {
    private val httpServer = AuthHttpServer()
    private var state: Int = 0

    public fun requestOAuth2(): CompletableFuture<AuthHttpServer.OAuth2Response> {
        val state = state++
        val url = authorizationUri("%08d".format(state), "00000000")
        val future = httpServer.waitForResponse(state)
        SwingUtilities.invokeLater {
            if (future.isDone) return@invokeLater
            try {
                val desktop = if (Desktop.isDesktopSupported()) Desktop.getDesktop() else null
                if (desktop != null && desktop.isSupported(Desktop.Action.BROWSE)) {
                    desktop.browse(url)
                } else if (System.getProperty("os.name").contains("Linux")) {
                    val user = System.getenv("SUDO_USER")
                    val command = if (user.isNullOrBlank()) listOf("xdg-open") else listOf("sudo", "--user", user, "xdg-open")
                    ProcessBuilder(command + url.toASCIIString()).start()
                } else {
                    error("Unsupported OS for opening browser")
                }
            } catch (e: Exception) {
                future.completeExceptionally(e)
            }
        }
        return future
    }

    internal fun requestEmbeddedOAuth2(): AuthHttpServer.OAuth2Response? {
        val state = randomParameter()
        val nonce = randomParameter()
        val callback = EmbeddedJagexSignIn.requestCallback(authorizationUri(state, nonce), state) ?: return null
        return parseEmbeddedCallback(callback, state, nonce)
    }

    internal fun accountNickname(idToken: String): String? =
        try {
            decodeTokenClaims(idToken)?.get("nickname")?.textValue()?.trim()?.takeIf(String::isNotEmpty)
        } catch (_: IllegalArgumentException) {
            null
        } catch (_: IOException) {
            null
        }

    internal fun parseEmbeddedCallback(
        callback: URI,
        state: String,
        nonce: String,
    ): AuthHttpServer.OAuth2Response {
        check(
            callback.scheme.equals("http", ignoreCase = true) &&
                callback.host.equals("localhost", ignoreCase = true) &&
                callback.userInfo == null &&
                (callback.port == -1 || callback.port == 80) &&
                (callback.path.isEmpty() || callback.path == "/") &&
                callback.rawQuery == null,
        ) { "Unexpected Jagex sign-in callback" }
        val fragment = checkNotNull(callback.rawFragment) { "Missing Jagex sign-in response" }
        val parameters = QueryStringDecoder("/?$fragment").parameters()
        check(parameters["error"] == null) { "Jagex declined the sign-in" }
        check(parameters["state"]?.singleOrNull() == state) { "Invalid Jagex sign-in state" }
        val code =
            checkNotNull(parameters["code"]?.singleOrNull()?.takeIf(String::isNotBlank)) { "Missing Jagex authorization code" }
        val idToken =
            checkNotNull(parameters["id_token"]?.singleOrNull()?.takeIf(String::isNotBlank)) { "Missing Jagex ID token" }
        val claims = decodeTokenClaims(idToken)
        check(claims?.path("nonce")?.asText() == nonce) { "Invalid Jagex sign-in nonce" }
        return AuthHttpServer.OAuth2Response(code, idToken)
    }

    private companion object {
        const val AUTH_ENDPOINT = "https://account.jagex.com/oauth2/auth"
        const val CLIENT_ID = "1fddee4e-b100-4f4e-b2b0-097f9088f9d2"
        val random = SecureRandom()
        val json = ObjectMapper()

        fun decodeTokenClaims(idToken: String): JsonNode? {
            val parts = idToken.split('.', limit = 4)
            require(parts.size == 3) { "Invalid Jagex ID token" }
            return json.readTree(Base64.getUrlDecoder().decode(parts[1]))
        }

        fun randomParameter(): String = Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(32).also(random::nextBytes))

        fun authorizationUri(state: String, nonce: String): URI =
            URI(
                "$AUTH_ENDPOINT?response_type=id_token+code" +
                    "&client_id=$CLIENT_ID" +
                    "&nonce=$nonce" +
                    "&state=$state" +
                    "&prompt=login" +
                    "&scope=openid+offline",
            )
    }
}
