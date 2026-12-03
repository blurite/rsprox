package net.rsprox.patch.osrs

import net.rsprox.patch.native.NativeHostPolicy
import net.rsprox.patch.native.NativePatchChange
import net.rsprox.patch.native.NativePatchPlan
import net.rsprox.patch.native.NativePatchedClient
import net.rsprox.patch.native.NativePlatform
import net.rsprox.patch.native.NativeVarpCount

public typealias OsrsPlatform = NativePlatform
public typealias OsrsHostPolicy = NativeHostPolicy
public typealias OsrsVarpCount = NativeVarpCount
public typealias OsrsPatchChange = NativePatchChange
public typealias OsrsPatchedClient = NativePatchedClient

public data class OsrsPatchOptions(
    public val javConfigUrl: String? = null,
    public val worldListUrl: String? = null,
    public val rsaModulus: String? = null,
    public val gamePort: Int? = null,
    public val hostPolicy: OsrsHostPolicy = OsrsHostPolicy.ORIGINAL,
    public val varpCount: OsrsVarpCount? = null,
    public val siteDomain: String? = null,
    public val clientName: String? = null,
    public val customHostDomain: String? = null,
) {
    init {
        require(gamePort == null || gamePort in 1..65535) { "Invalid OSRS game port: $gamePort" }
        require(customHostDomain == null || hostPolicy == OsrsHostPolicy.ANY) {
            "An OSRS custom host domain requires the custom host policy"
        }
    }
}

public object OsrsPatcher {
    public fun patch(
        source: ByteArray,
        options: OsrsPatchOptions,
    ): OsrsPatchedClient {
        val plan = NativePatchPlan(source)
        val executable = plan.executable
        options.javConfigUrl?.let {
            require(it.isNotBlank()) { "OSRS javconfig URL must not be blank" }
            plan.replaceString("javconfig", javConfigUrls, it)
        }
        options.worldListUrl?.let {
            require(it.isNotBlank()) { "OSRS world list URL must not be blank" }
            plan.replaceString("world list", worldListUrls, it)
        }
        options.rsaModulus?.let { plan.replaceRsa(it, 256, 512) }
        when (options.hostPolicy) {
            OsrsHostPolicy.ORIGINAL -> Unit
            OsrsHostPolicy.LOOPBACK ->
                if (executable.platform == OsrsPlatform.WINDOWS) {
                    plan.replaceString("loopback aliases", localHost, "127.")
                }
            OsrsHostPolicy.ANY ->
                if (executable.platform == OsrsPlatform.WINDOWS) {
                    plan.replaceString("custom hosts", localHost, "")
                    options.customHostDomain?.let {
                        plan.replaceString("custom host domain", listOf("runescape.com"), it, clearTail = true)
                    }
                } else {
                    OsrsMacHosts.patch(source, plan, options.customHostDomain)
                }
        }
        options.gamePort?.let { plan.add(OsrsGamePorts.edits(source, executable, it)) }
        plan.customize(options.varpCount, options.siteDomain, options.clientName)
        return plan.finish()
    }

    private val localHost = listOf("127.0.0.1")
    private val javConfigUrls =
        listOf(
            "https://oldschool.config.runescape.com/jav_config.ws?m=0",
            "http://oldschool.runescape.com/jav_config.ws?m=0",
        )
    private val worldListUrls =
        listOf(
            "https://oldschool.config.runescape.com/slr.ws?order=LPWM",
            "https://oldschool.runescape.com/slr.ws?order=LPWM",
            "http://www.runescape.com/g=oldscape/slr.ws?order=LPWM",
        )
}
