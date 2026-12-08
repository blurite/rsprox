package net.rsprox.shared.symbols

import net.rsprox.cache.api.rs3.Rs3Gameval
import net.rsprox.shared.ScriptVarType
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import kotlin.io.path.createDirectory
import kotlin.io.path.invariantSeparatorsPathString
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SymbolDictionaryProviderTest {
    @TempDir
    internal lateinit var directory: Path

    @Test
    fun `each game reads its own configuration and symbol files`() {
        val osrs = directory.resolve("osrs").createDirectory()
        val rs3 = directory.resolve("rs3").createDirectory()
        osrs.resolve("obj.sym").writeText("42 osrs_obj\n")
        rs3.resolve("rs3-items.sym").writeText("42 rs3_obj\n")
        rs3.resolve("varc.sym").writeText("42 rs3_varc\n")
        rs3.resolve("clientscript.sym").writeText("42 rs3_script\n")
        directory.resolve("symbols.properties").writeText(configuration(osrs))

        val osrsDictionary = SymbolDictionaryProvider.load(directory, SymbolDictionaryProvider.Game.OSRS)
        assertEquals("osrs_obj", osrsDictionary.getScriptVarTypeName(42, ScriptVarType.OBJ))
        assertNull(
            SymbolDictionaryProvider
                .load(
                    directory,
                    SymbolDictionaryProvider.Game.RS3,
                ).getRs3GamevalName(42, Rs3Gameval.OBJ),
        )

        directory.resolve("symbols-rs3.properties").writeText(configuration(rs3) + "symbol.type.obj.path=rs3-items\n")
        val rs3Dictionary = SymbolDictionaryProvider.load(directory, SymbolDictionaryProvider.Game.RS3)
        assertEquals("rs3_obj", rs3Dictionary.getRs3GamevalName(42, Rs3Gameval.OBJ))
        assertEquals("rs3_obj", rs3Dictionary.getScriptVarTypeName(42, ScriptVarType.NAMEDOBJ))
        assertEquals("rs3_varc", rs3Dictionary.getVarcName(42))
        assertEquals("rs3_script", rs3Dictionary.getScriptName(42))
        assertEquals("osrs_obj", osrsDictionary.getScriptVarTypeName(42, ScriptVarType.OBJ))
        assertNull(osrsDictionary.getRs3GamevalName(42, Rs3Gameval.OBJ))
    }

    private fun configuration(root: Path): String {
        return "symbol.root.path=${root.invariantSeparatorsPathString}\n" +
            "symbol.root.extension=sym\n" +
            "symbol.root.regex=^(?<ID>[0-9]+)[ ]+(?<NAME>.+)$\n"
    }
}
