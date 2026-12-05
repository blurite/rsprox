package net.rsprox.observer.nativeclient.internal

import net.rsprox.observer.nativeclient.internal.MacArmInstruction.Kind
import net.rsprox.observer.nativeclient.internal.MacPointerFlow.Value

internal class MacArmRs3Code(
    private val image: MacNativeImage,
) : MacRs3Code {
    private val flows = HashMap<Long, MacArmPointerFlow>()
    private val identityReturns = HashMap<Long, Boolean>()
    private val proving = HashSet<Long>()
    override val receiver = Value.Argument(0)

    override fun flow(function: Long): MacArmPointerFlow =
        flows.getOrPut(function) {
            MacArmPointerFlow(image.armFunction(function))
        }

    override fun vtables(method: Long): Set<Long> = image.vtables(method)

    override fun isReceiver(
        function: Long,
        value: Value,
    ): Boolean = receiverValue(function, value, 0)

    private fun receiverValue(
        function: Long,
        value: Value,
        depth: Int,
    ): Boolean {
        if (value == receiver) return true
        if (value !is Value.Returned || depth >= 8) return false
        val flow = flow(function)
        val index = flow.body.indexOfFirst { it.ip == value.call }
        if (index < 0) return false
        val target = flow.body[index].target ?: return false
        val argument = flow.argument(index).singleOrNull() ?: return false
        if (!receiverValue(function, argument, depth + 1)) return false
        identityReturns[target]?.let { return it }
        if (!proving.add(target)) return false
        return try {
            val callee = flow(target)
            val returns = callee.body.indices.filter { callee.body[it].kind == Kind.RETURN }
            val identity =
                returns.isNotEmpty() &&
                    returns.all { position ->
                        callee.argument(position).singleOrNull()?.let { receiverValue(target, it, depth + 1) } == true
                    }
            identityReturns[target] = identity
            identity
        } finally {
            proving.remove(target)
        }
    }

    override fun globalStoreAfter(site: MacRs3Code.Site): Boolean {
        val instructions = image.armFunction(site.function).drop(site.index + 1).take(5)
        return instructions.withIndex().any { (index, store) ->
            store.kind == Kind.STORE &&
                instructions.take(index).any { it.kind == Kind.PAGE && it.destination == store.source }
        }
    }

    override fun callsTo(address: Long): List<MacRs3Code.Site> =
        words()
            .mapNotNull { instruction ->
                if (instruction.kind != Kind.CALL || instruction.target != address) return@mapNotNull null
                val function = image.functionStart(instruction.ip)
                MacRs3Code.Site(function, ((instruction.ip - function) / 4).toInt())
            }.toList()

    override fun references(address: Long): List<Long> =
        words()
            .filter { instruction ->
                if (instruction.kind == Kind.ADDRESS) return@filter instruction.target == address
                if (instruction.kind != Kind.PAGE || instruction.target != (address and -4096L)) return@filter false
                val offset = image.text.offset + (instruction.ip - image.text.address).toInt()
                var matched = false
                for (next in 1..3) {
                    if (offset + next * 4 > image.text.offset + image.text.size - 4) break
                    val candidate = MacArmInstruction(instruction.ip + next * 4, image.buffer.getInt(offset + next * 4))
                    if (candidate.kind == Kind.ADD &&
                        candidate.source == instruction.destination &&
                        !candidate.subtract &&
                        candidate.arithmeticImmediate == (address and 4095L)
                    ) {
                        matched = true
                        break
                    }
                    if (candidate.writes(instruction.destination) ||
                        candidate.kind in setOf(Kind.CALL, Kind.JUMP, Kind.CONDITIONAL, Kind.RETURN)
                    ) {
                        break
                    }
                }
                matched
            }.map { image.functionStart(it.ip) }
            .distinct()
            .toList()

    override fun initializer(): Long {
        val candidates =
            image.starts.dropLast(1).filter { function ->
                val instructions = image.armFunction(function)
                val shifts =
                    instructions
                        .filter { it.word and 0xff200000.toInt() == 0x4a000000 }
                        .map {
                            (it.word ushr 22 and 3) to (it.word ushr 10 and 63)
                        }.toSet()
                if (!shifts.containsAll(SHIFTS)) return@filter false
                val values = HashMap<Int, Long>()
                val constants = HashSet<Int>()
                for (instruction in instructions) {
                    if (instruction.kind == Kind.WIDE) {
                        val value =
                            when (instruction.moveOperation) {
                                2 -> instruction.moveImmediate
                                3 ->
                                    values[instruction.destination]?.let {
                                        (it and (65535L shl instruction.moveShift).inv()) or
                                            instruction.moveImmediate
                                    }
                                else -> null
                            }
                        if (value != null) {
                            values[instruction.destination] = value
                            constants += value.toInt()
                        }
                    } else {
                        for (register in values.keys.toList()) if (instruction.writes(register)) values.remove(register)
                    }
                }
                constants.containsAll(PREMIXED) &&
                    instructions.any {
                        it.kind == Kind.ADD && it.subtract && it.destination == 31 && it.arithmeticImmediate == 256L
                    }
            }
        return candidates.singleOrNull()
            ?: error("Cannot uniquely identify ARM native ISAAC initialization (${candidates.size} candidates).")
    }

    private fun words(): Sequence<MacArmInstruction> =
        (0 until image.text.size step 4).asSequence().map { offset ->
            MacArmInstruction(image.text.address + offset, image.buffer.getInt(image.text.offset + offset))
        }

    private companion object {
        val SHIFTS = setOf(0 to 11, 1 to 2, 0 to 8, 1 to 16, 0 to 10, 1 to 4, 1 to 9)
        val PREMIXED =
            setOf(0x1367df5a, -0x6a26ffa7, -0x3ce9c1b5, 0x0f421ad8, -0x26d5b588, -0x5ae5c3b7, -0x3b1015e5, 0x30609119)
    }
}
