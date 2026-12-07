package net.rsprox.shared.symbols

import net.rsprox.shared.property.SymbolDictionary
import java.nio.charset.Charset
import java.nio.file.Path
import java.util.Properties
import kotlin.io.path.Path
import kotlin.io.path.exists
import kotlin.io.path.readText

public object SymbolDictionaryProvider {
    private val DEFAULT_PROPERTIES_CHARSET: Charset = Charsets.ISO_8859_1
    private val CONFIGURATION_PATH: Path = Path(System.getProperty("user.home"), ".rsprox")
    private val dictionaries = mutableMapOf<Game, SymbolDictionary>()

    internal enum class Game(
        val fileName: String,
    ) {
        OSRS("symbols.properties"),
        RS3("symbols-rs3.properties"),
    }

    internal fun load(
        directory: Path,
        game: Game,
    ): SymbolDictionary {
        val path = directory.resolve(game.fileName)
        if (!path.exists()) return SymbolDictionary.EMPTY_SYMBOL_DICTIONARY
        val properties = Properties()
        properties.load(path.readText().byteInputStream(DEFAULT_PROPERTIES_CHARSET))
        val symbolProperties = SymbolProperties.load(properties)
        val types =
            when (game) {
                Game.OSRS -> symbolProperties.buildSymbolTypeEntries()
                Game.RS3 -> symbolProperties.buildRs3SymbolTypeEntries()
            }
        return WatchServiceSymbolDictionary(types)
    }

    @Synchronized
    public fun stop() {
        for (dictionary in dictionaries.values) dictionary.stop()
        dictionaries.clear()
    }

    public fun get(): SymbolDictionary {
        return get(Game.OSRS)
    }

    public fun getRs3(): SymbolDictionary {
        return get(Game.RS3)
    }

    @Synchronized
    private fun get(game: Game): SymbolDictionary {
        return dictionaries.getOrPut(game) { load(CONFIGURATION_PATH, game).also { it.start() } }
    }
}
