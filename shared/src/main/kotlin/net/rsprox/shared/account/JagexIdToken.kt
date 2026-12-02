package net.rsprox.shared.account

import com.auth0.jwt.JWT
import com.auth0.jwt.exceptions.JWTDecodeException

/** Unverified claims. Jagex validates the token when issuing a game session. */
public class JagexIdToken private constructor(
    public val subject: String?,
    public val nickname: String?,
    public val nonce: String?,
) {
    public companion object {
        public fun decode(token: String): JagexIdToken? =
            try {
                val claims = JWT.decode(token)
                JagexIdToken(
                    claims.subject?.takeIf(String::isNotBlank),
                    claims
                        .getClaim("nickname")
                        .asString()
                        ?.trim()
                        ?.takeIf(String::isNotEmpty),
                    claims.getClaim("nonce").asString(),
                )
            } catch (_: JWTDecodeException) {
                null
            }
    }
}
