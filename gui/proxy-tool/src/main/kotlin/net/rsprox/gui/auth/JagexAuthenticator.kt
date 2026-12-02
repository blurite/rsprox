package net.rsprox.gui.auth

import io.netty.handler.codec.http.QueryStringDecoder
import net.rsprox.shared.account.JagexIdToken
import java.awt.Desktop
import java.net.URI
import java.security.SecureRandom
import java.util.Base64
import java.util.concurrent.CompletableFuture
import javax.swing.SwingUtilities

public class JagexAuthenticator {
    private val httpServer = AuthHttpServer()

    public fun requestOAuth2(): CompletableFuture<String> {
        val state = randomParameter()
        val nonce = randomParameter()
        val url = authorizationUri(state, nonce)
        val future = httpServer.waitForResponse(state, nonce)
        SwingUtilities.invokeLater {
            if (future.isDone) return@invokeLater
            try {
                val desktop = if (Desktop.isDesktopSupported()) Desktop.getDesktop() else null
                if (desktop != null && desktop.isSupported(Desktop.Action.BROWSE)) {
                    desktop.browse(url)
                } else if (System.getProperty("os.name").contains("Linux")) {
                    val user = System.getenv("SUDO_USER")
                    val command =
                        if (user.isNullOrBlank()) {
                            listOf(
                                "xdg-open",
                            )
                        } else {
                            listOf("sudo", "--user", user, "xdg-open")
                        }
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

    internal fun requestEmbeddedOAuth2(): String? {
        val state = randomParameter()
        val nonce = randomParameter()
        val callback = EmbeddedJagexSignIn.requestCallback(authorizationUri(state, nonce), state) ?: return null
        return parseEmbeddedCallback(callback, state, nonce)
    }

    internal fun parseEmbeddedCallback(
        callback: URI,
        state: String,
        nonce: String,
    ): String {
        check(
            callback.scheme.equals("http", ignoreCase = true) &&
                callback.host.equals("localhost", ignoreCase = true) &&
                callback.userInfo == null &&
                (callback.port == -1 || callback.port == 80) &&
                (callback.path.isEmpty() || callback.path == "/") &&
                callback.rawQuery == null,
        ) { "Unexpected Jagex sign-in callback" }
        val fragment = checkNotNull(callback.rawFragment) { "Missing Jagex sign-in response" }
        return validateResponse(QueryStringDecoder(fragment, false).parameters(), state, nonce)
    }

    internal companion object {
        private const val AUTH_ENDPOINT = "https://account.jagex.com/oauth2/auth"
        private const val CLIENT_ID = "1fddee4e-b100-4f4e-b2b0-097f9088f9d2"
        private val random = SecureRandom()

        fun validateResponse(
            parameters: Map<String, List<String>>,
            state: String,
            nonce: String,
        ): String {
            check(parameters["error"] == null) { "Jagex declined the sign-in" }
            check(parameters["state"]?.singleOrNull() == state) { "Invalid Jagex sign-in state" }
            check(!parameters["code"]?.singleOrNull().isNullOrBlank()) { "Missing Jagex authorization code" }
            val idToken =
                checkNotNull(
                    parameters["id_token"]?.singleOrNull()?.takeIf(String::isNotBlank),
                ) { "Missing Jagex ID token" }
            check(JagexIdToken.decode(idToken)?.nonce == nonce) { "Invalid Jagex sign-in nonce" }
            return idToken
        }

        private fun randomParameter(): String =
            Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(32).also(random::nextBytes))

        private fun authorizationUri(
            state: String,
            nonce: String,
        ): URI =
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
