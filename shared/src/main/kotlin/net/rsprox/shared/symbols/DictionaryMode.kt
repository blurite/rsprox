package net.rsprox.shared.symbols

import net.rsprox.shared.property.NopSymbolDictionary
import net.rsprox.shared.property.SymbolDictionary
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSet

/** Source preference shared by both games. Symbol data still belongs to the individual game. */
public enum class DictionaryMode(
    private val label: String,
) {
    NAMES_OFF("Names off"),
    CUSTOM_ONLY("Custom only"),
    OFFICIAL_ONLY("Official only"),
    OFFICIAL_WITH_CUSTOM_FALLBACK("Official with custom fallback"),
    ;

    public fun select(
        official: () -> SymbolDictionary,
        custom: () -> SymbolDictionary,
    ): SymbolDictionary {
        return when (this) {
            NAMES_OFF -> NopSymbolDictionary
            CUSTOM_ONLY -> custom()
            OFFICIAL_ONLY -> official()
            OFFICIAL_WITH_CUSTOM_FALLBACK -> {
                val officialDictionary = official()
                val customDictionary = custom()
                if (customDictionary === SymbolDictionary.EMPTY_SYMBOL_DICTIONARY) {
                    officialDictionary
                } else {
                    CompositeSymbolDictionary(officialDictionary, customDictionary)
                }
            }
        }
    }

    public fun save(active: SettingSet) {
        if (this == NAMES_OFF) {
            active.set(mapOf(Setting.DISABLE_DICTIONARY_NAMES to true))
            return
        }
        val values =
            mutableMapOf(
                Setting.DISABLE_DICTIONARY_NAMES to false,
                Setting.USE_OFFICIAL_DICTIONARY to (this != CUSTOM_ONLY),
            )
        if (this != CUSTOM_ONLY) {
            values[Setting.PREFER_OFFICIAL_DICTIONARY] = this == OFFICIAL_WITH_CUSTOM_FALLBACK
        }
        active.set(values)
    }

    override fun toString(): String {
        return label
    }

    public companion object {
        public val settings: Set<Setting> =
            setOf(
                Setting.DISABLE_DICTIONARY_NAMES,
                Setting.USE_OFFICIAL_DICTIONARY,
                Setting.PREFER_OFFICIAL_DICTIONARY,
            )

        public fun from(active: SettingSet): DictionaryMode {
            return when {
                active[Setting.DISABLE_DICTIONARY_NAMES] -> NAMES_OFF
                !active[Setting.USE_OFFICIAL_DICTIONARY] -> CUSTOM_ONLY
                active[Setting.PREFER_OFFICIAL_DICTIONARY] -> OFFICIAL_WITH_CUSTOM_FALLBACK
                else -> OFFICIAL_ONLY
            }
        }
    }
}
