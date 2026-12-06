package net.rsprox.observer.nativeclient.internal

import net.rsprox.observer.analyzeClientLayout
import net.rsprox.observer.nativeclient.internal.MacPointerFlow.Value
import java.nio.file.Path

internal data class MacRs3Layout(
    val roots: List<Long>,
    val gameVtable: Long,
    val connections: List<Connection>,
) {
    data class Connection(
        val pointers: List<Long>,
        val firstState: Long,
        val secondState: Long,
    )
}

@JvmOverloads
internal fun locateMacRs3(
    path: Path,
    architecture: MacNativeArchitecture? = null,
): MacRs3Layout = analyzeClientLayout { MacRs3Analyzer(MacNativeImage(path, architecture)).locate() }

/** Proves the heap stores and their singleton owner through compiled calls, callbacks and vtables. */
private class MacRs3Analyzer(
    private val image: MacNativeImage,
) {
    private val code: MacRs3Code =
        when (image.architecture) {
            MacNativeArchitecture.X64 -> MacX64Rs3Code(image)
            MacNativeArchitecture.ARM64 -> MacArmRs3Code(image)
        }
    private val receiver get() = code.receiver

    private data class PairOwner(
        val function: Long,
        val connection: Value,
        val first: Long,
        val second: Long,
    )

    private data class Binding(
        val vtable: Long,
        val connection: Value,
    )

    fun locate(): MacRs3Layout {
        val initializer = code.initializer()
        val owners =
            code.callsTo(initializer).groupBy { it.function }.values.mapNotNull { sites ->
                if (sites.size != 2) return@mapNotNull null
                val flow = flow(sites.first().function)
                val allocations =
                    sites.map { site ->
                        val value =
                            flow.argument(site.index).singleOrNull() as? Value.Returned
                                ?: error("Native RS3 cipher initialization has no unique allocation.")
                        require(flow.allocation(value, STATE_BYTES)) { "Native RS3 cipher allocation size changed." }
                        value
                    }
                require(allocations.distinct().size == 2)
                val stores =
                    allocations.map { allocation ->
                        flow
                            .stores(allocation)
                            .filterIsInstance<Value.Offset>()
                            .filter { pointerPath(it.parent) != null }
                            .distinct()
                            .singleOrNull()
                            ?: error("Cannot uniquely identify a native RS3 cipher owner store.")
                    }
                require(stores[0].parent == stores[1].parent && stores[0].bytes != stores[1].bytes) {
                    "Native RS3 cipher states do not share a verified connection."
                }
                PairOwner(sites.first().function, stores[0].parent, stores[0].bytes, stores[1].bytes)
            }
        require(owners.size in 2..4) { "Cannot identify both native RS3 lobby and game cipher owners." }
        val bindings =
            owners.map { owner ->
                val direct = bindCalls(owner.function, owner.connection)
                val callbacks = code.references(owner.function).flatMap { bindStoredObject(it, owner.connection) }
                (direct + callbacks).distinct()
            }
        val common = bindings.map { group -> group.map { it.vtable }.toSet() }.reduce(Set<Long>::intersect)
        val vtable = common.singleOrNull() ?: error("Cannot uniquely identify the native RS3 game owner.")
        val connections =
            owners
                .zip(bindings)
                .flatMap { (owner, group) ->
                    group.filter { it.vtable == vtable }.map {
                        MacRs3Layout.Connection(checkNotNull(pointerPath(it.connection)), owner.first, owner.second)
                    }
                }.distinct()
        val roots =
            code
                .references(vtable)
                .filter { function ->
                    flow(function).stores(Value.Global(vtable)).any { code.isReceiver(function, it) }
                }.flatMap { function ->
                    code.callsTo(function).filter(code::globalStoreAfter).flatMap { call ->
                        val flow = flow(call.function)
                        val instance = flow.argument(call.index).singleOrNull()
                        if (instance !is Value.Returned) {
                            emptyList()
                        } else {
                            flow.stores(instance, alternatives = true).filterIsInstance<Value.Global>().map {
                                it.address -
                                    image.base
                            }
                        }
                    }
                }.distinct()
        require(roots.size in 1..2) { "Cannot uniquely identify the native RS3 game roots." }
        return MacRs3Layout(roots.sorted(), vtable - image.base, connections)
    }

    private fun flow(function: Long): MacRs3Code.Flow = code.flow(function)

    private fun bindCalls(
        function: Long,
        connection: Value,
        depth: Int = 0,
    ): List<Binding> {
        if (depth >= MAX_CALL_DEPTH) return emptyList()
        return code.callsTo(function).flatMap { call ->
            val flow = flow(call.function)
            val receiver = flow.argument(call.index).singleOrNull() ?: return@flatMap emptyList()
            if (pointerPath(receiver) == null) return@flatMap emptyList()
            val composed = substitute(connection, receiver)
            val tables = code.vtables(call.function)
            if (tables.isNotEmpty()) {
                tables.map { Binding(it, composed) }
            } else {
                bindCalls(call.function, composed, depth + 1)
            }
        }
    }

    private fun bindStoredObject(
        constructor: Long,
        connection: Value,
    ): List<Binding> =
        code.callsTo(constructor).flatMap { call ->
            val flow = flow(call.function)
            val instance = flow.argument(call.index).singleOrNull()
            if (instance !is Value.Returned) return@flatMap emptyList()
            flow.stores(instance).filter { slotPath(it) != null }.flatMap { slot ->
                val composed = substitute(connection, Value.Loaded(slot))
                val tables = code.vtables(call.function)
                if (tables.isNotEmpty()) {
                    tables.map { Binding(it, composed) }
                } else {
                    bindCalls(call.function, composed)
                }
            }
        }

    private fun substitute(
        value: Value,
        receiver: Value,
    ): Value =
        when (value) {
            code.receiver -> receiver
            is Value.Offset -> Value.Offset(substitute(value.parent, receiver), value.bytes)
            is Value.Loaded -> Value.Loaded(substitute(value.address, receiver))
            else -> value
        }

    /** Each element is a dereference relative to the preceding object, starting with the game. */
    private fun pointerPath(value: Value): List<Long>? =
        when (value) {
            receiver -> emptyList()
            is Value.Loaded -> slotPath(value.address)
            else -> null
        }

    private fun slotPath(value: Value): List<Long>? =
        when (value) {
            receiver -> listOf(0)
            is Value.Offset ->
                pointerPath(value.parent)?.takeIf { it.size < MAX_POINTER_DEPTH }?.let {
                    if (value.bytes in 0..MAX_FIELD_OFFSET) it + value.bytes else null
                }
            else -> null
        }

    private companion object {
        const val STATE_BYTES = 0x810L
        const val MAX_CALL_DEPTH = 4
        const val MAX_POINTER_DEPTH = 12
        const val MAX_FIELD_OFFSET = 4L * 1024 * 1024
    }
}
