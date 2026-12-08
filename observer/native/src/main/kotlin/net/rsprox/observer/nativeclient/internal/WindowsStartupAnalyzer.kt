package net.rsprox.observer.nativeclient.internal

import com.github.icedland.iced.x86.Code
import com.github.icedland.iced.x86.Instruction
import com.github.icedland.iced.x86.Mnemonic
import com.github.icedland.iced.x86.OpKind
import com.github.icedland.iced.x86.Register
import com.github.icedland.iced.x86.dec.Decoder
import net.rsprox.observer.analyzeClientLayout
import net.rsprox.observer.windows.WindowsStartupPlan
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Path

/** Recognizes published mouse-hook installation state, never an elapsed startup delay. */
internal fun locateWindowsStartup(path: Path): WindowsStartupPlan =
    analyzeClientLayout {
        val image = WindowsNativeImage(path)
        val imports = image.imports
        val hookImport =
            imports.entries.singleOrNull { it.value == "SetWindowsHookExA" }?.key
                ?: error("Cannot uniquely identify the native input hook import.")
        val matches = ArrayList<WindowsStartupPlan>()
        for (function in image.functions) {
            if (function.end - function.start !in 1..MAX_WINDOW_FUNCTION_BYTES) continue
            val code = image.code(function)
            val buffer = ByteBuffer.wrap(code).order(ByteOrder.LITTLE_ENDIAN)
            // Prefilter import calls, then verify the complete candidate at instruction boundaries.
            if ((0..code.size - INDIRECT_CALL_BYTES).none { offset ->
                    code[offset] == 0xff.toByte() &&
                        code[offset + 1] == 0x15.toByte() &&
                        image.base + function.start + offset + INDIRECT_CALL_BYTES + buffer.getInt(offset + 2) ==
                        hookImport
                }
            ) {
                continue
            }
            val decoder = Decoder(64, code, image.base + function.start)
            val body = ArrayList<Instruction>()
            while (decoder.ip < image.base + function.end) {
                val instruction = decoder.decode()
                require(instruction.code != Code.INVALID) { "Invalid native window startup instruction." }
                body += instruction
            }
            val installation = body.indices.singleOrNull { api(body[it], imports) == "SetWindowsHookExA" } ?: continue
            val plan = recognizeWindowStartup(image, code, function.start, body, installation) ?: continue
            matches += plan
        }
        require(matches.size == 1) { "Cannot uniquely identify native input startup (${matches.size} candidates)." }
        matches.single()
    }

private fun recognizeWindowStartup(
    image: WindowsNativeImage,
    code: ByteArray,
    functionRva: Int,
    body: List<Instruction>,
    installation: Int,
): WindowsStartupPlan? {
    if (installation < INSTALLATION_ARGUMENT_INSTRUCTIONS || installation + 1 >= body.size) return null
    val store = body[installation + 1]
    if (store.mnemonic != Mnemonic.MOV ||
        store.op0Kind != OpKind.MEMORY ||
        !store.isIPRelativeMemoryOperand ||
        store.op1Kind != OpKind.REGISTER ||
        store.op1Register != Register.RAX
    ) {
        return null
    }
    val handleRva = store.ipRelativeMemoryAddress() - image.base
    if (handleRva !in 1..Int.MAX_VALUE.toLong() || !image.zeroInitializedPointer(handleRva.toInt())) return null

    // WH_MOUSE_LL, the executable's callback, its own module and a global hook (thread id zero).
    val thread = body[installation - 4]
    val callback = body[installation - 3]
    val module = body[installation - 2]
    val kind = body[installation - 1]
    if (!zeroes(thread, Register.R9D) ||
        callback.mnemonic != Mnemonic.LEA ||
        callback.op0Register != Register.RDX ||
        !callback.isIPRelativeMemoryOperand ||
        !image.executable((callback.ipRelativeMemoryAddress() - image.base).toInt()) ||
        module.mnemonic != Mnemonic.MOV ||
        module.op0Register != Register.R8 ||
        module.op1Register != Register.RAX ||
        kind.mnemonic != Mnemonic.LEA ||
        kind.op0Register != Register.ECX ||
        kind.op1Kind != OpKind.MEMORY ||
        kind.memoryBase != Register.R9 ||
        kind.memoryIndex != Register.NONE ||
        kind.memoryDisplacement64 != LOW_LEVEL_MOUSE_HOOK.toLong()
    ) {
        return null
    }
    if (api(body[installation - 5], image.imports) != "GetModuleHandleA" ||
        !zeroes(body[installation - 6], Register.ECX)
    ) {
        return null
    }

    val receive = body.indices.singleOrNull { api(body[it], image.imports) == "GetMessageA" } ?: return null
    if (receive <= installation + 1) return null
    val debugger = body.indices.filter { api(body[it], image.imports) == "IsDebuggerPresent" }
    if (debugger.isNotEmpty()) {
        // The guard must branch past installation, with no intervening call or argument mutation.
        if (debugger.singleOrNull() != installation - GUARDED_INSTALLATION_INSTRUCTIONS) return null
        val test = body[installation - 8]
        val branch = body[installation - 7]
        if (test.mnemonic != Mnemonic.TEST ||
            test.op0Register != Register.EAX ||
            test.op1Register != Register.EAX ||
            branch.mnemonic != Mnemonic.JNE ||
            branch.op0Kind != OpKind.NEAR_BRANCH64 ||
            branch.nearBranchTarget !in store.nextIP..body[receive].ip
        ) {
            return null
        }
    }
    val prefixStart = body[maxOf(0, installation - GUARDED_INSTALLATION_INSTRUCTIONS)].ip
    val prefixEnd = body[receive].nextIP
    val first = (prefixStart - image.base - functionRva).toInt()
    val last = (prefixEnd - image.base - functionRva).toInt()
    return WindowsStartupPlan(
        handleRva = handleRva,
        codeRva = prefixStart - image.base,
        code = code.copyOfRange(first, last),
        imageSize = image.imageSize,
        timestamp = image.timestamp,
    )
}

private fun api(
    instruction: Instruction,
    imports: Map<Long, String>,
): String? =
    if (instruction.mnemonic == Mnemonic.CALL &&
        instruction.op0Kind == OpKind.MEMORY &&
        instruction.isIPRelativeMemoryOperand
    ) {
        imports[instruction.ipRelativeMemoryAddress()]
    } else {
        null
    }

private fun zeroes(
    instruction: Instruction,
    register: Int,
): Boolean =
    instruction.mnemonic == Mnemonic.XOR &&
        instruction.op0Kind == OpKind.REGISTER &&
        instruction.op1Kind == OpKind.REGISTER &&
        instruction.op0Register == register &&
        instruction.op1Register == register

private const val MAX_WINDOW_FUNCTION_BYTES = 64 * 1024
private const val INDIRECT_CALL_BYTES = 6
private const val INSTALLATION_ARGUMENT_INSTRUCTIONS = 6
private const val GUARDED_INSTALLATION_INSTRUCTIONS = 9
private const val LOW_LEVEL_MOUSE_HOOK = 14
