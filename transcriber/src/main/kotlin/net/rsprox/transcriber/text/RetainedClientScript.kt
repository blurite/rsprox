package net.rsprox.transcriber.text

import net.rsprox.protocol.game.outgoing.model.misc.player.RunClientScript
import net.rsprox.shared.property.PropertyFormatterCollection
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.property.regular.GroupProperty
import net.rsprox.shared.property.regular.ListProperty
import net.rsprox.shared.property.script
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSet

internal class RetainedClientScript(
    override val protocol: String,
    message: RunClientScript,
    inferredTypes: CharArray,
    private val isRs3: Boolean,
) : RetainedServerPacket {
    private val id = message.id
    private val wireTypes = message.types.copyOf()
    private val inferredTypes = if (wireTypes.contentEquals(inferredTypes)) wireTypes else inferredTypes.copyOf()
    private val values =
        message.values.map {
            when (it) {
                is IntArray -> it.copyOf()
                is Array<*> -> it.copyOf()
                else -> it
            }
        }
    private val argumentOrigins = Array(values.size) { Any() }

    fun visibleRow(
        settings: SettingSet,
        formatters: PropertyFormatterCollection?,
        recordOrigin: TranscriptOriginRecorder?,
    ): RootProperty {
        val types = if (settings[Setting.INFER_CLIENTSCRIPT_TYPES]) inferredTypes else wireTypes
        val row =
            transcriptRoot(protocol) {
                script("id", id)
                if (isRs3) {
                    appendRs3ClientScriptArguments(types, values)
                } else {
                    appendOsrsClientScriptArguments(types, values, settings, formatters)
                }
            }
        if (recordOrigin != null) {
            recordOrigin(row, this)
            for (child in row.children) {
                when (child) {
                    is GroupProperty -> {
                        recordOrigin(child, values)
                        for ((index, argument) in child.children.withIndex()) {
                            recordOrigin(
                                argument,
                                argumentOrigins[index],
                            )
                        }
                    }
                    is ListProperty -> recordOrigin(child, if (child.propertyName == "types") wireTypes else values)
                }
            }
        }
        return row
    }

    fun historyWeight(): Long {
        return 2L +
            values.sumOf { value ->
                3L +
                    when (value) {
                        is String -> value.length.toLong() / 64
                        is IntArray -> value.size.toLong()
                        is Array<*> -> value.sumOf { 1L + (it as String).length.toLong() / 64 }
                        else -> 0L
                    }
            }
    }
}
