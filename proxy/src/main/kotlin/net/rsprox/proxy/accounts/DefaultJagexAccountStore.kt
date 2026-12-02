package net.rsprox.proxy.accounts

import com.github.michaelbull.logging.InlineLogger
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import net.rsprox.shared.account.JagexAccount
import net.rsprox.shared.account.JagexAccount.CharacterLoadFailure
import net.rsprox.shared.account.JagexAccountStore
import net.rsprox.shared.account.JagexCharacter
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.HttpURLConnection.HTTP_UNAUTHORIZED
import java.nio.file.Path
import java.util.concurrent.Callable
import java.util.concurrent.ForkJoinPool

public class DefaultJagexAccountStore(
    path: Path,
) : JagexAccountStore {
    private val file = JagexAccountFile(path)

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
        if (loadedAllCharacters &&
            selected != null &&
            accounts.none { account -> account.characters.any { it.accountId == selected } }
        ) {
            logger.warn { "Selected character id $selected is invalid, resetting" }
            selectedCharacterId = null
        }
    }

    override fun add(account: JagexAccount) {
        val subject = requireNotNull(account.subject) { "Jagex ID token is missing its account ID." }
        if (account.sessionId == null) {
            account.sessionId =
                checkNotNull(requestSessionId(account.idToken)) { "Jagex did not return a game session." }
        }
        val characters =
            checkNotNull(fetchCharacters(checkNotNull(account.sessionId))) { "Unable to load Jagex characters." }
        account.updateCharacters(characters)
        synchronized(this) {
            val firstMatch = accounts.indexOfFirst { it.subject == subject }
            val updated =
                buildList {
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

    private fun write(
        accounts: List<JagexAccount>,
        selectedCharacterId: Int?,
    ) {
        file.write(
            buildString {
                for (account in accounts) {
                    append("account=,").append(account.idToken)
                    account.sessionId?.let { append(',').append(it) }
                    appendLine()
                }
                if (selectedCharacterId != null) appendLine("selectedCharacterId=$selectedCharacterId")
            },
        )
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
                throw JagexHttpException("Could not retrieve a Jagex session", response.code)
            }
            val body = response.body?.string() ?: return@use null
            gson.fromJson(body, CreateSessionResponse::class.java)?.sessionId?.takeIf(String::isNotBlank)
        }
    }

    private fun refreshCharacters(account: JagexAccount): Boolean {
        try {
            val sessionId =
                account.sessionId ?: checkNotNull(requestSessionId(account.idToken)) { "Jagex did not return a game session." }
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
            val characters = checkNotNull(fetchCharacters(sessionId)) { "Jagex did not return a character list." }
            account.updateCharacters(characters)
            return true
        } catch (e: JagexHttpException) {
            val failure =
                if (e.statusCode == HTTP_UNAUTHORIZED) CharacterLoadFailure.SIGN_IN_REQUIRED else CharacterLoadFailure.UNAVAILABLE
            account.failCharacterLoad(failure)
            logger.warn { e.message.orEmpty() }
            return false
        } catch (e: Exception) {
            account.failCharacterLoad(CharacterLoadFailure.UNAVAILABLE)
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
                throw JagexHttpException("Could not load Jagex characters", response.code)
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
            val contents = store.file.read()
            if (contents != null) {
                val accountList = mutableListOf<JagexAccount>()
                var selectedCharacterId: Int? = null
                for (line in contents.text.lineSequence()) {
                    if (line.startsWith("account=")) {
                        val parts = line.substringAfter("account=").split(",", limit = 3)
                        val idToken = parts[1]
                        val sessionId = parts.getOrNull(2)?.takeIf(String::isNotBlank)
                        accountList += JagexAccount(idToken, sessionId)
                    }
                    if (line.startsWith("selectedCharacterId=")) {
                        selectedCharacterId = line.substringAfter("selectedCharacterId=").toInt()
                    }
                }
                store.populate(accountList, selectedCharacterId)
                if (contents.legacy) store.write(store.accounts, selectedCharacterId)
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

    private class JagexHttpException(
        operation: String,
        val statusCode: Int,
    ) : IOException("$operation (HTTP $statusCode)")
}
