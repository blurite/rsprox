package net.rsprox.shared.account

public class JagexAccount(
    public val idToken: String,
    public var sessionId: String? = null,
) {
    private val claims = JagexIdToken.decode(idToken)
    public val subject: String? get() = claims?.subject
    public val nickname: String? get() = claims?.nickname

    @Volatile
    private var characterState = CharacterState(emptyList(), null)

    public val characters: List<JagexCharacter> get() = characterState.characters
    public val characterLoadFailure: CharacterLoadFailure? get() = characterState.failure

    public fun updateCharacters(characters: List<JagexCharacter>) {
        characterState = CharacterState(characters.toList(), null)
    }

    public fun failCharacterLoad(failure: CharacterLoadFailure) {
        characterState = CharacterState(emptyList(), failure)
    }

    public enum class CharacterLoadFailure {
        SIGN_IN_REQUIRED,
        UNAVAILABLE,
    }

    private data class CharacterState(
        val characters: List<JagexCharacter>,
        val failure: CharacterLoadFailure?,
    )
}
