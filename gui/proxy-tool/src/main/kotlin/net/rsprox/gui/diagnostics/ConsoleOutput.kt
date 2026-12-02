package net.rsprox.gui.diagnostics

import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.core.LogEvent
import org.apache.logging.log4j.core.Logger
import org.apache.logging.log4j.core.LoggerContext
import org.apache.logging.log4j.core.StringLayout
import org.apache.logging.log4j.core.appender.AbstractAppender
import org.apache.logging.log4j.core.appender.ConsoleAppender
import org.apache.logging.log4j.core.config.Property
import java.io.InputStream
import java.io.OutputStream
import java.io.PrintStream
import java.nio.ByteBuffer
import java.nio.CharBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction

internal object ApplicationConsole {
    val output = ConsoleOutput()
    private val stdout = System.out
    private val stderr = System.err

    fun install() {
        val defaultContext = LogManager.getContext(false) as LoggerContext
        val appContext = (LogManager.getLogger(ApplicationConsole::class.java) as Logger).context
        for (context in setOf(defaultContext, appContext)) {
            attachLogConsole(context, stdout, output)
        }
        System.setOut(tee(stdout, streamCharset("stdout")))
        System.setErr(tee(stderr, streamCharset("stderr")))
    }

    fun forwardChild(
        input: InputStream,
        error: Boolean,
    ) {
        val terminal = if (error) stderr else stdout
        val charset =
            System.getProperty("native.encoding")?.let(Charset::forName)
                ?: streamCharset(if (error) "stderr" else "stdout")
        val fallback = charset.takeUnless { it == Charsets.UTF_8 }
        ConsoleTee(terminal, output, Charsets.UTF_8, fallback).use { input.copyTo(it) }
    }

    private fun streamCharset(name: String): Charset {
        val encoding = System.getProperty("$name.encoding") ?: System.getProperty("sun.$name.encoding")
        return encoding?.let(Charset::forName) ?: Charset.defaultCharset()
    }

    private fun tee(
        stream: PrintStream,
        charset: Charset,
    ): PrintStream = PrintStream(ConsoleTee(stream, output, charset), true, charset)
}

internal fun attachLogConsole(
    context: LoggerContext,
    terminal: PrintStream,
    output: ConsoleOutput,
) {
    val configuration = context.configuration
    val console = configuration.appenders["Console"] as? ConsoleAppender ?: return
    val layout = console.layout as? StringLayout ?: return
    val capture = ConsoleTextCapture(output)
    val mirror =
        object : AbstractAppender(
            "RSProxConsole",
            console.filter,
            layout,
            console.ignoreExceptions(),
            Property.EMPTY_ARRAY,
        ) {
            override fun append(event: LogEvent) {
                val message = layout.toSerializable(event)
                capture.append(message)
                terminal.write(message.toByteArray(layout.charset))
                terminal.flush()
            }
        }
    mirror.start()
    configuration.addAppender(mirror)
    for (logger in configuration.loggers.values + configuration.rootLogger) {
        if (logger.appenders[console.name] !== console) continue
        val ref = logger.appenderRefs.firstOrNull { it.ref == console.name }
        logger.removeAppender(console.name)
        logger.addAppender(mirror, ref?.level, ref?.filter)
    }
    context.updateLoggers()
}

internal class ConsoleOutput(
    private val capacity: Int = 512_000,
) {
    private val text = StringBuilder()
    private var startOffset = 0L

    @Synchronized
    fun append(chunk: CharSequence) {
        text.append(chunk)
        if (text.length > capacity) {
            // Drop old text in batches so new lines don't shift the entire history every time.
            val overflow = text.length - capacity
            val cutoff = overflow + capacity / 8
            val newline = text.lastIndexOf("\n", cutoff - 1)
            var removed = if (newline >= overflow - 1) newline + 1 else cutoff
            if (text[removed].isLowSurrogate() && text[removed - 1].isHighSurrogate()) removed++
            text.delete(0, removed)
            startOffset += removed
        }
    }

    @Synchronized
    fun readAfter(offset: Long): Update {
        val from = (offset - startOffset).coerceIn(0L, text.length.toLong()).toInt()
        return Update(startOffset, startOffset + text.length, text.substring(from))
    }

    @Synchronized
    fun clear() {
        startOffset += text.length
        text.clear()
    }

    data class Update(
        val startOffset: Long,
        val endOffset: Long,
        val text: String,
    )
}

internal class ConsoleTee(
    private val terminal: PrintStream,
    output: ConsoleOutput,
    charset: Charset,
    private val fallback: Charset? = null,
) : OutputStream() {
    private val errorAction = if (fallback == null) CodingErrorAction.REPLACE else CodingErrorAction.REPORT
    private val decoder =
        charset
            .newDecoder()
            .onMalformedInput(errorAction)
            .onUnmappableCharacter(errorAction)
    private val input = ByteBuffer.allocate(4096)
    private val decoded = CharBuffer.allocate(4096)
    private val display = ConsoleTextCapture(output)

    @Synchronized
    override fun write(value: Int) {
        terminal.write(value)
        input.put(value.toByte())
        val text = StringBuilder()
        decodeInto(text)
        display.append(text)
    }

    @Synchronized
    override fun write(
        bytes: ByteArray,
        offset: Int,
        length: Int,
    ) {
        terminal.write(bytes, offset, length)
        val text = StringBuilder(minOf(length, input.capacity()))
        var index = offset
        val end = offset + length
        while (index < end) {
            val count = minOf(end - index, input.remaining())
            input.put(bytes, index, count)
            index += count
            decodeInto(text)
        }
        display.append(text)
    }

    override fun flush() {
        terminal.flush()
    }

    @Synchronized
    override fun close() {
        val text = StringBuilder()
        decodeInto(text, endOfInput = true)
        do {
            val result = decoder.flush(decoded)
            appendDecoded(text)
        } while (result.isOverflow)
        display.append(text)
        display.finish()
        terminal.flush()
    }

    private fun decodeInto(
        text: StringBuilder,
        endOfInput: Boolean = false,
    ) {
        input.flip()
        do {
            val result = decoder.decode(input, decoded, endOfInput)
            appendDecoded(text)
            if (result.isError) {
                val bytes = ByteArray(result.length())
                input.get(bytes)
                text.append(String(bytes, checkNotNull(fallback)))
            }
        } while (!result.isUnderflow)
        input.compact()
    }

    private fun appendDecoded(text: StringBuilder) {
        decoded.flip()
        text.append(decoded)
        decoded.clear()
    }
}

private class ConsoleTextCapture(
    private val output: ConsoleOutput,
) {
    private var escape = Escape.NONE
    private var pendingCarriageReturn = false

    @Synchronized
    fun append(text: CharSequence) {
        val plain =
            buildString(text.length) {
                for (ch in text) {
                    if (escape != Escape.NONE || ch == '\u001b') {
                        advanceEscape(ch)
                        continue
                    }
                    if (pendingCarriageReturn && ch != '\n') append('\n')
                    pendingCarriageReturn = ch == '\r'
                    if (!pendingCarriageReturn) append(ch)
                }
            }
        if (plain.isNotEmpty()) output.append(plain)
    }

    fun finish() {
        if (pendingCarriageReturn) output.append("\n")
    }

    private fun advanceEscape(ch: Char) {
        escape =
            when (escape) {
                Escape.NONE -> Escape.INTRODUCER
                Escape.INTRODUCER ->
                    when (ch) {
                        '[' -> Escape.CONTROL
                        ']' -> Escape.STRING
                        else -> Escape.NONE
                    }
                Escape.CONTROL -> if (ch in '@'..'~') Escape.NONE else Escape.CONTROL
                Escape.STRING ->
                    when (ch) {
                        '\u0007' -> Escape.NONE
                        '\u001b' -> Escape.STRING_END
                        else -> Escape.STRING
                    }
                Escape.STRING_END -> if (ch == '\\') Escape.NONE else Escape.STRING
            }
    }

    private enum class Escape {
        NONE,
        INTRODUCER,
        CONTROL,
        STRING,
        STRING_END,
    }
}
