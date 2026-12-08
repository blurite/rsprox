package net.rsprox.transcriber.text

import net.rsprox.shared.ScriptVarType
import net.rsprox.shared.property.ChildProperty
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.PropertyFormatterCollection
import net.rsprox.shared.property.any
import net.rsprox.shared.property.createScriptVarType
import net.rsprox.shared.property.enum
import net.rsprox.shared.property.group
import net.rsprox.shared.property.list
import net.rsprox.shared.property.regular.AnyProperty
import net.rsprox.shared.property.scriptVarType
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSet
import net.rsprox.transcriber.rs3.text.skill

internal fun Property.appendOsrsClientScriptArguments(
    types: CharArray,
    values: List<Any>,
    settings: SettingSet,
    formatters: PropertyFormatterCollection?,
) {
    if (types.isEmpty() || values.isEmpty()) return
    val collapse = settings[Setting.COLLAPSE_CLIENTSCRIPT_PARAMS]
    val quote = if (settings[Setting.PREFER_SINGLE_QUOTE_ON_STRINGS]) '\'' else '"'
    val arguments =
        values.mapIndexed { index, value ->
            when (value) {
                is IntArray ->
                    OsrsArgument(
                        "intarray",
                        null,
                        AnyProperty("", "int${value.contentToString()}", String::class.java),
                    )
                is Array<*> -> {
                    val joined = value.joinToString(prefix = "[", postfix = "]") { "$quote${it as String}$quote" }
                    OsrsArgument("stringarray", null, AnyProperty("", "string$joined", String::class.java))
                }
                else -> {
                    val type = clientScriptType(types.getOrNull(index), value)
                    val name = if (collapse) "" else "value"
                    OsrsArgument(type.fullName, type, createScriptVarType(name, type, value))
                }
            }
        }
    if (collapse) {
        val typesText = arguments.joinToString { it.typeName }
        val valuesText =
            arguments.joinToString(prefix = "[", postfix = "]") { argument ->
                val value = argument.value
                val formatter = formatters?.getTypedFormatter(value.javaClass)
                (formatter?.format(value) ?: value.value).toString()
            }
        if (typesText.length + valuesText.length <= OSRS_COMPACT_ARGUMENT_LIMIT) {
            any("types", "[$typesText]")
            any("values", valuesText)
        } else {
            list("types") { for (argument in arguments) argument.appendType(this, "") }
            list("values") { for (argument in arguments) child(argument.value) }
        }
        return
    }
    group("PARAMS") {
        for (argument in arguments) {
            group {
                argument.appendType(this, "type")
                child(argument.value)
            }
        }
    }
}

internal fun Property.appendRs3ClientScriptArguments(
    types: CharArray,
    values: List<Any>,
) {
    if (types.isEmpty() || values.isEmpty()) return
    any("types", String(types))
    group("PARAMS") {
        for ((index, value) in values.withIndex()) {
            group {
                val type = clientScriptType(types.getOrNull(index), value)
                enum("type", type)
                if (type == ScriptVarType.STAT && value is Int) {
                    skill("value", value)
                } else {
                    scriptVarType("value", type, value)
                }
            }
        }
    }
}

private val scriptTypesByChar = ScriptVarType.entries.groupBy(ScriptVarType::char)

private fun clientScriptType(
    char: Char?,
    value: Any,
): ScriptVarType {
    val fallback =
        when (value) {
            is String -> return ScriptVarType.STRING
            is Long -> ScriptVarType.LONG
            is Int -> ScriptVarType.INT
            else -> error("Unsupported clientscript parameter type: ${value.javaClass.name}")
        }
    return scriptTypesByChar[char]?.firstOrNull { it.baseVarType == fallback.baseVarType } ?: fallback
}

private class OsrsArgument(
    val typeName: String,
    private val type: ScriptVarType?,
    val value: ChildProperty<*>,
) {
    fun appendType(
        target: Property,
        name: String,
    ) {
        if (type == null) target.any("", typeName) else target.enum(name, type)
    }
}

private const val OSRS_COMPACT_ARGUMENT_LIMIT = 75
