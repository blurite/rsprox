package net.rsprox.observer.nativeclient.internal

import com.github.icedland.iced.x86.Mnemonic
import com.github.icedland.iced.x86.OpKind
import com.github.icedland.iced.x86.Register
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

internal fun locateMacRs3(path: Path): MacRs3Layout = MacRs3Analyzer(MacNativeImage(path)).locate()

/** Proves the heap stores and their singleton owner through compiled calls, callbacks and vtables. */
private class MacRs3Analyzer(
    private val image: MacNativeImage,
) {
    private val code = MacX64Code(image)
    private val flows = HashMap<Long, MacPointerFlow>()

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
            code.callsTo(initializer).groupBy { it.body.first().ip }.values.mapNotNull { sites ->
                if (sites.size != 2) return@mapNotNull null
                val flow =
                    flow(
                        sites
                            .first()
                            .body
                            .first()
                            .ip,
                    )
                val allocations =
                    sites.map { site ->
                        val value =
                            flow.register(site.index, Register.RDI).singleOrNull() as? Value.Returned
                                ?: error("Native RS3 cipher initialization has no unique allocation.")
                        val allocation = flow.body.indexOfFirst { it.ip == value.call }
                        require(allocation >= 0 && flow.body[allocation].mnemonic == Mnemonic.CALL)
                        val size =
                            flow.body.subList(maxOf(0, allocation - 4), allocation).lastOrNull {
                                it.mnemonic == Mnemonic.MOV &&
                                    it.op0Kind == OpKind.REGISTER &&
                                    Register.getFullRegister(it.op0Register) == Register.RDI
                            }
                        require(size?.op1Kind == OpKind.IMMEDIATE32 && size.getImmediate(1) == STATE_BYTES) {
                            "Native RS3 cipher allocation size changed."
                        }
                        value
                    }
                require(allocations.distinct().size == 2)
                val stores =
                    allocations.map { allocation ->
                        flow.body.indices
                            .mapNotNull { index ->
                                val instruction = flow.body[index]
                                if (instruction.mnemonic == Mnemonic.MOV &&
                                    instruction.op0Kind == OpKind.MEMORY &&
                                    instruction.op1Kind == OpKind.REGISTER &&
                                    Register.getSize(instruction.op1Register) == 8 &&
                                    flow.register(index, instruction.op1Register) == setOf(allocation)
                                ) {
                                    flow.address(index).singleOrNull() as? Value.Offset
                                } else {
                                    null
                                }
                            }.filter { pointerPath(it.parent) != null }
                            .distinct()
                            .singleOrNull()
                            ?: error("Cannot uniquely identify a native RS3 cipher owner store.")
                    }
                require(stores[0].parent == stores[1].parent && stores[0].bytes != stores[1].bytes) {
                    "Native RS3 cipher states do not share a verified connection."
                }
                PairOwner(flow.body.first().ip, stores[0].parent, stores[0].bytes, stores[1].bytes)
            }
        require(owners.size in 2..4) { "Cannot identify both native RS3 lobby and game cipher owners." }
        val bindings =
            owners.map { owner ->
                val direct = bindCalls(owner.function, owner.connection)
                val callbacks =
                    code
                        .references(owner.function)
                        .filter {
                            it.body[it.index].mnemonic == Mnemonic.LEA
                        }.flatMap { reference -> bindStoredObject(reference.body.first().ip, owner.connection) }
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
                .filter { reference ->
                    val flow = flow(reference.body.first().ip)
                    stores(flow, Value.Global(vtable)).any { it == THIS }
                }.flatMap { reference ->
                    code
                        .callsTo(reference.body.first().ip)
                        .filter { call ->
                            call.body.drop(call.index + 1).take(5).any {
                                it.mnemonic == Mnemonic.MOV &&
                                    it.op0Kind == OpKind.MEMORY &&
                                    it.isIPRelativeMemoryOperand
                            }
                        }.flatMap { call ->
                            val flow = flow(call.body.first().ip)
                            val instance = flow.register(call.index, Register.RDI).singleOrNull()
                            if (instance !is Value.Returned) {
                                emptyList()
                            } else {
                                stores(flow, instance, alternatives = true).filterIsInstance<Value.Global>().map {
                                    it.address -
                                        image.base
                                }
                            }
                        }
                }.distinct()
        require(roots.size in 1..2) { "Cannot uniquely identify the native RS3 game roots." }
        return MacRs3Layout(roots.sorted(), vtable - image.base, connections)
    }

    private fun flow(function: Long): MacPointerFlow =
        flows.getOrPut(function) {
            MacPointerFlow(image, code.body(function))
        }

    private fun bindCalls(
        function: Long,
        connection: Value,
        depth: Int = 0,
    ): List<Binding> {
        if (depth >= MAX_CALL_DEPTH) return emptyList()
        return code.callsTo(function).flatMap { call ->
            val flow = flow(call.body.first().ip)
            val receiver = flow.register(call.index, Register.RDI).singleOrNull() ?: return@flatMap emptyList()
            if (pointerPath(receiver) == null) return@flatMap emptyList()
            val composed = substitute(connection, receiver)
            val tables = code.vtables(flow.body.first().ip)
            if (tables.isNotEmpty()) {
                tables.map { Binding(it, composed) }
            } else {
                bindCalls(flow.body.first().ip, composed, depth + 1)
            }
        }
    }

    private fun bindStoredObject(
        constructor: Long,
        connection: Value,
    ): List<Binding> =
        code.callsTo(constructor).flatMap { call ->
            val flow = flow(call.body.first().ip)
            val instance = flow.register(call.index, Register.RDI).singleOrNull()
            if (instance !is Value.Returned) return@flatMap emptyList()
            stores(flow, instance).filter { pointerPath(it) != null }.flatMap { slot ->
                val composed = substitute(connection, Value.Loaded(slot))
                val tables = code.vtables(flow.body.first().ip)
                if (tables.isNotEmpty()) {
                    tables.map { Binding(it, composed) }
                } else {
                    bindCalls(flow.body.first().ip, composed)
                }
            }
        }

    private fun stores(
        flow: MacPointerFlow,
        value: Value,
        alternatives: Boolean = false,
    ): List<Value> =
        flow.body.indices
            .mapNotNull { index ->
                val instruction = flow.body[index]
                if (instruction.mnemonic == Mnemonic.MOV &&
                    instruction.op0Kind == OpKind.MEMORY &&
                    instruction.op1Kind == OpKind.REGISTER &&
                    Register.getSize(instruction.op1Register) == 8 &&
                    flow.register(index, instruction.op1Register).let { values ->
                        values == setOf(value) || alternatives && value in values && values.all { it is Value.Returned }
                    }
                ) {
                    flow.address(index).singleOrNull()
                } else {
                    null
                }
            }.distinct()

    private fun substitute(
        value: Value,
        receiver: Value,
    ): Value =
        when (value) {
            THIS -> receiver
            is Value.Offset -> Value.Offset(substitute(value.parent, receiver), value.bytes)
            is Value.Loaded -> Value.Loaded(substitute(value.address, receiver))
            else -> value
        }

    /** Each element is a dereference relative to the preceding object, starting with the game. */
    private fun pointerPath(value: Value): List<Long>? =
        when (value) {
            THIS -> emptyList()
            is Value.Offset ->
                pointerPath(value.parent)?.takeIf { it.size < MAX_POINTER_DEPTH }?.let { prefix ->
                    // An address is accepted only as a slot by callers, not as another loaded object.
                    if (value.bytes in 0..MAX_FIELD_OFFSET) prefix + value.bytes else null
                }
            is Value.Loaded -> {
                val address = value.address
                if (address is Value.Offset) {
                    pointerPath(address.parent)?.takeIf { it.size < MAX_POINTER_DEPTH }?.let {
                        if (address.bytes in 0..MAX_FIELD_OFFSET) it + address.bytes else null
                    }
                } else if (address == THIS) {
                    listOf(0L)
                } else {
                    null
                }
            }
            else -> null
        }

    private companion object {
        const val STATE_BYTES = 0x810L
        const val MAX_CALL_DEPTH = 4
        const val MAX_POINTER_DEPTH = 12
        const val MAX_FIELD_OFFSET = 4L * 1024 * 1024
        val THIS = Value.Argument(Register.RDI)
    }
}
