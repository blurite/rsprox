package net.rsprox.proxy.accounts

import com.github.michaelbull.logging.InlineLogger
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import net.rsprox.proxy.rsa.Rsa.useAtomicBufferedWriter
import net.rsprox.shared.account.JagexAccount
import net.rsprox.shared.account.JagexAccountStore
import net.rsprox.shared.account.JagexCharacter
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.nio.file.Path
import java.util.concurrent.Callable
import java.util.concurrent.ForkJoinPool
import kotlin.io.path.exists
import kotlin.io.path.useLines

public class DefaultJagexAccountStore(
    private val path: Path,
) : JagexAccountStore {
    @Volatile
    override var accounts: List<JagexAccount> = emptyList()
        private set

    @Volatile
    private var backingSelectedCharacterId: Int? = null
    override var selectedCharacterId: Int?
        get() = backingSelectedCharacterId
        @Synchronized
        set(value) {
            if (value == backingSelectedCharacterId) return
            write(accounts, value)
            backingSelectedCharacterId = value
        }

    private fun init() {
        val jobs =
            accounts.map {
                Callable { refreshCharacters(it) }
            }
        val loadedAllCharacters = ForkJoinPool.commonPool().invokeAll(jobs).all { it.get() }

        val selected = selectedCharacterId
        if (loadedAllCharacters && selected != null && accounts.none { account -> account.characters.any { it.accountId == selected } }) {
            logger.warn { "Selected character id $selected is invalid, resetting" }
            selectedCharacterId = null
        }
    }

    override fun add(account: JagexAccount) {
        val subject = requireNotNull(account.subject) { "Jagex ID token is missing its account ID." }
        if (account.sessionId == null) {
            account.sessionId = checkNotNull(requestSessionId(account.idToken)) { "Jagex did not return a game session." }
        }
        val characters = checkNotNull(fetchCharacters(checkNotNull(account.sessionId))) { "Unable to load Jagex characters." }
        account.updateCharacters(characters)
        synchronized(this) {
            val firstMatch = accounts.indexOfFirst { it.subject == subject }
            val updated = buildList {
                for ((index, existing) in accounts.withIndex()) {
                    if (index == firstMatch) {
                        add(account)
                    } else if (existing.subject != subject) {
                        add(existing)
                    }
                }
                if (firstMatch == -1) add(account)
            }
            write(updated, selectedCharacterId)
            accounts = updated
        }
    }

    @Synchronized
    override fun delete(account: JagexAccount) {
        check(accounts.contains(account)) { "Account not found" }
        val updated = accounts - account
        write(updated, selectedCharacterId)
        accounts = updated
    }

    @Synchronized
    override fun populate(
        accounts: List<JagexAccount>,
        selectedCharacterId: Int?,
    ) {
        this.accounts = this.accounts + accounts
        this.backingSelectedCharacterId = selectedCharacterId
    }

    private fun write(accounts: List<JagexAccount>, selectedCharacterId: Int?) {
        path.toAbsolutePath().useAtomicBufferedWriter { writer ->
            for (account in accounts) {
                writer.append("account=,").append(account.idToken)
                account.sessionId?.let { writer.append(',').append(it) }
                writer.newLine()
            }
            if (selectedCharacterId != null) {
                writer.append("selectedCharacterId=").append(selectedCharacterId.toString())
                writer.newLine()
            }
        }
    }

    private fun requestSessionId(idToken: String): String? {
        val request =
            Request
                .Builder()
                .url("$AUTH_GAME_SESSION_BASE/sessions")
                .post(gson.toJson(CreateSessionRequest(idToken)).toRequestBody(jsonMediaType))
                .build()
        return httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                logger.error { "Failed to retrieve session id (HTTP ${response.code})" }
                return@use null
            }
            val body = response.body?.string() ?: return@use null
            gson.fromJson(body, CreateSessionResponse::class.java)?.sessionId?.takeIf(String::isNotBlank)
        }
    }

    private fun refreshCharacters(account: JagexAccount): Boolean {
        try {
            val sessionId = account.sessionId ?: requestSessionId(account.idToken) ?: return false
            if (account.sessionId == null) {
                synchronized(this) {
                    account.sessionId = sessionId
                    try {
                        write(accounts, selectedCharacterId)
                    } catch (failure: Exception) {
                        account.sessionId = null
                        throw failure
                    }
                }
            }
            val characters = fetchCharacters(sessionId) ?: return false
            account.updateCharacters(characters)
            return true
        } catch (e: Exception) {
            logger.error(e) {
                "Unable to load characters for a Jagex account."
            }
            return false
        }
    }

    private fun fetchCharacters(sessionId: String): List<JagexCharacter>? {
        val request =
            Request
                .Builder()
                .url("$AUTH_GAME_SESSION_BASE/accounts")
                .header("Authorization", "Bearer $sessionId")
                .header("Content-Type", "application/json")
                .get()
                .build()
        return httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                logger.error { "Failed to retrieve Jagex characters (HTTP ${response.code})" }
                return@use null
            }
            val body = response.body?.string() ?: return@use null
            gson.fromJson<List<JagexCharacter>>(body, object : TypeToken<List<JagexCharacter>>() {}.type)
        }
    }

    public companion object {
        private const val AUTH_GAME_SESSION_BASE = "https://auth.jagex.com/game-session/v1"
        private val logger = InlineLogger()
        private val gson = Gson()
        private val httpClient = OkHttpClient()
        private val jsonMediaType = "application/json".toMediaType()

        public fun load(path: Path): DefaultJagexAccountStore {
            val store = DefaultJagexAccountStore(path)
            if (path.exists()) {
                val accountList = mutableListOf<JagexAccount>()
                var selectedCharacterId: Int? = null
                var hasStoredCodes = false
                path.useLines { lines ->
                    for (line in lines) {
                        if (line.startsWith("account=")) {
                            val parts = line.substringAfter("account=").split(",", limit = 3)
                            if (parts[0].isNotEmpty()) hasStoredCodes = true
                            val idToken = parts[1]
                            val sessionId = parts.getOrNull(2)?.takeIf(String::isNotBlank)
                            accountList += JagexAccount(idToken, sessionId)
                        }
                        if (line.startsWith("selectedCharacterId=")) {
                            selectedCharacterId = line.substringAfter("selectedCharacterId=").toInt()
                        }
                    }
                }
                store.populate(accountList, selectedCharacterId)
                if (hasStoredCodes) store.write(store.accounts, selectedCharacterId)
            }
            store.init()
            return store
        }
    }

    private data class CreateSessionRequest(
        val idToken: String,
    )

    private data class CreateSessionResponse(
        val sessionId: String?,
    )
}
