package net.rsprox.gui.updates

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import net.rsprox.gui.App
import java.security.MessageDigest
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.prefs.Preferences

/** Curated notes shipped with this build; no network access or Git installation is needed. */
internal object UpdateHistory {
    private val contents: ByteArray by lazy {
        checkNotNull(javaClass.getResourceAsStream("/net/rsprox/gui/updates/history.json")) {
            "The packaged update history is missing."
        }.use { it.readAllBytes() }
    }
    private val revision: String by lazy {
        val normalized = contents.toString(Charsets.UTF_8).replace("\r\n", "\n").toByteArray(Charsets.UTF_8)
        MessageDigest.getInstance("SHA-256").digest(normalized).joinToString("") { "%02x".format(it) }
    }
    private val preferences: Preferences by lazy {
        Preferences.userNodeForPackage(App::class.java).node("updateHistory")
    }

    val entries: List<UpdateEntry> by lazy {
        val notes =
            contents.inputStream().use { jacksonObjectMapper().readValue<List<UpdateEntry>>(it) }
        require(notes.isNotEmpty()) { "The update history is empty." }
        require(notes.map { it.date }.distinct().size == notes.size) { "Update dates must be unique." }
        notes.sortedByDescending { it.day }
    }

    fun hasUnreadUpdates(): Boolean = preferences.get("lastReadRevision", "") != revision

    fun readEntryRevisions(): Map<String, String>? {
        val saved = preferences.node("entries")
        val dates = saved.keys()
        if (dates.isNotEmpty()) return dates.associateWith { saved.get(it, "") }
        // Migrate read markers written before individual entries were tracked.
        return if (!hasUnreadUpdates()) entries.associate { it.date to it.revision } else null
    }

    fun markRead() {
        val saved = preferences.node("entries")
        saved.clear()
        entries.forEach { saved.put(it.date, it.revision) }
        preferences.put("lastReadRevision", revision)
        preferences.flush()
    }
}

internal data class UpdateEntry(
    val date: String,
    val title: String,
    val added: List<String> = emptyList(),
    val improved: List<String> = emptyList(),
    val fixed: List<String> = emptyList(),
) {
    val day: LocalDate = LocalDate.parse(date)
    val formattedDate: String = day.format(DATE_FORMAT)
    val revision: String by lazy {
        MessageDigest.getInstance("SHA-256").digest(toString().toByteArray(Charsets.UTF_8)).joinToString("") {
            "%02x".format(it)
        }
    }

    init {
        require(title.isNotBlank()) { "Update titles must not be blank." }
        require((added + improved + fixed).let { it.isNotEmpty() && it.none(String::isBlank) }) {
            "Updates must contain nonblank notes."
        }
    }

    private companion object {
        val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM uuuu", Locale.ENGLISH)
    }
}
