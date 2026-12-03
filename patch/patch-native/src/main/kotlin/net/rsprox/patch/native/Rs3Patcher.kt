package net.rsprox.patch.native

import net.rsprox.patch.native.NativeExecutable.Section
import java.nio.ByteBuffer
import java.nio.ByteOrder

public data class Rs3LoginPorts(
    public val primary: Int,
    public val alternate: Int,
) {
    init {
        require(primary in 1024..65535 && alternate in 1024..65535 && primary != alternate) {
            "RS3 login requires two distinct TCP ports"
        }
        require(primary != 43594 && alternate != 43594) { "RS3 login ports must differ from the stock port" }
    }
}

public data class Rs3PatchOptions(
    public val rsaModulus: String? = null,
    public val loginPorts: Rs3LoginPorts? = null,
    public val windowTitle: Boolean = false,
    public val javConfigUrl: String? = null,
    public val worldListUrl: String? = null,
    public val allowCustomHosts: Boolean = false,
    public val varpCount: NativeVarpCount? = null,
    public val siteDomain: String? = null,
    public val clientName: String? = null,
)

public object Rs3Patcher {
    public fun patch(
        source: ByteArray,
        options: Rs3PatchOptions,
    ): NativePatchedClient {
        val plan = NativePatchPlan(source)
        check(plan.executable.platform == NativePlatform.WINDOWS) { "Expected a Windows RS3 game executable" }
        options.rsaModulus?.let { plan.replaceRsa(it, if (it.length <= 256) 256 else 1024, 2560) }
        if (options.windowTitle) plan.replaceString("window title", listOf("RuneTekApp"), "RuneScape")
        if (options.allowCustomHosts) plan.replaceString("custom hosts", listOf("127.0.0.1"), "")
        options.javConfigUrl?.let { plan.replaceString("javconfig", listOf(DEFAULT_JAVCONFIG_URL), it) }
        options.worldListUrl?.let { plan.replaceString("world list", worldListUrls, it) }
        options.loginPorts?.let { plan.add(Rs3PortSelection.edits(source, plan.executable.code, it)) }
        plan.customize(options.varpCount, options.siteDomain, options.clientName)
        return plan.finish()
    }

    public const val DEFAULT_JAVCONFIG_URL: String = "https://world5.runescape.com/jav_config.ws?binaryType=2"

    private val worldListUrls =
        listOf(
            "https://oldschool.config.runescape.com/slr.ws?order=LPWM",
            "https://oldschool.runescape.com/slr.ws?order=LPWM",
            "http://www.runescape.com/g=oldscape/slr.ws?order=LPWM",
        )
}

private object Rs3PortSelection {
    fun edits(
        source: ByteArray,
        code: Section,
        ports: Rs3LoginPorts,
    ): List<NativeEdit> {
        val matches = sites.map { site -> site to findUniqueSite(source, code, site) }
        val image = ByteBuffer.wrap(source).order(ByteOrder.LITTLE_ENDIAN)
        val modes = matches.map { (site, offset) -> image.getInt(offset + site.displacementOffset) }
        check(modes.distinct().size == 1) {
            "Unable to patch RS3 login ports: lobby and world selection use different mode offsets"
        }
        return matches.flatMap { (site, offset) ->
            listOf(
                NativeEdit(
                    "${site.name} primary port",
                    code,
                    offset + site.primaryPortOffset,
                    littleEndianInt(ports.primary),
                ),
                NativeEdit(
                    "${site.name} alternate port",
                    code,
                    offset + site.alternatePortOffset,
                    littleEndianInt(ports.alternate),
                ),
            )
        }
    }

    private fun findUniqueSite(
        source: ByteArray,
        code: Section,
        site: PortSite,
    ): Int {
        val matches = (code.start..(code.end - site.pattern.size)).filter { source.matchesAt(it, site.pattern) }
        check(matches.isNotEmpty()) { "Unable to patch RS3 login ports: no match for ${site.name}" }
        check(matches.size == 1) { "Unable to patch RS3 login ports: multiple matches for ${site.name}" }
        return matches.single()
    }

    private class PortSite(
        val name: String,
        compare: String,
        beforePrimary: String,
        beforeAlternate: String,
        afterAlternate: String,
    ) {
        val pattern =
            nativeBytePattern(
                "$compare ?? ?? ?? ?? $beforePrimary 4A AA 00 00 $beforeAlternate BB 01 00 00 $afterAlternate",
            )
        val displacementOffset = nativeBytePattern(compare).size
        val primaryPortOffset = displacementOffset + Int.SIZE_BYTES + nativeBytePattern(beforePrimary).size
        val alternatePortOffset = primaryPortOffset + Int.SIZE_BYTES + nativeBytePattern(beforeAlternate).size
    }

    // The compare operands use the same mode-field displacement, which can move between builds.
    private val sites =
        listOf(
            PortSite("later lobby selection", "48 39 86", "75 0E 41 BE", "41 BC", "EB 1A B8 C0 63 00 00"),
            PortSite("world selection", "49 39 80", "75 0C BF", "BE", "EB 18 B8 C0 63 00 00"),
            PortSite("second world selection", "48 39 82", "75 0E 41 BE", "41 BF", "EB 1B B8 C0 63 00 00"),
        )
}
