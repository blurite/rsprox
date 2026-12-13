package net.rsprox.proxy.cli

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.parameters.arguments.argument
import net.rsprox.cache.resolver.HistoricCacheResolver
import net.rsprox.proxy.binary.OldSchoolRecordingScrubber
import net.rsprox.proxy.cache.CachedCaches
import net.rsprox.proxy.huffman.HuffmanProvider
import kotlin.io.path.Path

public class ScrubRecordingCommand : CliktCommand(name = "scrub") {
    private val input by argument(help = "Input Old School recording.")
    private val output by argument(help = "New .bin file for the scrubbed recording.")

    override fun run() {
        HuffmanProvider.load()
        val scrubber = OldSchoolRecordingScrubber(CachedCaches(HistoricCacheResolver()))
        val count = scrubber.scrub(Path(input), Path(output))
        echo("Scrubbed $count packets.")
    }
}

public fun main(args: Array<String>) {
    ScrubRecordingCommand().main(args)
}
