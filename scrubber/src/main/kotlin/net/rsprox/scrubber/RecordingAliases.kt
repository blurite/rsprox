package net.rsprox.scrubber

import java.nio.ByteBuffer
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

internal class RecordingAliases {
    private val key = createKey()
    private val localNames = mutableSetOf<Long>()
    private val uniqueSlots = mutableMapOf<Long, Int>()
    private val knownPlayers = mutableSetOf<Long>()
    private val nameLengths = mutableSetOf<Int>()
    private val fallbackAliases = mutableMapOf<Long, String>()
    private val clanAliases = mutableMapOf<Long, Int>()
    private val friendChatAliases = mutableMapOf<Long, Int>()
    private val shuffledWordPairs by lazy {
        WORD_PAIRS.toMutableList().also { names ->
            names.shuffle(random)
        }
    }
    private var longestName = 0
    private var collectingNames = true

    fun player(name: String): String {
        if (name.isEmpty()) {
            return name
        }
        val fingerprint = registerPlayer(name)
        if (collectingNames) {
            return name
        }
        return playerAlias(fingerprint)
    }

    fun playerMentions(text: String): String {
        return replacePlayerMentions(text, longestName) { candidate ->
            if (candidate.length !in nameLengths) {
                return@replacePlayerMentions null
            }
            val fingerprint = fingerprint(key, PLAYER, normalise(candidate))
            if (fingerprint in knownPlayers) {
                playerAlias(fingerprint)
            } else {
                null
            }
        }
    }

    private fun registerPlayer(name: String): Long {
        val normalised = normalise(name)
        val fingerprint = fingerprint(key, PLAYER, normalised)
        knownPlayers.add(fingerprint)
        nameLengths.add(normalised.length)
        longestName = maxOf(longestName, normalised.length)
        return fingerprint
    }

    private fun playerAlias(fingerprint: Long): String {
        if (fingerprint in localNames) {
            return LOCAL_PLAYER_NAME
        }
        val slot = uniqueSlots[fingerprint]
        return if (slot != null) {
            "Player-$slot"
        } else {
            fallbackAliases.getOrPut(fingerprint) {
                nextFallbackAlias()
            }
        }
    }

    private fun nextFallbackAlias(): String {
        val index = fallbackAliases.size
        val words = shuffledWordPairs[index % shuffledWordPairs.size]
        val reuse = index / shuffledWordPairs.size
        // Every pair is used once before a suffix is needed. The suffix keeps subsequent uses distinct.
        return if (reuse == 0) {
            words
        } else {
            words + reuse.toString(36)
        }
    }

    fun clan(name: String): String {
        return channelAlias(name, CLAN, clanAliases, "Clan ")
    }

    fun friendChat(name: String): String {
        // Base37 decodes the separator as a nonbreaking space.
        return channelAlias(name, FRIEND_CHAT, friendChatAliases, "Chat\u00a0")
    }

    private fun channelAlias(
        name: String,
        domain: Byte,
        aliases: MutableMap<Long, Int>,
        prefix: String,
    ): String {
        if (name.isEmpty() || collectingNames) {
            return name
        }
        val fingerprint = fingerprint(key, domain, normalise(name))
        val number =
            aliases.getOrPut(fingerprint) {
                aliases.size + 1
            }
        return "$prefix$number"
    }

    fun clanId(value: Long): Long {
        return identifier(CLAN_ID, value)
    }

    fun memberId(value: Long): Long {
        return identifier(MEMBER_ID, value)
    }

    private fun identifier(
        domain: Byte,
        value: Long,
    ): Long {
        if (value == -1L || value == 0L) {
            return value
        }
        // Clan delta encoders reserve a leading 0xff byte for absent hashes.
        return (fingerprint(key, domain, value.toString()) and Long.MAX_VALUE).coerceAtLeast(1L)
    }

    private val namesBySlot = mutableMapOf<Int, Long>()
    private val slotsByName = mutableMapOf<Long, Int>()
    private val reusedSlots = mutableSetOf<Int>()
    private val groupAliases = mutableMapOf<Long, Int>()

    fun observePlayer(
        index: Int,
        name: String,
        localPlayerIndex: Int,
    ) {
        if (name.isEmpty()) {
            return
        }
        val fingerprint = registerPlayer(name)
        if (index == localPlayerIndex) {
            localNames.add(fingerprint)
            return
        }
        val oldName = namesBySlot.putIfAbsent(index, fingerprint)
        if (oldName != null && oldName != fingerprint) {
            reusedSlots.add(index)
        }
        val oldSlot = slotsByName.putIfAbsent(fingerprint, index)
        if (oldSlot != null && oldSlot != index) {
            slotsByName[fingerprint] = AMBIGUOUS
        }
    }

    fun finishCollecting() {
        for ((fingerprint, slot) in slotsByName) {
            if (slot != AMBIGUOUS && slot !in reusedSlots) {
                uniqueSlots[fingerprint] = slot
            }
        }
        namesBySlot.clear()
        slotsByName.clear()
        reusedSlots.clear()
        collectingNames = false
    }

    fun group(name: String): String {
        return channelAlias(name, GROUP, groupAliases, "Group ")
    }

    fun groupId(value: Long): Long {
        return identifier(GROUP, value)
    }

    companion object {
        const val LOCAL_PLAYER_NAME = "PlayerName"
        private const val PLAYER: Byte = 1
        private const val FRIEND_CHAT: Byte = 2
        private const val CLAN: Byte = 3
        private const val CLAN_ID: Byte = 4
        private const val MEMBER_ID: Byte = 5
        private const val GROUP: Byte = 6
        private const val AMBIGUOUS = -1

        private val random = SecureRandom()
        private val WORD_PAIRS =
            buildList {
                val prefixes = readAliasWords("alias-prefixes.txt")
                val animals = readAliasWords("alias-animals.txt")
                for (prefix in prefixes) {
                    for (animal in animals) {
                        add(prefix + animal)
                    }
                }
            }

        private fun readAliasWords(resource: String): List<String> {
            val stream =
                checkNotNull(RecordingAliases::class.java.getResourceAsStream(resource)) {
                    "Missing scrubber alias resource: $resource"
                }
            val words = stream.bufferedReader(Charsets.UTF_8).use { it.readLines().filter(String::isNotBlank) }
            check(words.isNotEmpty()) { "Empty scrubber alias resource: $resource" }
            return words
        }

        private fun createKey(): Mac {
            val secret = ByteArray(32).also(random::nextBytes)
            val key = Mac.getInstance("HmacSHA256")
            key.init(SecretKeySpec(secret, key.algorithm))
            secret.fill(0)
            return key
        }

        private fun fingerprint(
            key: Mac,
            domain: Byte,
            value: String,
        ): Long {
            key.update(domain)
            return ByteBuffer.wrap(key.doFinal(value.toByteArray(Charsets.UTF_8))).long
        }

        private fun normalise(name: String): String {
            return name
                .replace('_', ' ')
                .replace('-', ' ')
                .replace('\u00a0', ' ')
                .trim()
                .lowercase(Locale.ROOT)
        }
    }
}
