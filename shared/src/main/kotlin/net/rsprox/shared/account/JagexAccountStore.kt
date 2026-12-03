package net.rsprox.shared.account

import java.nio.file.Path

public interface JagexAccountStore {
    public val accounts: List<JagexAccount>
    public var selectedCharacterId: Int?

    public fun add(account: JagexAccount)

    public fun importRuneLiteCredentials(path: Path)

    public fun exportRuneLiteCredentials(
        account: JagexAccount,
        character: JagexCharacter,
        path: Path,
    )

    public fun delete(account: JagexAccount)

    public fun populate(
        accounts: List<JagexAccount>,
        selectedCharacterId: Int?,
    )

    public class ImportFailure(
        message: String,
    ) : Exception(message)
}
