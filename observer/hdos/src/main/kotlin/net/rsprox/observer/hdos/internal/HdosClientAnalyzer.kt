package net.rsprox.observer.hdos.internal

import net.rsprox.observer.jvm.CipherLayout
import net.rsprox.observer.jvm.ClientPlan
import net.rsprox.observer.jvm.FieldAnchor
import org.objectweb.asm.ClassReader
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Type
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.FieldInsnNode
import org.objectweb.asm.tree.FieldNode
import java.io.IOException
import java.nio.file.Path
import java.util.jar.JarFile

/** Recognition uses arithmetic and type relationships, never build-specific obfuscated names. */
internal object HdosClientAnalyzer {
    private data class Shape(
        val name: String,
        val interfaces: List<String>,
        val fields: List<FieldNode>,
    )

    fun analyze(path: Path): ClientPlan =
        JarFile(path.toFile()).use { jar ->
            val shapes = HashMap<String, Shape>()
            val candidates = ArrayList<ClassNode>()
            var count = 0
            for (entry in jar.entries()) {
                require(++count <= MAX_ENTRIES) { "HDOS archive has too many entries." }
                if (!entry.name.endsWith(".class")) continue
                val bytes = jar.getInputStream(entry).use { it.readNBytes(MAX_CLASS_BYTES + 1) }
                require(bytes.size <= MAX_CLASS_BYTES) { "HDOS class is too large." }
                val node = ClassNode()
                ClassReader(bytes).accept(node, ClassReader.SKIP_CODE or ClassReader.SKIP_DEBUG)
                shapes[node.name] = Shape(node.name, node.interfaces.toList(), node.fields.toList())
                val fields = node.fields.filter { it.access and Opcodes.ACC_STATIC == 0 }
                if (fields.count { it.desc == "[I" } != 2 || fields.count { it.desc == "I" } != 4) continue
                node.methods.clear()
                node.fields.clear()
                ClassReader(bytes).accept(node, ClassReader.SKIP_DEBUG)
                if (node.methods.none { method ->
                        method.name == "<init>" &&
                            org.objectweb.asm.Type.getArgumentTypes(method.desc).any {
                                it.descriptor == "[I"
                            }
                    }
                ) {
                    continue
                }
                candidates.add(node)
            }
            val layouts =
                candidates.mapNotNull { candidate ->
                    HdosCipherVerifier.layout(candidate) { owner, name, descriptor ->
                        val entry = jar.getJarEntry("$owner.class") ?: return@layout false
                        val node = ClassNode()
                        ClassReader(jar.getInputStream(entry).use { it.readNBytes(MAX_CLASS_BYTES + 1) })
                            .accept(node, ClassReader.SKIP_DEBUG)
                        val method =
                            node.methods.singleOrNull { it.name == name && it.desc == descriptor }
                                ?: return@layout false
                        val code = method.instructions.filter { it.opcode >= 0 }
                        code.size == 2 &&
                            code[0] is FieldInsnNode &&
                            code[0].opcode == Opcodes.GETSTATIC &&
                            (code[0] as FieldInsnNode).desc == Type.getReturnType(descriptor).descriptor &&
                            code[1].opcode in setOf(Opcodes.IRETURN, Opcodes.ARETURN)
                    }
                }
            val cipher = layouts.singleOrNull() ?: throw IOException("HDOS ISAAC layout was not uniquely verified.")
            ClientPlan(cipher, null, null, null, null, roots(shapes, cipher))
        }

    private fun roots(
        shapes: Map<String, Shape>,
        cipher: CipherLayout,
    ): List<FieldAnchor> {
        val root = checkNotNull(shapes[cipher.className])
        var frontier = setOf(cipher.className) + root.interfaces
        val seen = HashSet<String>()
        val roots = LinkedHashSet<FieldAnchor>()
        repeat(MAX_ROOT_DEPTH) {
            val next = HashSet<String>()
            val descriptors = frontier.mapTo(HashSet()) { "L$it;" }
            for (shape in shapes.values) {
                for (field in shape.fields) {
                    if (field.desc !in descriptors) continue
                    if (field.access and Opcodes.ACC_STATIC != 0) {
                        roots.add(FieldAnchor(shape.name, field.name, field.desc, 1))
                    } else if (shape.name !in seen) {
                        next.add(shape.name)
                        next.addAll(shape.interfaces)
                    }
                }
            }
            seen.addAll(frontier)
            frontier = next - seen
        }
        require(roots.size in 2..MAX_ROOTS) { "HDOS packet-buffer roots were not uniquely recognized." }
        return roots.sortedWith(compareBy({ it.owner }, { it.name }))
    }

    private const val MAX_ENTRIES = 30_000
    private const val MAX_CLASS_BYTES = 4 * 1024 * 1024
    private const val MAX_ROOT_DEPTH = 4
    private const val MAX_ROOTS = 16
}
