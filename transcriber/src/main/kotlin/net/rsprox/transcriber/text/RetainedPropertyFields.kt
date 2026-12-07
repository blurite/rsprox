package net.rsprox.transcriber.text

import net.rsprox.shared.filters.PropertyFilterSet
import net.rsprox.shared.property.ChildProperty
import net.rsprox.shared.property.NamedEnum
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.filtered.FilteredAnyProperty
import net.rsprox.shared.property.filtered.FilteredNamedEnumProperty
import net.rsprox.shared.property.filtered.FilteredScriptVarTypeProperty
import net.rsprox.shared.property.formatted.FormattedIntProperty
import net.rsprox.shared.property.formatted.FormattedLongProperty
import net.rsprox.shared.property.regular.AnyProperty
import net.rsprox.shared.property.regular.DecimalCoordGridProperty
import net.rsprox.shared.property.regular.EnumProperty
import net.rsprox.shared.property.regular.GroupProperty
import net.rsprox.shared.property.regular.IdentifiedMultinpcProperty
import net.rsprox.shared.property.regular.IdentifiedNpcProperty
import net.rsprox.shared.property.regular.IdentifiedPlayerProperty
import net.rsprox.shared.property.regular.IdentifiedWorldEntityProperty
import net.rsprox.shared.property.regular.ListProperty
import net.rsprox.shared.property.regular.NamedEnumProperty
import net.rsprox.shared.property.regular.Rs3GamevalProperty
import net.rsprox.shared.property.regular.ScriptProperty
import net.rsprox.shared.property.regular.ScriptVarTypeProperty
import net.rsprox.shared.property.regular.ShortNpcProperty
import net.rsprox.shared.property.regular.ShortPlayerProperty
import net.rsprox.shared.property.regular.UnidentifiedNpcProperty
import net.rsprox.shared.property.regular.UnidentifiedPlayerProperty
import net.rsprox.shared.property.regular.UnidentifiedWorldEntityProperty
import net.rsprox.shared.property.regular.VarNpcProperty
import net.rsprox.shared.property.regular.VarObjProperty
import net.rsprox.shared.property.regular.VarbitProperty
import net.rsprox.shared.property.regular.VarcProperty
import net.rsprox.shared.property.regular.VarpProperty
import net.rsprox.shared.property.regular.ZoneCoordProperty
import java.text.NumberFormat
import java.util.IdentityHashMap

/** Owns the typed properties from a capture. Each view receives its own mutable property tree. */
internal class RetainedPropertyFields(
    rules: Map<ChildProperty<*>, (PropertyFilterSet) -> Boolean> = emptyMap(),
    build: Property.() -> Unit,
) {
    private val rules = if (rules.isEmpty()) emptyMap() else IdentityHashMap(rules)
    private val fields =
        object : Property {
            override val children: MutableList<ChildProperty<*>> = mutableListOf()
        }.apply(build).children.toList()

    fun writeTo(
        target: Property,
        recordOrigin: TranscriptOriginRecorder? = null,
    ) {
        for (field in fields) {
            field.copyTree(null, emptyMap(), recordOrigin)?.let(target::child)
        }
    }

    fun visibleFields(
        filters: PropertyFilterSet?,
        recordOrigin: TranscriptOriginRecorder?,
    ): List<ChildProperty<*>> {
        return fields.mapNotNull { it.copyTree(filters, rules, recordOrigin) }
    }

    fun historyWeight(): Long {
        return fields.sumOf { it.historyWeight() }
    }
}

private fun ChildProperty<*>.historyWeight(): Long {
    val valueWeight =
        when (val value = value) {
            is String -> value.length.toLong() / 64
            is Collection<*> -> value.size.toLong()
            else -> 0L
        }
    return 1L + valueWeight + children.sumOf { it.historyWeight() }
}

private fun ChildProperty<*>.copyTree(
    filters: PropertyFilterSet?,
    rules: Map<ChildProperty<*>, (PropertyFilterSet) -> Boolean>,
    recordOrigin: TranscriptOriginRecorder?,
): ChildProperty<*>? {
    if (filters != null && rules[this]?.invoke(filters) == false) return null
    val visible =
        copyVisibleChildren(children.mapNotNullTo(mutableListOf()) { it.copyTree(filters, rules, recordOrigin) })
    if (this is GroupProperty || this is ListProperty || children.isNotEmpty()) recordOrigin?.invoke(visible, this)
    return visible
}

private fun ChildProperty<*>.copyVisibleChildren(copiedChildren: MutableList<ChildProperty<*>>): ChildProperty<*> {
    return when (this) {
        is GroupProperty -> GroupProperty(propertyName, children = copiedChildren)
        is ListProperty -> ListProperty(propertyName, children = copiedChildren)
        is FilteredAnyProperty<*> -> copyFilteredAny(copiedChildren)
        is FilteredNamedEnumProperty<*> -> copyFilteredEnum(copiedChildren)
        is FilteredScriptVarTypeProperty<*> -> copyFilteredScriptVar(copiedChildren)
        is ScriptVarTypeProperty<*> -> copyScriptVar(copiedChildren)
        is NamedEnumProperty<*> -> copyNamedEnum(copiedChildren)
        is EnumProperty<*> -> copyEnum(copiedChildren)
        is AnyProperty<*> -> copyAny(copiedChildren)
        is FormattedIntProperty ->
            FormattedIntProperty(
                propertyName,
                value,
                format.clone() as NumberFormat,
                copiedChildren,
                type,
            )
        is FormattedLongProperty ->
            FormattedLongProperty(
                propertyName,
                value,
                format.clone() as NumberFormat,
                copiedChildren,
                type,
            )
        is DecimalCoordGridProperty ->
            DecimalCoordGridProperty(
                propertyName,
                decimalCoordGrid,
                value,
                copiedChildren,
                type,
            )
        is ZoneCoordProperty -> ZoneCoordProperty(propertyName, level, zoneX, zoneZ, value, copiedChildren, type)
        is ScriptProperty -> ScriptProperty(propertyName, value, copiedChildren, type)
        is VarpProperty -> VarpProperty(propertyName, value, copiedChildren, type)
        is VarbitProperty -> VarbitProperty(propertyName, value, copiedChildren, type)
        is VarcProperty -> VarcProperty(propertyName, value, copiedChildren, type)
        is VarNpcProperty -> VarNpcProperty(propertyName, value, copiedChildren, type)
        is VarObjProperty -> VarObjProperty(propertyName, value, copiedChildren, type)
        is Rs3GamevalProperty ->
            Rs3GamevalProperty(
                propertyName,
                gameval,
                value,
            ).apply { children.addAll(copiedChildren) }
        is ShortNpcProperty -> ShortNpcProperty(propertyName, index, id, value, copiedChildren, type)
        is ShortPlayerProperty -> ShortPlayerProperty(propertyName, index, null, value, copiedChildren, type)
        is UnidentifiedNpcProperty -> UnidentifiedNpcProperty(propertyName, index, value, copiedChildren, type)
        is UnidentifiedPlayerProperty -> UnidentifiedPlayerProperty(propertyName, index, value, copiedChildren, type)
        is UnidentifiedWorldEntityProperty ->
            UnidentifiedWorldEntityProperty(
                propertyName,
                index,
                value,
                copiedChildren,
                type,
            )
        is IdentifiedNpcProperty ->
            IdentifiedNpcProperty(propertyName, index, id, npcName, level, x, z, angle).apply {
                children.addAll(copiedChildren)
            }
        is IdentifiedMultinpcProperty ->
            IdentifiedMultinpcProperty(propertyName, index, baseId, multinpcId, npcName, level, x, z, angle).apply {
                children.addAll(copiedChildren)
            }
        is IdentifiedPlayerProperty ->
            IdentifiedPlayerProperty(propertyName, index, playerName, level, x, z).apply {
                children.addAll(copiedChildren)
            }
        is IdentifiedWorldEntityProperty ->
            IdentifiedWorldEntityProperty(
                propertyName,
                index,
                id,
                level,
                x,
                z,
                sizeX,
                sizeZ,
                fineX,
                fineZ,
                centerFineOffsetX,
                centerFineOffsetZ,
            ).apply { children.addAll(copiedChildren) }
        else -> error("Unsupported retained property: ${javaClass.simpleName}")
    }
}

private fun <T> AnyProperty<T>.copyAny(children: MutableList<ChildProperty<*>>): AnyProperty<T> {
    return AnyProperty(propertyName, value, type, children)
}

private fun <T> FilteredAnyProperty<T>.copyFilteredAny(
    children: MutableList<ChildProperty<*>>,
): FilteredAnyProperty<T> {
    return FilteredAnyProperty(propertyName, value, type, filterValue, children)
}

private fun <T> FilteredNamedEnumProperty<T>.copyFilteredEnum(
    children: MutableList<ChildProperty<*>>,
): FilteredNamedEnumProperty<T>
    where T : Enum<T>, T : NamedEnum {
    return FilteredNamedEnumProperty(propertyName, value, filterValue, type, children)
}

private fun <T> NamedEnumProperty<T>.copyNamedEnum(
    children: MutableList<ChildProperty<*>>,
): NamedEnumProperty<T>
    where T : Enum<T>, T : NamedEnum {
    return NamedEnumProperty(propertyName, value, type, children)
}

private fun <T : Enum<T>> EnumProperty<T>.copyEnum(children: MutableList<ChildProperty<*>>): EnumProperty<T> {
    return EnumProperty(propertyName, value, type, children)
}

private fun <T> ScriptVarTypeProperty<T>.copyScriptVar(
    children: MutableList<ChildProperty<*>>,
): ScriptVarTypeProperty<T> {
    return ScriptVarTypeProperty(type, scriptVarType, propertyName, value, children)
}

private fun <T> FilteredScriptVarTypeProperty<T>.copyFilteredScriptVar(
    children: MutableList<ChildProperty<*>>,
): FilteredScriptVarTypeProperty<T> {
    return FilteredScriptVarTypeProperty(type, scriptVarType, propertyName, value, filterValue, children)
}
