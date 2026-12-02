package net.rsprox.proxy.filters

import net.rsprox.shared.filters.PropertyFilterSet
import net.rsprox.shared.filters.PropertyFilterSetStore
import java.nio.file.Path

public class DefaultPropertyFilterSetStore(
    private val rootPath: Path,
    private val filterSets: MutableList<PropertyFilterSet> = mutableListOf(),
) : PropertyFilterSetStore {
    @Volatile
    private var activeSet = findActiveSet()

    @get:Synchronized
    override val size: Int
        get() = filterSets.size

    @Synchronized
    override fun create(name: String): PropertyFilterSet {
        try {
            for (filter in filterSets) {
                if (filter is DefaultPropertyFilterSet) {
                    filter.setActive(false)
                }
            }
            return DefaultPropertyFilterSet.create(rootPath, name).also { filterSets += it }
        } finally {
            activeSet = findActiveSet()
        }
    }

    @Synchronized
    override fun delete(index: Int): PropertyFilterSet? {
        if (index == 0) throw IllegalArgumentException("Element at index 0 cannot be deleted.")
        val element = filterSets.getOrNull(index) ?: return null
        element.deleteBackingFile()
        filterSets.removeAt(index)
        activeSet = findActiveSet()
        return element
    }

    @Synchronized
    override fun get(index: Int): PropertyFilterSet? {
        return filterSets.getOrNull(index)
    }

    override fun getActive(): PropertyFilterSet = activeSet ?: throw NoSuchElementException("List is empty.")

    @Synchronized
    override fun setActive(index: Int) {
        val selected = filterSets.getOrNull(index)
        try {
            for (filter in filterSets) {
                if (filter is DefaultPropertyFilterSet && filter !== selected) {
                    filter.setActive(false)
                }
            }
            (selected as? DefaultPropertyFilterSet)?.setActive(true)
        } finally {
            activeSet = findActiveSet()
        }
    }

    private fun findActiveSet(): PropertyFilterSet? =
        filterSets.firstOrNull { it is DefaultPropertyFilterSet && it.isActive() } ?: filterSets.firstOrNull()

    public companion object {
        public fun load(path: Path): PropertyFilterSetStore {
            val list: MutableList<PropertyFilterSet> = mutableListOf(UnmodifiablePropertyFilterSet())
            val results = path.toFile().walkTopDown()
            for (file in results) {
                if (!file.isFile) continue
                val set =
                    try {
                        DefaultPropertyFilterSet.load(file.toPath())
                    } catch (e: Exception) {
                        continue
                    }
                list += set
            }
            return DefaultPropertyFilterSetStore(path, list)
        }
    }
}
