package net.rsprox.proxy.cli

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.parameters.arguments.argument
import net.rsprox.cache.resolver.HistoricCacheResolver
import net.rsprox.proxy.binary.OldSchoolRecordingScrubber
import net.rsprox.proxy.binary.isRuneScape3
import net.rsprox.proxy.binary.readBinaryHeader
import net.rsprox.proxy.cache.CachedCaches
import net.rsprox.proxy.huffman.HuffmanProvider
import net.rsprox.proxy.rs3.binary.RuneScapeRecordingScrubber
import kotlin.io.path.Path

public class ScrubRecordingCommand : CliktCommand(name = "scrub") {
    private val input by argument(help = "Input Old School or RuneScape recording.")
    private val output by argument(help = "New .bin file for the scrubbed recording.")

    override fun run() {
        HuffmanProvider.load()
        val source = Path(input)
        val target = Path(output)
        val count =
            if (readBinaryHeader(source).isRuneScape3()) {
                RuneScapeRecordingScrubber().scrub(source, target)
            } else {
                OldSchoolRecordingScrubber(CachedCaches(HistoricCacheResolver())).scrub(source, target)
            }
        echo("Scrubbed $count packets.")
    }
}

public fun main(args: Array<String>) {
    ScrubRecordingCommand().main(args)
}
