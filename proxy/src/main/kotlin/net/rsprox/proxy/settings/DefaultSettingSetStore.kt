package net.rsprox.proxy.settings

import net.rsprox.shared.settings.SettingSet
import net.rsprox.shared.settings.SettingSetStore
import java.nio.file.Path

public class DefaultSettingSetStore(
    private val rootPath: Path,
    private val filterSets: MutableList<SettingSet> = mutableListOf(),
) : SettingSetStore {
    @Volatile
    private var activeSet = findActiveSet()

    @get:Synchronized
    override val size: Int
        get() = filterSets.size

    @Synchronized
    override fun create(name: String): SettingSet {
        try {
            for (filter in filterSets) {
                if (filter is DefaultSettingSet) {
                    filter.setActive(false)
                }
            }
            return DefaultSettingSet.create(rootPath, name).also { filterSets += it }
        } finally {
            activeSet = findActiveSet()
        }
    }

    @Synchronized
    override fun delete(index: Int): SettingSet? {
        if (index == 0) throw IllegalArgumentException("Element at index 0 cannot be deleted.")
        val element = filterSets.getOrNull(index) ?: return null
        element.deleteBackingFile()
        filterSets.removeAt(index)
        activeSet = findActiveSet()
        return element
    }

    @Synchronized
    override fun get(index: Int): SettingSet? {
        return filterSets.getOrNull(index)
    }

    override fun getActive(): SettingSet = activeSet ?: throw NoSuchElementException("List is empty.")

    @Synchronized
    override fun setActive(index: Int) {
        val selected = filterSets.getOrNull(index)
        try {
            for (filter in filterSets) {
                if (filter is DefaultSettingSet && filter !== selected) {
                    filter.setActive(false)
                }
            }
            (selected as? DefaultSettingSet)?.setActive(true)
        } finally {
            activeSet = findActiveSet()
        }
    }

    private fun findActiveSet(): SettingSet? =
        filterSets.firstOrNull { it is DefaultSettingSet && it.isActive() } ?: filterSets.firstOrNull()

    public companion object {
        public fun load(path: Path): SettingSetStore {
            val list: MutableList<SettingSet> = mutableListOf()
            val results = path.toFile().walkTopDown()
            for (file in results) {
                if (!file.isFile) continue
                val set =
                    try {
                        DefaultSettingSet.load(file.toPath())
                    } catch (e: Exception) {
                        continue
                    }
                list += set
            }
            if (list.isEmpty()) {
                list += DefaultSettingSet.create(path, "Settings")
            }
            return DefaultSettingSetStore(path, list)
        }
    }
}
