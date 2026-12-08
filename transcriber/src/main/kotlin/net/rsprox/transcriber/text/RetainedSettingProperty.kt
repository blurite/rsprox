package net.rsprox.transcriber.text

import net.rsprox.shared.property.ChildProperty
import net.rsprox.shared.property.Property
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSet

/** Keeps the field variants that can be chosen without consulting the session again. */
internal class RetainedSettingProperty(
    private val setting: Setting,
    enabled: ChildProperty<*>,
    disabled: ChildProperty<*>? = null,
    private val additionalSetting: Setting? = null,
) : ChildProperty<Unit> {
    override val propertyName: String = enabled.propertyName
    override val type: Class<Unit> = Unit::class.java
    override val value: Unit = Unit
    override val children: MutableList<ChildProperty<*>> =
        mutableListOf(enabled).apply { if (disabled != null) add(disabled) }

    fun visibleProperty(settings: SettingSet): ChildProperty<*>? {
        val enabled = settings[setting] && (additionalSetting == null || settings[additionalSetting])
        return children.getOrNull(if (enabled) 0 else 1)
    }
}

internal inline fun Property.appendWhenSettingEnabled(
    setting: Setting,
    settings: SettingSet,
    retaining: Boolean,
    build: Property.() -> ChildProperty<*>,
) {
    if (!retaining) {
        if (settings[setting]) build()
        return
    }
    val property = build()
    children[children.lastIndex] = RetainedSettingProperty(setting, property)
}
