package net.rsprox.observer.nativeclient.internal

import com.github.icedland.iced.x86.Mnemonic
import com.github.icedland.iced.x86.OpKind
import com.github.icedland.iced.x86.Register
import net.rsprox.observer.nativeclient.internal.MacPointerFlow.Value

/** Architecture-specific code queries feed the same ownership proof and passive capture path. */
internal interface MacRs3Code {
    data class Site(
        val function: Long,
        val index: Int,
    )

    val receiver: Value.Argument

    fun initializer(): Long

    fun callsTo(address: Long): List<Site>

    fun references(address: Long): List<Long>

    fun vtables(method: Long): Set<Long>

    fun flow(function: Long): Flow

    fun globalStoreAfter(site: Site): Boolean

    fun isReceiver(
        function: Long,
        value: Value,
    ): Boolean = value == receiver

    interface Flow {
        fun argument(index: Int): Set<Value>

        fun allocation(
            value: Value.Returned,
            bytes: Long,
        ): Boolean

        fun stores(
            value: Value,
            alternatives: Boolean = false,
        ): List<Value>
    }
}

internal class MacX64Rs3Code(
    private val image: MacNativeImage,
) : MacRs3Code {
    private val code = MacX64Code(image)
    private val flows = HashMap<Long, Flow>()
    override val receiver = Value.Argument(Register.RDI)

    override fun initializer(): Long = code.initializer()

    override fun callsTo(address: Long): List<MacRs3Code.Site> =
        code.callsTo(address).map {
            MacRs3Code.Site(it.body.first().ip, it.index)
        }

    override fun references(address: Long): List<Long> =
        code
            .references(address)
            .filter {
                it.body[it.index].mnemonic ==
                    Mnemonic.LEA
            }.map { it.body.first().ip }
            .distinct()

    override fun vtables(method: Long): Set<Long> = image.vtables(method)

    override fun flow(function: Long): Flow =
        flows.getOrPut(function) { Flow(MacPointerFlow(image, code.body(function))) }

    override fun globalStoreAfter(site: MacRs3Code.Site): Boolean =
        code.body(site.function).drop(site.index + 1).take(5).any {
            it.mnemonic == Mnemonic.MOV && it.op0Kind == OpKind.MEMORY && it.isIPRelativeMemoryOperand
        }

    internal class Flow(
        private val flow: MacPointerFlow,
    ) : MacRs3Code.Flow {
        override fun argument(index: Int): Set<Value> = flow.register(index, Register.RDI)

        override fun allocation(
            value: Value.Returned,
            bytes: Long,
        ): Boolean {
            val index = flow.body.indexOfFirst { it.ip == value.call }
            if (index < 0 || flow.body[index].mnemonic != Mnemonic.CALL) return false
            val size =
                flow.body.subList(maxOf(0, index - 4), index).lastOrNull {
                    it.mnemonic == Mnemonic.MOV &&
                        it.op0Kind == OpKind.REGISTER &&
                        Register.getFullRegister(it.op0Register) == Register.RDI
                }
            return size?.op1Kind == OpKind.IMMEDIATE32 && size.getImmediate(1) == bytes
        }

        override fun stores(
            value: Value,
            alternatives: Boolean,
        ): List<Value> =
            flow.body.indices
                .mapNotNull { index ->
                    val instruction = flow.body[index]
                    if (instruction.mnemonic == Mnemonic.MOV &&
                        instruction.op0Kind == OpKind.MEMORY &&
                        instruction.op1Kind == OpKind.REGISTER &&
                        Register.getSize(instruction.op1Register) == 8 &&
                        flow.register(index, instruction.op1Register).let { values ->
                            values == setOf(value) ||
                                alternatives &&
                                value in values &&
                                values.all { it is Value.Returned }
                        }
                    ) {
                        flow.address(index).singleOrNull()
                    } else {
                        null
                    }
                }.distinct()
    }
}
