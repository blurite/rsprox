package net.rsprox.shared.account

public class JagexAccount(
    public val idToken: String,
    public var sessionId: String? = null,
) {
    private val claims = JagexIdToken.decode(idToken)
    public val subject: String? get() = claims?.subject
    public val nickname: String? get() = claims?.nickname

    @Volatile
    public var characters: List<JagexCharacter> = emptyList()
        private set

    public fun updateCharacters(characters: List<JagexCharacter>) {
        this.characters = characters.toList()
    }
}
