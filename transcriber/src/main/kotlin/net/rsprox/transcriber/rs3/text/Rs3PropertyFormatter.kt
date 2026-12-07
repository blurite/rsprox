package net.rsprox.transcriber.rs3.text

import net.rsprox.cache.api.type.ClientScriptDefinitionProvider
import net.rsprox.shared.property.OmitFilteredPropertyTreeFormatter
import net.rsprox.shared.property.PropertyFormatterCollection
import net.rsprox.shared.property.SymbolDictionary
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSetStore
import net.rsprox.shared.symbols.DictionaryMode
import net.rsprox.shared.symbols.SymbolDictionaryProvider

/** Shared by live GUI previews and text output, using symbols supplied by the caller. */
public object Rs3PropertyFormatter {
    public fun create(
        settings: SettingSetStore,
        symbols: SymbolDictionary,
        clientScripts: ClientScriptDefinitionProvider = ClientScriptDefinitionProvider.EMPTY,
    ): OmitFilteredPropertyTreeFormatter {
        return create(settings, symbols, clientScripts, SymbolDictionaryProvider::getRs3)
    }

    internal fun create(
        settings: SettingSetStore,
        symbols: SymbolDictionary,
        clientScripts: ClientScriptDefinitionProvider,
        custom: () -> SymbolDictionary,
    ): OmitFilteredPropertyTreeFormatter {
        val customDictionary by lazy(custom)
        val dictionary =
            object : SymbolDictionary by symbols {
                override fun getScriptName(id: Int): String? {
                    if (!settings.getActive()[Setting.INFER_CLIENTSCRIPT_NAMES]) return null
                    return clientScripts.getClientScriptDefinition(id)?.name
                }
            }
        return OmitFilteredPropertyTreeFormatter(
            PropertyFormatterCollection.withDictionary(settings.getActive()) {
                DictionaryMode.from(settings.getActive()).select(
                    official = { dictionary.also { it.start() } },
                    custom = { customDictionary },
                )
            },
        )
    }
}
