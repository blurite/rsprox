package net.rsprox.proxy.target

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.JsonNode

public data class YamlProxyTargetConfigList(
    @field:JsonProperty("config")
    public val entries: List<YamlProxyTargetConfig>,
) {
    public companion object {
        public fun fromNode(node: JsonNode?): YamlProxyTargetConfigList {
            if (node == null || node.isNull) {
                return YamlProxyTargetConfigList(emptyList())
            }

            if (node.isArray) {
                val entries = node.mapNotNull { child -> child.toConfigOrNull() }
                return YamlProxyTargetConfigList(entries)
            }

            if (node.isObject) {
                val configNode = node.get("config")
                if (configNode == null || configNode.isNull) {
                    // Support a single target object at the root as well.
                    return node.toConfigOrList()
                }
                return fromNode(configNode)
            }

            return YamlProxyTargetConfigList(emptyList())
        }

        private fun JsonNode?.toConfigOrList(): YamlProxyTargetConfigList {
            if (this == null || this.isNull) {
                return YamlProxyTargetConfigList(emptyList())
            }
            return when {
                this.isArray -> {
                    val entries = this.mapNotNull { child -> child.toConfigOrNull() }
                    YamlProxyTargetConfigList(entries)
                }
                this.isObject -> {
                    val entry = this.toConfigOrNull()
                    if (entry !=
                        null
                    ) {
                        YamlProxyTargetConfigList(listOf(entry))
                    } else {
                        YamlProxyTargetConfigList(emptyList())
                    }
                }
                else -> YamlProxyTargetConfigList(emptyList())
            }
        }

        private fun JsonNode.toConfigOrNull(): YamlProxyTargetConfig? {
            if (!isObject) return null
            return try {
                YamlProxyTargetConfig(
                    name = readString("name") ?: return null,
                    javConfigUrl = readString("jav_config_url") ?: return null,
                    modulus = readString("modulus"),
                    varpCount = readField("varp_count", Int::class.java) ?: YamlProxyTargetConfig.DEFAULT_VARP_COUNT,
                    revision = readString("revision"),
                    runeliteBootstrapCommitHash = readString("runelite_bootstrap_commithash"),
                    runeliteBootstrapUrl = readString("runelite_bootstrap_url"),
                    runeliteGamepackUrl = readString("runelite_gamepack_url"),
                    binaryFolder = readString("binary_folder"),
                    exportBinaries = readField("export_binaries", Boolean::class.java) ?: true,
                    gameServerPort =
                        readField("game_server_port", Int::class.java) ?: ProxyTargetConfig.DEFAULT_GAME_SERVER_PORT,
                    sourceUrl = readString("source_url"),
                )
            } catch (_: Exception) {
                null
            }
        }

        private fun JsonNode.readString(name: String): String? = readField(name, String::class.java)

        private fun <T : Any> JsonNode.readField(
            name: String,
            type: Class<T>,
        ): T? {
            val value = get(name) ?: return null
            return proxyTargetYamlReader.treeToValue(value, type)
        }
    }
}
