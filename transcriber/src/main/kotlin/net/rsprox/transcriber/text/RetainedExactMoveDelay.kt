package net.rsprox.transcriber.text

import net.rsprox.shared.ScriptVarType
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.regular.ScriptVarTypeProperty
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSet

internal class RetainedExactMoveDelay(
    name: String,
    delay: Int,
    private val firstDelay: Int? = null,
) : ScriptVarTypeProperty<Int>(Int::class.java, ScriptVarType.INT, name, delay) {
    fun visibleProperty(subtractFirstDelay: Boolean): ScriptVarTypeProperty<Int> {
        if (!subtractFirstDelay) return ScriptVarTypeProperty(type, scriptVarType, propertyName, value)
        return if (firstDelay == null) {
            ScriptVarTypeProperty(type, scriptVarType, "delay", value)
        } else {
            ScriptVarTypeProperty(type, scriptVarType, "duration", value - firstDelay)
        }
    }
}

internal fun Property.appendExactMoveDelays(
    firstDelay: Int,
    secondDelay: Int,
    settings: SettingSet,
    retaining: Boolean,
    betweenDelays: Property.() -> Unit,
) {
    val subtract = !retaining && settings[Setting.EXACTMOVE_SUBTRACT_FIRST_DELAY]

    fun append(delay: RetainedExactMoveDelay) {
        child(if (retaining) delay else delay.visibleProperty(subtract))
    }
    append(RetainedExactMoveDelay("delay1", firstDelay))
    betweenDelays()
    append(RetainedExactMoveDelay("delay2", secondDelay, firstDelay))
}
