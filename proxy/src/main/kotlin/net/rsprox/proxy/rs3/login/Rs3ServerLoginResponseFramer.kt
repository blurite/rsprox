package net.rsprox.proxy.rs3.login

import java.nio.charset.Charset

public class Rs3ServerLoginResponseFramer : Rs3LoginSuccessFramer(world = false) {
    public val displayName: String?
        get() = loginData?.let { lobbyDisplayName(it, initialCipherDraws) }
}

internal fun lobbyDisplayName(
    data: ByteArray,
    authTokenBytes: Int = 0,
): String? {
    // Lobby login success contains an auth flag/token, 47 account bytes, then a gjstr2 name.
    val marker = 1 + authTokenBytes + 47
    val identityStart = data.size - 16
    if (marker >= identityStart || data[marker] != 0.toByte()) return null
    val start = marker + 1
    val end = (start until identityStart).firstOrNull { data[it] == 0.toByte() } ?: return null
    return String(data, start, end - start, Charset.forName("windows-1252")).replace("\uFFFD", "")
}
