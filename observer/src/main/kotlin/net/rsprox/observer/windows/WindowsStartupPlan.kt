package net.rsprox.observer.windows

import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Read-only evidence that a native client's input-hook startup has passed its debugger check. */
public class WindowsStartupPlan(
    private val handleRva: Long,
    private val codeRva: Long,
    code: ByteArray,
    private val imageSize: Int,
    private val timestamp: Int,
) {
    private val code = code.copyOf()

    init {
        require(imageSize > 0)
        require(handleRva > 0 && handleRva % Long.SIZE_BYTES == 0L && handleRva <= imageSize.toLong() - Long.SIZE_BYTES)
        require(
            codeRva > 0 &&
                code.isNotEmpty() &&
                code.size <= MAX_CODE_BYTES &&
                codeRva <= imageSize.toLong() - code.size,
        )
    }

    /** Addresses passed to [read] are relative to the main executable's actual mapped base. */
    internal fun ready(read: (Long, Int) -> ByteArray): Boolean {
        val dos = ByteBuffer.wrap(read(0, DOS_HEADER_BYTES)).order(ByteOrder.LITTLE_ENDIAN)
        require(dos.short.toInt() and 65535 == 0x5a4d) { "The running client has no DOS header." }
        val pe = dos.getInt(0x3c)
        require(pe in DOS_HEADER_BYTES..minOf(MAX_HEADER_OFFSET, imageSize - PE_HEADER_BYTES))
        val header = ByteBuffer.wrap(read(pe.toLong(), PE_HEADER_BYTES)).order(ByteOrder.LITTLE_ENDIAN)
        require(
            header.getInt(0) == 0x4550 &&
                header.getShort(4).toInt() and 65535 == 0x8664 &&
                header.getInt(8) == timestamp &&
                header.getShort(24).toInt() and 65535 == 0x20b &&
                header.getInt(24 + 56) == imageSize,
        ) { "The running executable differs from the analyzed native client." }
        require(read(codeRva, code.size).contentEquals(code)) { "The running client's input startup code differs." }
        val handle = ByteBuffer.wrap(read(handleRva, Long.SIZE_BYTES)).order(ByteOrder.LITTLE_ENDIAN).long
        return handle != 0L
    }

    private companion object {
        const val DOS_HEADER_BYTES = 64
        const val PE_HEADER_BYTES = 84
        const val MAX_HEADER_OFFSET = 1024 * 1024
        const val MAX_CODE_BYTES = 64 * 1024
    }
}
