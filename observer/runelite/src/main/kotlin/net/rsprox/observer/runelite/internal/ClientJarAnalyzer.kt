package net.rsprox.observer.runelite.internal

import net.rsprox.observer.IsaacState
import net.rsprox.observer.jvm.CipherLayout
import net.rsprox.observer.jvm.ClientPlan
import net.rsprox.observer.jvm.FieldAnchor
import net.rsprox.observer.jvm.ScalarField
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Opcodes.ACC_STATIC
import org.objectweb.asm.Opcodes.ALOAD
import org.objectweb.asm.Opcodes.ARETURN
import org.objectweb.asm.Opcodes.GETSTATIC
import org.objectweb.asm.Opcodes.ILOAD
import org.objectweb.asm.Opcodes.IMUL
import org.objectweb.asm.Opcodes.IRETURN
import org.objectweb.asm.Opcodes.ISTORE
import org.objectweb.asm.Type
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.FieldInsnNode
import org.objectweb.asm.tree.IntInsnNode
import org.objectweb.asm.tree.InvokeDynamicInsnNode
import org.objectweb.asm.tree.LdcInsnNode
import org.objectweb.asm.tree.MethodInsnNode
import java.io.IOException
import java.lang.reflect.Method
import java.lang.reflect.Modifier
import java.math.BigInteger
import java.nio.file.Path
import java.util.jar.JarFile

/** Resolves obfuscated fields from the actual client artifact, then verifies their semantics. */
internal object ClientJarAnalyzer {
    private const val VERIFICATION_OUTPUT_COUNT = 1_024

    // Arbitrary, repeatable inputs shared by the implementation under test and the reference.
    private val verificationSeed = intArrayOf(0x10203040, 0x50607080, -17, 1_234_567)
    private val stateVerificationSeeds =
        listOf(
            intArrayOf(0, 0, 0, 0),
            intArrayOf(1, -17, Int.MIN_VALUE, 42),
            intArrayOf(1_234_567, -1, 93, 911),
        )

    fun analyze(path: Path): ClientPlan =
        JarFile(path.toFile()).use { jar ->
            var client: ClassNode? = null
            var cipher: ClassNode? = null
            var count = 0
            for (entry in jar.entries()) {
                require(++count <= 30_000) { "Client archive has too many entries." }
                if (!entry.name.endsWith(".class")) continue
                val bytes = jar.getInputStream(entry).use { it.readNBytes(4 * 1024 * 1024 + 1) }
                require(bytes.size <= 4 * 1024 * 1024) { "Client class is too large." }
                val node = ClassNode().also { ClassReader(bytes).accept(it, 0) }
                if (node.name == "client") client = node
                val fields = node.fields.filter { it.access and ACC_STATIC == 0 }
                if (fields.size != 6 ||
                    fields.count { it.desc == "[I" } != 2 ||
                    fields.count { it.desc == "I" } != 4
                ) {
                    continue
                }
                val golden =
                    node.methods.any { method ->
                        method.instructions.any {
                            it is LdcInsnNode &&
                                it.cst == 0x9e3779b9.toInt()
                        }
                    }
                if (golden) {
                    check(cipher == null) { "Ambiguous ISAAC implementation." }
                    cipher = node
                }
            }
            val root = checkNotNull(client) { "Game client class is missing." }
            ClientPlan(
                layout(checkNotNull(cipher) { "ISAAC implementation was not recognized." }),
                accessor(root, "getWorld", "()I"),
                accessor(root, "getWorldType", "()Ljava/util/EnumSet;"),
                accessor(root, "getGameState", "()Lnet/runelite/api/GameState;"),
                if (root.methods.any { it.name == "getWorldHost" }) {
                    accessor(
                        root,
                        "getWorldHost",
                        "()Ljava/lang/String;",
                    )
                } else {
                    null
                },
            )
        }

    private fun accessor(
        client: ClassNode,
        name: String,
        descriptor: String,
        depth: Int = 0,
    ): FieldAnchor {
        require(depth <= 2)
        val method =
            client.methods.singleOrNull { it.name == name && it.desc == descriptor }
                ?: throw IOException("Client accessor $name is unavailable.")
        val code = method.instructions.filter { it.opcode >= 0 }
        val conversionOwner =
            when {
                descriptor.contains("EnumSet") -> "net/runelite/api/WorldType"
                descriptor.contains("GameState") -> "net/runelite/api/GameState"
                else -> null
            }
        if (code.firstOrNull()?.opcode == ALOAD && conversionOwner != null) {
            val calls = code.filterIsInstance<MethodInsnNode>()
            require(calls.size == 2 && calls[0].owner == client.name && calls[0].desc == "()I")
            require(calls[1].owner == conversionOwner && calls[1].name in listOf("of", "fromMask"))
            require(code.last().opcode == ARETURN)
            require(code.all { it is MethodInsnNode || it.opcode in listOf(ALOAD, ISTORE, ILOAD, ARETURN) })
            return accessor(client, calls[0].name, calls[0].desc, depth + 1)
        }
        val field = code.firstOrNull() as? FieldInsnNode ?: throw IOException("Unsupported client accessor $name.")
        require(field.opcode == GETSTATIC && field.desc == if (name == "getWorldHost") "Ljava/lang/String;" else "I")
        var position = 1
        var multiplier = 1
        if (code.getOrNull(1) is LdcInsnNode && code.getOrNull(2)?.opcode == IMUL) {
            multiplier = (code[1] as LdcInsnNode).cst as Int
            position = 3
        }
        if (conversionOwner != null) {
            val call = code[position++] as? MethodInsnNode ?: throw IOException("Unsupported client conversion.")
            require(
                call.owner == conversionOwner && call.name in listOf("of", "fromMask") && call.desc.startsWith("(I)"),
            )
        }
        require(
            code.size == position + 1 && code[position].opcode == if (descriptor.endsWith("I")) IRETURN else ARETURN,
        )
        return FieldAnchor(field.owner, field.name, field.desc, multiplier)
    }

    private fun layout(node: ClassNode): CipherLayout {
        val type = isolate(node)
        val constructor = type.getDeclaredConstructor(IntArray::class.java).also { it.isAccessible = true }
        val selected =
            type.declaredMethods
                .asSequence()
                .flatMap { method ->
                    arguments(method, node).asSequence().map { method to it }
                }.firstOrNull { (method, arguments) ->
                    method.isAccessible = true
                    try {
                        val instance = constructor.newInstance(verificationSeed.copyOf())
                        val reference = IsaacState.seeded(verificationSeed)
                        (0 until VERIFICATION_OUTPUT_COUNT).all {
                            next(method, instance, arguments) == reference.nextInt()
                        }
                    } catch (_: ReflectiveOperationException) {
                        false
                    }
                } ?: throw IOException("ISAAC algorithm verification failed.")
        val fields = type.declaredFields.onEach { it.isAccessible = true }
        val scalarValues =
            fields
                .filter {
                    it.type == Int::class.javaPrimitiveType
                }.associateWith { ArrayList<Pair<Int, IntArray>>() }
        val arrayMatches =
            fields.filter { it.type == IntArray::class.java }.associateWith {
                booleanArrayOf(
                    true,
                    true,
                )
            }
        for (seed in stateVerificationSeeds) {
            val instance = constructor.newInstance(seed.copyOf())
            val reference = IsaacState.seeded(seed)
            repeat(1025) { index ->
                if (index in listOf(0, 1, 255, 256, 257, 1024)) {
                    scalarValues.forEach { (field, values) ->
                        values +=
                            field.getInt(instance) to
                            intArrayOf(
                                reference.accumulator,
                                reference.lastResult,
                                reference.counter,
                                reference.remaining,
                            )
                    }
                    arrayMatches.forEach { (field, matches) ->
                        val actual = field.get(instance) as IntArray
                        matches[0] = matches[0] && actual.contentEquals(reference.memory)
                        matches[1] = matches[1] && actual.contentEquals(reference.results)
                    }
                }
                check(next(selected.first, instance, selected.second) == reference.nextInt()) {
                    "ISAAC verification disagreed for another seed."
                }
            }
        }

        fun array(role: Int): String =
            arrayMatches
                .filterValues { it[role] }
                .keys
                .single()
                .name

        fun scalar(role: Int): ScalarField {
            val matches =
                scalarValues.mapNotNull { (field, samples) ->
                    val sample = samples.firstOrNull { it.first and 1 != 0 } ?: return@mapNotNull null
                    val multiplier = sample.second[role] * inverse(sample.first)
                    if (multiplier and 1 == 0 ||
                        samples.any { it.first * multiplier != it.second[role] }
                    ) {
                        null
                    } else {
                        ScalarField(field.name, multiplier)
                    }
                }
            return matches.singleOrNull() ?: throw IOException("ISAAC scalar layout is ambiguous.")
        }
        return CipherLayout(node.name, array(0), array(1), scalar(0), scalar(1), scalar(2), scalar(3))
    }

    private fun inverse(value: Int): Int =
        BigInteger.valueOf(value.toLong() and 0xffff_ffffL).modInverse(BigInteger.ONE.shiftLeft(32)).toInt()

    private fun next(
        method: Method,
        instance: Any,
        arguments: Array<Any?>,
    ): Int {
        val values = arguments.copyOf()
        if (Modifier.isStatic(method.modifiers)) values[0] = instance
        return method.invoke(if (Modifier.isStatic(method.modifiers)) null else instance, *values) as Int
    }

    private fun arguments(
        method: Method,
        node: ClassNode,
    ): List<Array<Any?>> {
        if (method.returnType != Int::class.javaPrimitiveType) return emptyList()
        val receiver = if (Modifier.isStatic(method.modifiers)) 1 else 0
        if (receiver == 1 && method.parameterTypes.firstOrNull() != method.declaringClass) return emptyList()
        if (method.parameterCount == receiver) return listOf(arrayOfNulls(receiver))
        if (method.parameterCount != receiver + 1) return emptyList()
        val kind = method.parameterTypes[receiver]
        if (kind !in
            listOf(Byte::class.javaPrimitiveType, Short::class.javaPrimitiveType, Int::class.javaPrimitiveType)
        ) {
            return emptyList()
        }
        val constants = linkedSetOf(0, 1, -1, Int.MIN_VALUE, Int.MAX_VALUE)
        node.methods
            .single {
                it.name == method.name &&
                    it.desc ==
                    Type.getMethodDescriptor(
                        method,
                    )
            }.instructions
            .forEach {
                val value =
                    when (it) {
                        is LdcInsnNode -> it.cst as? Int
                        is IntInsnNode -> it.operand
                        else -> null
                    }
                if (value != null) {
                    constants += value
                    constants += value + 1
                    constants += value - 1
                }
            }
        require(constants.size <= 256)
        return constants.map { value ->
            val argument: Any =
                when (kind) {
                    Byte::class.javaPrimitiveType -> value.toByte()
                    Short::class.javaPrimitiveType -> value.toShort()
                    else -> value
                }
            if (receiver == 1) arrayOf(null, argument) else arrayOf(argument)
        }
    }

    private fun isolate(node: ClassNode): Class<*> {
        require(node.superName == "java/lang/Object")
        val receiver = "L${node.name};"
        // Some clients keep the live generator in a static method with an explicit cipher receiver.
        val needed =
            node.methods
                .filter {
                    val ownsReceiver =
                        it.access and ACC_STATIC == 0 ||
                            Type.getArgumentTypes(it.desc).firstOrNull()?.descriptor == receiver
                    ownsReceiver && !it.desc.replace(receiver, "").contains('L')
                }.mapTo(HashSet()) { it.name + it.desc }
        do {
            var changed = false
            node.methods.filter { it.name + it.desc in needed }.forEach { method ->
                method.instructions.filterIsInstance<MethodInsnNode>().filter { it.owner == node.name }.forEach {
                    changed =
                        needed.add(it.name + it.desc) ||
                        changed
                }
            }
        } while (changed)
        node.methods.removeIf { it.name + it.desc !in needed }
        node.fields.removeIf { it.access and ACC_STATIC != 0 }
        node.interfaces.clear()
        node.methods.forEach { method ->
            method.instructions.filterIsInstance<MethodInsnNode>().forEach { call ->
                if (call.owner != node.name && call.desc.startsWith("(Ljava/lang/Throwable;Ljava/lang/String;)")) {
                    call.owner = Type.getInternalName(ClientJarAnalyzer::class.java)
                    call.name = "wrap"
                    call.desc = "(Ljava/lang/Throwable;Ljava/lang/String;)Ljava/lang/RuntimeException;"
                } else {
                    require(
                        call.owner == node.name ||
                            call.owner == "java/lang/System" &&
                            call.name == "arraycopy" ||
                            call.owner == "java/lang/StringBuilder" &&
                            call.name in listOf("<init>", "append", "toString") ||
                            call.owner in
                            listOf(
                                "java/lang/Object",
                                "java/lang/IllegalStateException",
                                "java/lang/RuntimeException",
                            ) &&
                            call.name == "<init>",
                    ) { "Unsupported ISAAC dependency: ${call.owner}.${call.name}." }
                }
            }
            require(
                method.instructions.none {
                    it is InvokeDynamicInsnNode ||
                        it is FieldInsnNode &&
                        it.owner != node.name
                },
            )
        }
        val writer =
            object : ClassWriter(COMPUTE_FRAMES) {
                override fun getCommonSuperClass(
                    type1: String,
                    type2: String,
                ): String =
                    if (type1 ==
                        type2
                    ) {
                        type1
                    } else {
                        "java/lang/Object"
                    }
            }
        node.accept(writer)
        val bytes = writer.toByteArray()
        return object : ClassLoader(ClientJarAnalyzer::class.java.classLoader) {
            fun create(): Class<*> = defineClass(null, bytes, 0, bytes.size)
        }.create()
    }

    @JvmStatic
    fun wrap(
        cause: Throwable,
        context: String,
    ): RuntimeException = RuntimeException(context, cause)
}
