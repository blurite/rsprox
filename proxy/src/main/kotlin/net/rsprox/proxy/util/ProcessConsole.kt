package net.rsprox.proxy.util

import com.github.michaelbull.logging.InlineLogger
import java.io.IOException
import java.io.InputStream
import kotlin.concurrent.thread

internal fun ProcessBuilder.startWithConsoleOutput(forward: (InputStream, Boolean) -> Unit): Process {
    redirectInput(ProcessBuilder.Redirect.INHERIT)
    redirectOutput(ProcessBuilder.Redirect.PIPE)
    redirectError(ProcessBuilder.Redirect.PIPE)
    val process = start()
    process.forwardConsoleStream(process.inputStream, false, forward)
    process.forwardConsoleStream(process.errorStream, true, forward)
    return process
}

internal fun copyProcessOutput(
    input: InputStream,
    error: Boolean,
) {
    val terminal = if (error) System.err else System.out
    input.copyTo(terminal)
    terminal.flush()
}

private fun Process.forwardConsoleStream(
    input: InputStream,
    error: Boolean,
    forward: (InputStream, Boolean) -> Unit,
) {
    val name = if (error) "stderr" else "stdout"
    thread(isDaemon = true, name = "process-${pid()}-$name") {
        try {
            input.use { forward(it, error) }
        } catch (exception: IOException) {
            if (isAlive) logger.error(exception) { "Unable to read $name from process ${pid()}" }
        }
    }
}

private val logger = InlineLogger()
