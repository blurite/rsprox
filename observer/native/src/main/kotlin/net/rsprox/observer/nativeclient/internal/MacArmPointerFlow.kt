package net.rsprox.observer.nativeclient.internal

import net.rsprox.observer.nativeclient.internal.MacArmInstruction.Kind
import net.rsprox.observer.nativeclient.internal.MacPointerFlow.Value

/** Bounded reaching-definition slices preserve only uniquely established pointer expressions. */
internal class MacArmPointerFlow(
    val body: List<MacArmInstruction>,
) : MacRs3Code.Flow {
    private data class Query(
        val index: Int,
        val register: Int,
    )

    private data class StackQuery(
        val index: Int,
        val offset: Long,
    )

    private val indices = body.withIndex().associate { it.value.ip to it.index }
    private val predecessors = Array(body.size) { ArrayList<Int>() }
    private val definitions = HashMap<Query, Set<Int>>()
    private val values = HashMap<Query, Set<Value>>()
    private val stackValues = HashMap<StackQuery, Set<Value>>()
    private val active = HashSet<Any>()
    private var work = 0

    init {
        require(body.size in 1..MAX_INSTRUCTIONS)
        for ((index, instruction) in body.withIndex()) {
            fun branch() {
                indices[instruction.target]?.let { predecessors[it] += index }
            }
            when (instruction.kind) {
                Kind.JUMP -> branch()
                Kind.CONDITIONAL -> {
                    branch()
                    if (index + 1 < body.size) predecessors[index + 1] += index
                }
                Kind.RETURN, Kind.STOP -> Unit
                Kind.INDIRECT -> require(index == body.lastIndex) { "Unsupported ARM native indirect control flow." }
                else -> if (index + 1 < body.size) predecessors[index + 1] += index
            }
        }
    }

    override fun argument(index: Int): Set<Value> = before(index, 0)

    override fun allocation(
        value: Value.Returned,
        bytes: Long,
    ): Boolean {
        val index = indices[value.call] ?: return false
        return body[index].kind == Kind.CALL && before(index, 0) == setOf(Value.Constant(bytes))
    }

    override fun stores(
        value: Value,
        alternatives: Boolean,
    ): List<Value> =
        body.indices
            .flatMap { index ->
                val instruction = body[index]
                if (instruction.kind != Kind.STORE ||
                    instruction.vector ||
                    instruction.memorySize != 8 ||
                    value is Value.Returned &&
                    instruction.ip <= value.call
                ) {
                    return@flatMap emptyList()
                }
                val registers =
                    if (instruction.pair) {
                        listOf(
                            instruction.destination,
                            instruction.secondDestination,
                        )
                    } else {
                        listOf(instruction.destination)
                    }
                registers.withIndex().flatMap { (position, register) ->
                    val stored = if (register == 31) setOf(Value.Constant(0)) else before(index, register)
                    if (stored == setOf(value) ||
                        alternatives &&
                        value in stored &&
                        stored.all { it is Value.Returned }
                    ) {
                        transform(address(index)) { offset(it, position * 8L) }.filter { it != Value.Unknown }
                    } else {
                        emptyList()
                    }
                }
            }.distinct()

    private fun before(
        index: Int,
        register: Int,
    ): Set<Value> {
        val query = Query(index, register)
        values[query]?.let { return it }
        require(active.size < MAX_DEPTH) { "ARM native pointer expression is too deep." }
        if (!active.add(query)) return UNKNOWN
        try {
            val result =
                bounded(
                    reaching(query).flatMapTo(HashSet()) { definition ->
                        if (definition < 0) {
                            setOf(if (register == 31) Value.Stack else Value.Argument(register))
                        } else {
                            evaluate(definition, register)
                        }
                    },
                )
            values[query] = result
            return result
        } finally {
            active.remove(query)
        }
    }

    private fun reaching(query: Query): Set<Int> =
        definitions.getOrPut(query) {
            if (query.index == 0) return@getOrPut setOf(-1)
            val pending = ArrayDeque(predecessors[query.index])
            val seen = BooleanArray(body.size)
            val found = HashSet<Int>()
            while (pending.isNotEmpty()) {
                val index = pending.removeLast()
                if (seen[index]) continue
                seen[index] = true
                budget()
                if (writes(index, query.register)) {
                    found += index
                } else if (index == 0) {
                    found += -1
                } else {
                    pending.addAll(predecessors[index])
                }
            }
            found
        }

    private fun writes(
        index: Int,
        register: Int,
    ): Boolean {
        val instruction = body[index]
        // The compiler's stack-probe thunk preserves x0-x7 before the prologue saves the arguments.
        val probe =
            instruction.kind == Kind.CALL &&
                instruction.target == null &&
                instruction.source == 16 &&
                index in 3..15 &&
                index + 2 < body.size &&
                body[index + 1].kind == Kind.ADD &&
                body[index + 1].destinationIsStack &&
                body[index + 1].subtract &&
                body[index - 3].kind == Kind.WIDE &&
                body[index - 3].destination == 9 &&
                body[index - 3].moveOperation == 2 &&
                body[index - 2].kind == Kind.PAGE &&
                body[index - 2].destination == 16 &&
                body[index - 1].kind == Kind.LOAD &&
                body[index - 1].destination == 16 &&
                body[index - 3].moveImmediate == (body[index + 1].arithmeticImmediate ?: 0) +
                (
                    body[index + 2]
                        .takeIf { it.kind == Kind.ADD && it.destinationIsStack && it.subtract }
                        ?.arithmeticImmediate
                        ?: 0
                )
        return if (probe && register in 0..7) false else instruction.writes(register)
    }

    private fun evaluate(
        index: Int,
        register: Int,
    ): Set<Value> {
        val instruction = body[index]
        if (instruction.writesBack && instruction.source == register) {
            return transform(before(index, register)) {
                offset(it, instruction.displacement)
            }
        }
        return when (instruction.kind) {
            Kind.CALL -> if (register == 0) setOf(Value.Returned(instruction.ip)) else UNKNOWN
            Kind.PAGE, Kind.ADDRESS -> setOf(Value.Global(checkNotNull(instruction.target)))
            Kind.MOVE ->
                width(
                    if (instruction.second ==
                        31
                    ) {
                        setOf(Value.Constant(0))
                    } else {
                        before(index, instruction.second)
                    },
                    instruction.wide,
                )
            Kind.WIDE -> {
                val immediate = instruction.moveImmediate
                when (instruction.moveOperation) {
                    0 -> width(setOf(Value.Constant(immediate.inv())), instruction.wide)
                    2 -> setOf(Value.Constant(immediate))
                    3 ->
                        transform(before(index, register)) {
                            if (it is Value.Constant) {
                                Value.Constant(
                                    (it.value and (65535L shl instruction.moveShift).inv()) or immediate,
                                )
                            } else {
                                Value.Unknown
                            }
                        }.let { width(it, instruction.wide) }
                    else -> UNKNOWN
                }
            }
            Kind.ADD -> {
                val immediate = instruction.arithmeticImmediate
                val delta =
                    immediate ?: before(index, instruction.second).singleOrNull()?.let { value ->
                        (value as? Value.Constant)?.value?.let {
                            when (instruction.arithmeticShiftKind) {
                                0 -> it shl instruction.arithmeticShift
                                1 -> it ushr instruction.arithmeticShift
                                2 -> it shr instruction.arithmeticShift
                                else -> null
                            }
                        }
                    }
                if (delta == null) return UNKNOWN
                val source =
                    if (instruction.source == 31 && immediate == null) {
                        setOf(Value.Constant(0)) // Shifted-register arithmetic uses xzr, not sp.
                    } else {
                        before(index, instruction.source)
                    }
                width(
                    transform(source) { offset(it, delta * if (instruction.subtract) -1 else 1) },
                    instruction.wide,
                )
            }
            Kind.LOAD -> {
                if (instruction.vector || instruction.memorySize != 8) return UNKNOWN
                val addresses =
                    transform(address(index)) {
                        offset(it, if (instruction.pair && register == instruction.secondDestination) 8 else 0)
                    }
                bounded(
                    addresses.flatMapTo(HashSet()) { address ->
                        val slot = stackOffset(address)
                        if (slot !=
                            null
                        ) {
                            stack(index, slot)
                        } else {
                            setOf(
                                if (address ==
                                    Value.Unknown
                                ) {
                                    address
                                } else {
                                    Value.Loaded(address)
                                },
                            )
                        }
                    },
                )
            }
            else -> UNKNOWN
        }
    }

    private fun address(index: Int): Set<Value> {
        val instruction = body[index]
        var displacement = if (instruction.postIndex && instruction.writesBack) 0 else instruction.displacement
        instruction.memoryIndex?.let { register ->
            var value = (before(index, register).singleOrNull() as? Value.Constant)?.value ?: return UNKNOWN
            if (instruction.index32) {
                value =
                    if (instruction.signedIndex) value.toInt().toLong() else value and UINT_MASK
            }
            displacement += value shl instruction.memoryShift
        }
        return transform(before(index, instruction.source)) { offset(it, displacement) }
    }

    private fun stack(
        index: Int,
        slot: Long,
    ): Set<Value> {
        val query = StackQuery(index, slot)
        stackValues[query]?.let { return it }
        if (!active.add(query)) return UNKNOWN
        try {
            val pending = ArrayDeque(predecessors[index])
            val seen = BooleanArray(body.size)
            val found = HashSet<Value>()
            while (pending.isNotEmpty()) {
                val previous = pending.removeLast()
                if (seen[previous]) continue
                seen[previous] = true
                budget()
                val instruction = body[previous]
                // Compiler spill slots use sp/fp. Do not recursively treat unrelated heap stores as spills.
                if (instruction.kind == Kind.STORE && instruction.source in setOf(29, 31)) {
                    val start = address(previous).singleOrNull()?.let(::stackOffset)
                    val size = instruction.memorySize
                    val total = size * if (instruction.pair) 2 else 1
                    if (start != null && slot < start + total && start < slot + 8) {
                        if (!instruction.vector &&
                            size == 8 &&
                            (slot == start || instruction.pair && slot == start + 8)
                        ) {
                            val register = if (slot == start) instruction.destination else instruction.secondDestination
                            found += if (register == 31) setOf(Value.Constant(0)) else before(previous, register)
                        } else {
                            found += Value.Unknown
                        }
                        continue
                    }
                }
                if (previous == 0) found += Value.Unknown else pending.addAll(predecessors[previous])
            }
            val result = bounded(found)
            stackValues[query] = result
            return result
        } finally {
            active.remove(query)
        }
    }

    private fun width(
        values: Set<Value>,
        wide: Boolean,
    ): Set<Value> =
        if (wide) {
            values
        } else {
            transform(values) {
                if (it is Value.Constant) Value.Constant(it.value and UINT_MASK) else Value.Unknown
            }
        }

    private fun offset(
        value: Value,
        delta: Long,
    ): Value =
        when {
            value == Value.Unknown || delta == 0L -> value
            value is Value.Constant -> Value.Constant(Math.addExact(value.value, delta))
            value is Value.Global -> Value.Global(Math.addExact(value.address, delta))
            value is Value.Offset -> offset(value.parent, Math.addExact(value.bytes, delta))
            else -> Value.Offset(value, delta)
        }

    private fun stackOffset(value: Value): Long? =
        when (value) {
            Value.Stack -> 0
            is Value.Offset -> stackOffset(value.parent)?.let { it + value.bytes }
            else -> null
        }

    private fun transform(
        values: Set<Value>,
        action: (Value) -> Value,
    ): Set<Value> = bounded(values.mapTo(HashSet(), action))

    private fun bounded(values: Set<Value>): Set<Value> =
        if (values.isEmpty() ||
            values.size > 4 ||
            Value.Unknown in values ||
            values.any { depth(it) > MAX_VALUE_DEPTH }
        ) {
            UNKNOWN
        } else {
            values
        }

    private fun depth(value: Value): Int =
        when (value) {
            is Value.Offset -> 1 + depth(value.parent)
            is Value.Loaded -> 1 + depth(value.address)
            else -> 1
        }

    private fun budget() {
        require(++work <= MAX_WORK) { "ARM native pointer analysis exceeds its budget." }
    }

    private companion object {
        const val MAX_INSTRUCTIONS = 30_000
        const val MAX_WORK = 8_000_000
        const val MAX_DEPTH = 64
        const val MAX_VALUE_DEPTH = 24
        const val UINT_MASK = 0xffffffffL
        val UNKNOWN = setOf<Value>(Value.Unknown)
    }
}
