package net.rsprox.shared.property

import net.rsprox.cache.api.rs3.Rs3Gameval
import net.rsprox.shared.ScriptVarType

public sealed interface SymbolType {
    public data object VarpSymbol : SymbolType

    public data object VarbitSymbol : SymbolType

    public data object ScriptSymbol : SymbolType

    public data class ScriptVarTypeSymbol(
        public val type: ScriptVarType,
    ) : SymbolType

    public data class Rs3GamevalSymbol(
        public val type: Rs3Gameval,
    ) : SymbolType
}
