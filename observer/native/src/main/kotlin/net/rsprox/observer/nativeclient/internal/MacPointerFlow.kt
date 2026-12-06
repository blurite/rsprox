package net.rsprox.observer.nativeclient.internal

import com.github.icedland.iced.x86.FlowControl
import com.github.icedland.iced.x86.Instruction
import com.github.icedland.iced.x86.MemorySize
import com.github.icedland.iced.x86.Mnemonic
import com.github.icedland.iced.x86.OpKind
import com.github.icedland.iced.x86.Register
import com.github.icedland.iced.x86.info.InstructionInfoFactory
import com.github.icedland.iced.x86.info.OpAccess

/** A bounded pointer analysis, not an emulator. Unsupported or ambiguous values become unknown. */
internal class MacPointerFlow(
    private val image: MacNativeImage,
    val body: List<Instruction>,
) {
    sealed interface Value {
        data object Unknown : Value

        data object Stack : Value

        data class Argument(
            val register: Int,
        ) : Value

        data class Returned(
            val call: Long,
        ) : Value

        data class Global(
            val address: Long,
        ) : Value

        data class Constant(
            val value: Long,
        ) : Value

        data class Offset(
            val parent: Value,
            val bytes: Long,
        ) : Value

        data class Loaded(
            val address: Value,
        ) : Value
    }

    private data class State(
        val registers: Map<Int, Set<Value>>,
        val stack: Map<Value, Set<Value>>,
    )

    private val factory = InstructionInfoFactory()
    private val states = arrayOfNulls<State>(body.size)
    private val indices = body.withIndex().associate { it.value.ip to it.index }

    init {
        require(body.size <= MAX_INSTRUCTIONS) { "Native pointer analysis exceeds its instruction budget." }
        states[0] =
            State(
                REGISTERS.associateWith { setOf(Value.Argument(it)) } + (Register.RSP to setOf(Value.Stack)),
                emptyMap(),
            )
        val pending = ArrayDeque<Int>()
        pending += 0
        var updates = 0
        while (pending.isNotEmpty()) {
            val index = pending.removeFirst()
            val state = step(index, checkNotNull(states[index]))
            for (next in successors(index)) {
                val old = states[next]
                val merged =
                    if (old ==
                        null
                    ) {
                        state
                    } else {
                        State(merge(old.registers, state.registers), merge(old.stack, state.stack))
                    }
                if (merged != old) {
                    require(++updates <= MAX_UPDATES) { "Native pointer analysis did not converge." }
                    states[next] = merged
                    pending += next
                }
            }
        }
    }

    fun register(
        index: Int,
        register: Int,
    ): Set<Value> = states[index]?.registers?.get(Register.getFullRegister(register)) ?: UNKNOWN

    fun address(index: Int): Set<Value> = states[index]?.let { address(body[index], it) } ?: UNKNOWN

    private fun step(
        index: Int,
        state: State,
    ): State {
        val instruction = body[index]
        val registers = state.registers.toMutableMap()
        val stack = state.stack.toMutableMap()
        val info = factory.getInfo(instruction)
        for (used in info.usedRegisters) {
            if (used.access in WRITES) {
                val register = Register.getFullRegister(used.register)
                if (register in REGISTERS) registers[register] = UNKNOWN
            }
        }
        if (instruction.opCount > 0 && instruction.op0Kind == OpKind.MEMORY && info.getOpAccess(0) in WRITES) {
            val start = address(instruction, state).singleOrNull()?.let(::stackOffset)
            if (start != null) {
                val size = MemorySize.getSize(instruction.memorySize)
                for (key in stack.keys.toList()) {
                    val slot = stackOffset(key) ?: continue
                    if (slot < start + size && start < slot + Long.SIZE_BYTES) stack[key] = UNKNOWN
                }
            }
        }
        when (instruction.mnemonic) {
            Mnemonic.CALL -> {
                // __chkstk_darwin preserves argument registers; large prologues call it before saving this.
                val next = body.getOrNull(index + 1)
                val prior = body.getOrNull(index - 1)
                val probe =
                    index < 16 &&
                        prior?.mnemonic == Mnemonic.MOV &&
                        prior.op0Register == Register.EAX &&
                        prior.op1Kind == OpKind.IMMEDIATE32 &&
                        prior.getImmediate(1) in 1..MAX_STACK_BYTES &&
                        next?.mnemonic == Mnemonic.SUB &&
                        next.op0Kind == OpKind.REGISTER &&
                        next.op0Register == Register.RSP &&
                        next.op1Kind == OpKind.REGISTER &&
                        next.op1Register == Register.RAX
                if (!probe) VOLATILE.forEach { registers[it] = UNKNOWN }
                registers[Register.RAX] = setOf(Value.Returned(instruction.ip))
            }
            Mnemonic.MOV -> {
                if (instruction.op0Kind == OpKind.REGISTER && Register.getSize(instruction.op0Register) == 8) {
                    registers[instruction.op0Register] = operand(instruction, 1, state)
                } else if (instruction.op0Kind == OpKind.MEMORY) {
                    val target = address(instruction, state).singleOrNull()
                    if (target != null && isStack(target)) {
                        stack[target] =
                            if (instruction.memorySize == MemorySize.UINT64) {
                                operand(instruction, 1, state)
                            } else {
                                UNKNOWN
                            }
                    }
                }
            }
            Mnemonic.LEA ->
                if (Register.getSize(instruction.op0Register) == 8) {
                    registers[instruction.op0Register] = address(instruction, state)
                }
            Mnemonic.ADD, Mnemonic.SUB -> {
                if (instruction.op0Kind == OpKind.REGISTER &&
                    Register.getSize(instruction.op0Register) == 8 &&
                    instruction.op1Kind in IMMEDIATES
                ) {
                    val register = Register.getFullRegister(instruction.op0Register)
                    val delta = instruction.getImmediate(1) * if (instruction.mnemonic == Mnemonic.ADD) 1 else -1
                    registers[register] = transform(state.registers[register] ?: UNKNOWN) { offset(it, delta) }
                }
            }
            Mnemonic.PUSH, Mnemonic.POP -> {
                val delta = if (instruction.mnemonic == Mnemonic.PUSH) -8L else 8L
                registers[Register.RSP] = transform(state.registers[Register.RSP] ?: UNKNOWN) { offset(it, delta) }
            }
        }
        return State(registers, stack)
    }

    private fun operand(
        instruction: Instruction,
        operand: Int,
        state: State,
    ): Set<Value> =
        when (instruction.getOpKind(operand)) {
            OpKind.REGISTER -> state.registers[Register.getFullRegister(instruction.getOpRegister(operand))] ?: UNKNOWN
            OpKind.MEMORY -> {
                val addresses = address(instruction, state)
                val key = addresses.singleOrNull()
                if (key != null && key in state.stack) {
                    state.stack.getValue(key)
                } else {
                    transform(addresses) { if (it == Value.Unknown) it else Value.Loaded(it) }
                }
            }
            else -> UNKNOWN
        }

    private fun address(
        instruction: Instruction,
        state: State,
    ): Set<Value> {
        if (instruction.isIPRelativeMemoryOperand) return setOf(Value.Global(instruction.ipRelativeMemoryAddress()))
        if (instruction.memoryIndex != Register.NONE) return UNKNOWN
        return transform(state.registers[instruction.memoryBase] ?: UNKNOWN) {
            offset(it, instruction.memoryDisplacement64)
        }
    }

    private fun successors(index: Int): List<Int> {
        val instruction = body[index]
        return when (instruction.flowControl) {
            FlowControl.RETURN, FlowControl.EXCEPTION, FlowControl.INTERRUPT -> emptyList()
            FlowControl.UNCONDITIONAL_BRANCH -> listOfNotNull(indices[instruction.nearBranchTarget])
            FlowControl.CONDITIONAL_BRANCH ->
                listOfNotNull(
                    indices[instruction.nearBranchTarget],
                    (index + 1).takeIf {
                        it <
                            body.size
                    },
                )
            FlowControl.INDIRECT_BRANCH -> switchTargets(index)
            else -> listOfNotNull((index + 1).takeIf { it < body.size })
        }
    }

    private fun switchTargets(index: Int): List<Int> {
        // Clang's bounded relative jump table: cmp/ja, lea table, movsxd entry, add base, jmp register.
        require(index >= 5) { "Unsupported native indirect control flow." }
        val (table, load, add, jump) = body.subList(index - 3, index + 1)
        val guardIndex =
            (maxOf(1, index - 8) until index - 3).lastOrNull { body[it].mnemonic == Mnemonic.JA }
                ?: error("Native jump table has no unsigned bound.")
        val guard = body[guardIndex]
        val compare = body[guardIndex - 1]
        require(
            compare.mnemonic == Mnemonic.CMP &&
                compare.op1Kind in IMMEDIATES &&
                guard.mnemonic == Mnemonic.JA &&
                table.mnemonic == Mnemonic.LEA &&
                table.isIPRelativeMemoryOperand &&
                load.mnemonic == Mnemonic.MOVSXD &&
                load.memoryBase == table.op0Register &&
                load.memoryIndexScale == 4 &&
                compare.op0Kind == OpKind.REGISTER &&
                Register.getFullRegister(compare.op0Register) == load.memoryIndex &&
                add.mnemonic == Mnemonic.ADD &&
                add.op1Kind == OpKind.REGISTER &&
                add.op1Register == table.op0Register &&
                add.op0Register == jump.op0Register &&
                load.op0Register == jump.op0Register,
        ) { "Unsupported native indirect control flow." }
        val indexRegister = Register.getFullRegister(compare.op0Register)
        require(
            body.subList(guardIndex + 1, index - 3).all { between ->
                between.flowControl == FlowControl.NEXT &&
                    factory.getInfo(between).usedRegisters.none {
                        Register.getFullRegister(it.register) == indexRegister && it.access in WRITES
                    }
            },
        ) { "Native jump table index changed after its bound." }
        val count = compare.getImmediate(1) + 1
        require(count in 1..MAX_SWITCH_TARGETS)
        val address = table.ipRelativeMemoryAddress()
        val offset = image.text.offset + (address - image.text.address).toInt()
        require(address >= image.text.address && address + count * 4 <= image.text.address + image.text.size)
        return (0 until count.toInt())
            .map { entry ->
                checkNotNull(
                    indices[address + image.buffer.getInt(offset + entry * 4)],
                ) { "Invalid native jump target." }
            }.distinct()
    }

    private fun isStack(value: Value): Boolean = value == Value.Stack || value is Value.Offset && isStack(value.parent)

    private fun stackOffset(value: Value): Long? =
        when (value) {
            Value.Stack -> 0
            is Value.Offset -> stackOffset(value.parent)?.let { it + value.bytes }
            else -> null
        }

    private fun <K> merge(
        first: Map<K, Set<Value>>,
        second: Map<K, Set<Value>>,
    ): Map<K, Set<Value>> =
        (first.keys + second.keys).associateWith { bounded((first[it] ?: UNKNOWN) + (second[it] ?: UNKNOWN)) }

    private fun transform(
        values: Set<Value>,
        action: (Value) -> Value,
    ): Set<Value> = bounded(values.mapTo(HashSet(), action))

    private fun bounded(values: Set<Value>): Set<Value> =
        if (Value.Unknown in values ||
            values.size > MAX_VALUES ||
            values.any { depth(it) > MAX_DEPTH }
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

    private fun offset(
        value: Value,
        bytes: Long,
    ): Value =
        when {
            value == Value.Unknown || bytes == 0L -> value
            value is Value.Offset -> offset(value.parent, Math.addExact(value.bytes, bytes))
            else -> Value.Offset(value, bytes)
        }

    private companion object {
        const val MAX_INSTRUCTIONS = 30_000
        const val MAX_UPDATES = 300_000
        const val MAX_VALUES = 4
        const val MAX_DEPTH = 20
        const val MAX_SWITCH_TARGETS = 256L
        const val MAX_STACK_BYTES = 4L * 1024 * 1024
        val UNKNOWN = setOf<Value>(Value.Unknown)
        val REGISTERS =
            setOf(
                Register.RAX,
                Register.RBX,
                Register.RCX,
                Register.RDX,
                Register.RSI,
                Register.RDI,
                Register.RBP,
                Register.RSP,
                Register.R8,
                Register.R9,
                Register.R10,
                Register.R11,
                Register.R12,
                Register.R13,
                Register.R14,
                Register.R15,
            )
        val VOLATILE =
            setOf(
                Register.RAX,
                Register.RCX,
                Register.RDX,
                Register.RSI,
                Register.RDI,
                Register.R8,
                Register.R9,
                Register.R10,
                Register.R11,
            )
        val WRITES = setOf(OpAccess.WRITE, OpAccess.COND_WRITE, OpAccess.READ_WRITE, OpAccess.READ_COND_WRITE)
        val IMMEDIATES =
            setOf(
                OpKind.IMMEDIATE8,
                OpKind.IMMEDIATE8TO32,
                OpKind.IMMEDIATE8TO64,
                OpKind.IMMEDIATE32,
                OpKind.IMMEDIATE32TO64,
            )
    }
}
