package net.rsprox.observer.hdos.internal

import net.rsprox.observer.IsaacState
import net.rsprox.observer.jvm.CipherLayout
import net.rsprox.observer.jvm.ScalarField
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Type
import org.objectweb.asm.tree.AbstractInsnNode
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.FieldInsnNode
import org.objectweb.asm.tree.FieldNode
import org.objectweb.asm.tree.InsnList
import org.objectweb.asm.tree.InsnNode
import org.objectweb.asm.tree.JumpInsnNode
import org.objectweb.asm.tree.LabelNode
import org.objectweb.asm.tree.LdcInsnNode
import org.objectweb.asm.tree.MethodInsnNode
import org.objectweb.asm.tree.MethodNode
import org.objectweb.asm.tree.TypeInsnNode
import org.objectweb.asm.tree.VarInsnNode
import java.util.Random

/** Executes only a bounded, isolated integer round. Never initializes or loads client code. */
internal object HdosCipherVerifier {
    private const val ISOLATED = "net/rsprox/observer/hdos/VerifiedRound"
    private const val BUDGET_FIELD = "verificationBudget"
    private const val BRANCH_BUDGET = 32_768
    private const val WORDS = 256
    private const val VERIFICATION_SAMPLES = 16
    private const val VERIFICATION_RANDOM_SEED = 0x48444f53L

    fun layout(
        node: ClassNode,
        constantGetter: (String, String, String) -> Boolean,
    ): CipherLayout? {
        val arrays = node.fields.filter { it.access and Opcodes.ACC_STATIC == 0 && it.desc == "[I" }
        val scalars = node.fields.filter { it.access and Opcodes.ACC_STATIC == 0 && it.desc == "I" }
        for (method in node.methods) {
            if (method.access and Opcodes.ACC_STATIC != 0 ||
                method.desc != "()V" ||
                method.name.startsWith('<')
            ) {
                continue
            }
            if (method.instructions.count { it.opcode == Opcodes.IXOR } < 4) continue
            for (guard in 0..1) {
                val type = isolate(node, method, constantGetter, guard) ?: continue
                val used = method.instructions.filterIsInstance<FieldInsnNode>().mapTo(HashSet()) { it.name }
                val remaining = scalars.singleOrNull { it.name !in used } ?: continue
                val active = scalars.filter { it != remaining }
                val matches = ArrayList<CipherLayout>()
                for (memory in arrays) {
                    val results = arrays.single { it != memory }
                    for (a in active) {
                        for (b in active.filter { it != a }) {
                            val c = active.single { it != a && it != b }
                            val layout =
                                CipherLayout(
                                    node.name,
                                    memory.name,
                                    results.name,
                                    ScalarField(a.name, 1),
                                    ScalarField(b.name, 1),
                                    ScalarField(c.name, 1),
                                    ScalarField(remaining.name, 1),
                                )
                            if (verify(type, layout)) matches.add(layout)
                        }
                    }
                }
                val layout = matches.singleOrNull() ?: continue
                // Verify the output accessor's reverse consumption, independently of method names or dummy parameters.
                val accessor =
                    node.methods.any { next ->
                        val fields = next.instructions.filterIsInstance<FieldInsnNode>()
                        next.desc.endsWith(")I") &&
                            next.access and Opcodes.ACC_STATIC == 0 &&
                            fields.any { it.opcode == Opcodes.GETFIELD && it.name == layout.results } &&
                            fields.any { it.opcode == Opcodes.PUTFIELD && it.name == layout.remaining.name } &&
                            next.instructions.any { it.opcode == Opcodes.ISUB } &&
                            next.instructions.any { it.opcode == Opcodes.IALOAD }
                    }
                if (accessor) return layout
            }
        }
        return null
    }

    private fun verify(
        type: Class<*>,
        layout: CipherLayout,
    ): Boolean {
        val random = Random(VERIFICATION_RANDOM_SEED)
        val instance = type.getConstructor().newInstance()
        val fields = type.fields.associateBy { it.name }
        val round = type.getMethod("round")
        repeat(VERIFICATION_SAMPLES) {
            val reference =
                IsaacState(
                    IntArray(WORDS) { random.nextInt() },
                    IntArray(WORDS) { random.nextInt() },
                    random.nextInt(),
                    random.nextInt(),
                    random.nextInt(),
                    0,
                )
            fields.getValue(layout.memory).set(instance, reference.memory.copyOf())
            fields.getValue(layout.results).set(instance, reference.results.copyOf())
            fields.getValue(layout.accumulator.name).setInt(instance, reference.accumulator)
            fields.getValue(layout.lastResult.name).setInt(instance, reference.lastResult)
            fields.getValue(layout.counter.name).setInt(instance, reference.counter)
            fields.getValue(layout.remaining.name).setInt(instance, WORDS)
            fields.getValue(BUDGET_FIELD).setInt(instance, BRANCH_BUDGET)
            try {
                round.invoke(instance)
            } catch (_: ReflectiveOperationException) {
                return false
            }
            repeat(WORDS) { reference.nextInt() }
            if (!(fields.getValue(layout.memory).get(instance) as IntArray).contentEquals(reference.memory) ||
                !(fields.getValue(layout.results).get(instance) as IntArray).contentEquals(reference.results) ||
                fields.getValue(layout.accumulator.name).getInt(instance) != reference.accumulator ||
                fields.getValue(layout.lastResult.name).getInt(instance) != reference.lastResult ||
                fields.getValue(layout.counter.name).getInt(instance) != reference.counter ||
                fields.getValue(layout.remaining.name).getInt(instance) != WORDS
            ) {
                return false
            }
        }
        return true
    }

    private fun isolate(
        source: ClassNode,
        method: MethodNode,
        constantGetter: (String, String, String) -> Boolean,
        guard: Int,
    ): Class<*>? {
        if (method.tryCatchBlocks.isNotEmpty() || method.instructions.size() > 4096) return null
        val labels = method.instructions.filterIsInstance<LabelNode>().associateWith { LabelNode() }
        val round = MethodNode(Opcodes.ACC_PUBLIC, "round", "()V", null, null)
        for (instruction in method.instructions) {
            if (instruction.opcode < 0 && instruction !is LabelNode) continue
            val copy: AbstractInsnNode =
                when (instruction) {
                    is FieldInsnNode -> {
                        if (instruction.owner != source.name ||
                            instruction.desc !in setOf("I", "[I") ||
                            instruction.opcode !in setOf(Opcodes.GETFIELD, Opcodes.PUTFIELD)
                        ) {
                            return null
                        }
                        FieldInsnNode(instruction.opcode, ISOLATED, instruction.name, instruction.desc)
                    }
                    is MethodInsnNode -> {
                        if (instruction.opcode != Opcodes.INVOKESTATIC ||
                            Type.getArgumentTypes(instruction.desc).isNotEmpty() ||
                            !constantGetter(instruction.owner, instruction.name, instruction.desc)
                        ) {
                            return null
                        }
                        val returnType = Type.getReturnType(instruction.desc)
                        if (returnType.sort in setOf(Type.OBJECT, Type.ARRAY)) {
                            if (guard == 0) InsnNode(Opcodes.ACONST_NULL) else LdcInsnNode("verification guard")
                        } else {
                            InsnNode(Opcodes.ICONST_0 + guard)
                        }
                    }
                    is LdcInsnNode -> {
                        if (instruction.cst !is Int) return null
                        instruction.clone(labels)
                    }
                    is LabelNode -> labels.getValue(instruction)
                    else -> {
                        if (instruction.opcode !in ALLOWED) return null
                        instruction.clone(labels)
                    }
                }
            if (copy is JumpInsnNode) round.instructions.add(budget())
            round.instructions.add(copy)
        }
        val isolated =
            ClassNode().apply {
                version = Opcodes.V11
                access = Opcodes.ACC_PUBLIC or Opcodes.ACC_FINAL
                name = ISOLATED
                superName = "java/lang/Object"
                source.fields.filter { it.access and Opcodes.ACC_STATIC == 0 && it.desc in setOf("I", "[I") }.forEach {
                    fields.add(FieldNode(Opcodes.ACC_PUBLIC, it.name, it.desc, null, null))
                }
                fields.add(FieldNode(Opcodes.ACC_PUBLIC, BUDGET_FIELD, "I", null, null))
                methods.add(round)
                methods.add(
                    MethodNode(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null).apply {
                        instructions.add(VarInsnNode(Opcodes.ALOAD, 0))
                        instructions.add(
                            MethodInsnNode(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false),
                        )
                        instructions.add(InsnNode(Opcodes.RETURN))
                    },
                )
            }
        val writer = ClassWriter(ClassWriter.COMPUTE_FRAMES or ClassWriter.COMPUTE_MAXS)
        isolated.accept(writer)
        val bytes = writer.toByteArray()
        return object : ClassLoader(HdosCipherVerifier::class.java.classLoader) {
            fun create(): Class<*> = defineClass(null, bytes, 0, bytes.size)
        }.create()
    }

    private fun budget(): InsnList =
        InsnList().apply {
            val proceed = LabelNode()
            add(VarInsnNode(Opcodes.ALOAD, 0))
            add(InsnNode(Opcodes.DUP))
            add(FieldInsnNode(Opcodes.GETFIELD, ISOLATED, BUDGET_FIELD, "I"))
            add(InsnNode(Opcodes.ICONST_1))
            add(InsnNode(Opcodes.ISUB))
            add(InsnNode(Opcodes.DUP_X1))
            add(FieldInsnNode(Opcodes.PUTFIELD, ISOLATED, BUDGET_FIELD, "I"))
            add(JumpInsnNode(Opcodes.IFGT, proceed))
            add(TypeInsnNode(Opcodes.NEW, "java/lang/IllegalStateException"))
            add(InsnNode(Opcodes.DUP))
            add(MethodInsnNode(Opcodes.INVOKESPECIAL, "java/lang/IllegalStateException", "<init>", "()V", false))
            add(InsnNode(Opcodes.ATHROW))
            add(proceed)
        }

    private val ALLOWED =
        setOf(
            Opcodes.NOP,
            Opcodes.ACONST_NULL,
            Opcodes.ICONST_M1,
            Opcodes.ICONST_0,
            Opcodes.ICONST_1,
            Opcodes.ICONST_2,
            Opcodes.ICONST_3,
            Opcodes.ICONST_4,
            Opcodes.ICONST_5,
            Opcodes.BIPUSH,
            Opcodes.SIPUSH,
            Opcodes.ILOAD,
            Opcodes.ALOAD,
            Opcodes.ISTORE,
            Opcodes.ASTORE,
            Opcodes.IALOAD,
            Opcodes.IASTORE,
            Opcodes.POP,
            Opcodes.DUP,
            Opcodes.DUP_X1,
            Opcodes.DUP_X2,
            Opcodes.SWAP,
            Opcodes.IADD,
            Opcodes.ISUB,
            Opcodes.IMUL,
            Opcodes.INEG,
            Opcodes.ISHL,
            Opcodes.ISHR,
            Opcodes.IUSHR,
            Opcodes.IAND,
            Opcodes.IOR,
            Opcodes.IXOR,
            Opcodes.IINC,
            Opcodes.IFEQ,
            Opcodes.IFNE,
            Opcodes.IFLT,
            Opcodes.IFGE,
            Opcodes.IFGT,
            Opcodes.IFLE,
            Opcodes.IF_ICMPEQ,
            Opcodes.IF_ICMPNE,
            Opcodes.IF_ICMPLT,
            Opcodes.IF_ICMPGE,
            Opcodes.IF_ICMPGT,
            Opcodes.IF_ICMPLE,
            Opcodes.GOTO,
            Opcodes.IFNULL,
            Opcodes.IFNONNULL,
            Opcodes.RETURN,
        )
}
