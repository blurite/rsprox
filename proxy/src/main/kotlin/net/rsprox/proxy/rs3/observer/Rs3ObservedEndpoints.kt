package net.rsprox.proxy.rs3.observer

import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.ChangeLobby
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.LogoutTransfer
import net.rsprox.protocol.rs3.game.outgoing.model.world.WorldlistFetchReply
import net.rsprox.proxy.rs3.binary.Rs3BinaryRecorder
import net.rsprox.proxy.rs3.config.Rs3UpstreamTargets
import net.rsprox.proxy.rs3.relay.Rs3Endpoint
import net.rsprox.proxy.rs3.relay.Rs3LobbyDestination
import java.net.InetAddress
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** Associates captured addresses with advertised lobby/world identities, independently of socket order. */
internal class Rs3ObservedEndpoints(
    private val recording: Rs3BinaryRecorder,
) : AutoCloseable {
    class Target(
        val endpoint: Rs3Endpoint,
        val host: String,
        val ports: Set<Int>,
    )

    private val targets = HashMap<Rs3Endpoint, Target>()
    private val addresses = HashMap<String, Set<String>>()
    private val dns = Executors.newFixedThreadPool(12) { Thread(it, "Observed RS3 DNS").apply { isDaemon = true } }

    fun lobby(config: Rs3UpstreamTargets) {
        register(Rs3Endpoint.Lobby(config.lobbyId), config.lobbyHost, config.lobbyPort, config.lobbyAlternatePort)
    }

    fun lobbySuccess(body: ByteArray) {
        val target = Rs3LobbyDestination.decode(body) ?: return
        register(Rs3Endpoint.World(target.world), target.host, target.primaryPort, target.alternatePort)
    }

    fun message(message: Any) {
        when (message) {
            is LogoutTransfer ->
                register(
                    Rs3Endpoint.World(message.world),
                    message.host,
                    message.port,
                    message.alternatePort,
                )
            is ChangeLobby ->
                register(
                    Rs3Endpoint.Lobby(message.world),
                    message.host,
                    message.port,
                    message.alternatePort,
                )
            is WorldlistFetchReply -> {
                val definitions = message.reply?.definitions ?: return
                val metadata = HashMap<Int, Rs3BinaryRecorder.WorldMetadata>()
                for (world in definitions.worlds) {
                    val id = definitions.minimumWorldId + world.index
                    val endpoint = Rs3Endpoint.World(id)
                    // Login and transfer destinations advertise ports; the world list does not.
                    if (endpoint !in targets) {
                        register(endpoint, checkNotNull(world.hostname.text), PRIMARY_PORT, ALTERNATE_PORT)
                    }
                    metadata[id] =
                        Rs3BinaryRecorder.WorldMetadata(
                            world.properties,
                            definitions.countries[world.countryIndex].id,
                            world.activity.text.orEmpty(),
                        )
                }
                recording.worldDefinitions(metadata)
            }
        }
    }

    fun resolve(
        world: Boolean,
        address: String,
        port: Int,
    ): Target {
        val candidates = targets.values.filter { (it.endpoint is Rs3Endpoint.World) == world && port in it.ports }
        val missing = candidates.map { it.host }.distinct().filterNot(addresses::containsKey)
        val results =
            dns.invokeAll(
                missing.map { host ->
                    Callable {
                        host to
                            runCatching {
                                InetAddress
                                    .getAllByName(
                                        host,
                                    ).map { it.hostAddress }
                                    .toSet()
                            }.getOrDefault(emptySet())
                    }
                },
                10,
                TimeUnit.SECONDS,
            )
        results.filterNot { it.isCancelled }.forEach { result ->
            val (host, resolved) = result.get()
            if (resolved.isNotEmpty()) addresses[host] = resolved
        }
        val matches = candidates.filter { address in addresses[it.host].orEmpty() }
        require(matches.size <= 1) { "RS3 connection matches multiple advertised endpoints." }
        if (matches.isNotEmpty()) return matches.single()
        require(!world) { "RS3 world connection has no captured lobby destination or world definition." }
        // The first lobby can differ from a freshly downloaded regional configuration.
        // Its role is explicit in login type 19; ID zero represents an unknown lobby.
        return Target(Rs3Endpoint.Lobby(0), address, setOf(port))
    }

    private fun register(
        endpoint: Rs3Endpoint,
        host: String,
        primary: Int,
        alternate: Int,
    ) {
        require(host.isNotBlank() && primary in 1..65535 && alternate in 1..65535)
        targets[endpoint] = Target(endpoint, host, setOf(primary, alternate))
    }

    override fun close() {
        dns.shutdownNow()
    }

    private companion object {
        const val PRIMARY_PORT = 43594
        const val ALTERNATE_PORT = 443
    }
}
