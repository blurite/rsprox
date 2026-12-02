package net.rsprox.proxy.target

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class YamlProxyTargetConfigTest {
    @Test
    fun `reads a target stored in supported YAML layouts`() {
        val target = "name: Local\njav_config_url: https://example.test/jav_config.ws"
        for (yaml in listOf(
            target,
            "- ${target.replace("\n", "\n  ")}",
            "config:\n  ${target.replace("\n", "\n  ")}",
        )) {
            assertEquals(
                YamlProxyTargetConfig("Local", "https://example.test/jav_config.ws"),
                parse(yaml).single(),
            )
        }
    }

    @Test
    fun `keeps field coercions and defaults while skipping invalid entries`() {
        val targets =
            parse(
                """
                config:
                  - name: Local
                    jav_config_url: https://example.test/jav_config.ws
                    varp_count: "6500"
                    revision: 228
                    export_binaries: "false"
                    game_server_port: 43595
                    source_url: https://example.test/targets.yaml
                    unknown: ignored
                  - name: Missing URL
                  - name: Invalid port
                    jav_config_url: https://example.test/jav_config.ws
                    game_server_port: invalid
                  - name: Explicit nulls
                    jav_config_url: https://example.test/jav_config.ws
                    varp_count: null
                    export_binaries: null
                    game_server_port: null
                  - name: Defaults
                    jav_config_url: https://example.test/jav_config.ws
                """.trimIndent(),
            )
        assertEquals(listOf("Local", "Explicit nulls", "Defaults"), targets.map { it.name })
        val (local, explicitNulls, defaults) = targets
        assertEquals(6500, local.varpCount)
        assertEquals("228", local.revision)
        assertFalse(local.exportBinaries)
        assertEquals(43595, local.gameServerPort)
        assertEquals("https://example.test/targets.yaml", local.sourceUrl)
        assertEquals(0, explicitNulls.varpCount)
        assertFalse(explicitNulls.exportBinaries)
        assertEquals(0, explicitNulls.gameServerPort)
        assertEquals(YamlProxyTargetConfig.DEFAULT_VARP_COUNT, defaults.varpCount)
        assertTrue(defaults.exportBinaries)
        assertEquals(ProxyTargetConfig.DEFAULT_GAME_SERVER_PORT, defaults.gameServerPort)
        assertNull(defaults.sourceUrl)
    }

    private fun parse(yaml: String): List<YamlProxyTargetConfig> =
        YamlProxyTargetConfig.parse(yaml.byteInputStream()).entries
}
