package net.rsprox.proxy.cli

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.help
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.options.required
import com.github.michaelbull.logging.InlineLogger
import net.rsprox.patch.NativeClientType
import net.rsprox.patch.native.NativePlatform
import net.rsprox.patch.native.NativeVarpCount
import net.rsprox.patch.native.Rs3PatchOptions
import net.rsprox.patch.native.Rs3Patcher
import net.rsprox.patch.osrs.OsrsHostPolicy
import net.rsprox.patch.osrs.OsrsPatchOptions
import net.rsprox.patch.osrs.OsrsPatcher
import net.rsprox.proxy.config.CLIENTS_DIRECTORY
import net.rsprox.proxy.config.CURRENT_REVISION
import net.rsprox.proxy.downloader.JagexNativeClientDownloader
import net.rsprox.proxy.downloader.LostCityNativeClientDownloader
import java.nio.file.Files
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import java.util.Locale
import kotlin.io.path.Path
import kotlin.io.path.absolutePathString
import kotlin.io.path.name

@Suppress("DuplicatedCode")
public class ClientPatcherCommand : CliktCommand(name = "patch") {
    private val version by option("-version").required()
    private val type by option("-type").required().help("Choose win, mac, or rs3-win")
    private val modulus by option("-modulus")
    private val acceptAllHosts by option("-acceptallhosts").default("true")
    private val javconfig by option("-javconfig")
    private val worldlist by option("-worldlist")
    private val varpcount by option("-varpcount")
    private val siteurl by option("-siteurl")
    private val hostDomain by option("-hostdomain").help("Set the OSRS custom host infrastructure domain")
    private val name by option("-name")

    override fun run() {
        Locale.setDefault(Locale.US)
        val type =
            when (this.type) {
                "win" -> NativeClientType.WIN
                "mac" -> NativeClientType.MAC
                "rs3-win" -> NativeClientType.RS3_WIN
                else -> error("Invalid client type: ${this.type}")
            }
        require(hostDomain == null || type != NativeClientType.RS3_WIN) { "-hostdomain is only available for OSRS" }
        val folder = CLIENTS_DIRECTORY.resolve(version)
        val path =
            if (version == "latest") {
                JagexNativeClientDownloader.download(type)
            } else {
                LostCityNativeClientDownloader.download(folder, type, version)
            }

        val outputFile = Path(path.name)
        val revisionNum =
            if (version == "latest") {
                CURRENT_REVISION
            } else {
                this.version.substringBefore(".").toInt()
            }
        val source = Files.readAllBytes(path)
        val varps = varpcount?.let { NativeVarpCount(if (revisionNum <= 216) 4000 else 5000, it.toInt()) }
        val result =
            when (type) {
                NativeClientType.RS3_WIN ->
                    Rs3Patcher.patch(
                        source,
                        Rs3PatchOptions(
                            rsaModulus = modulus,
                            javConfigUrl = javconfig,
                            worldListUrl = worldlist,
                            allowCustomHosts = acceptAllHosts == "true",
                            varpCount = varps,
                            siteDomain = siteurl,
                            clientName = name,
                        ),
                    )
                NativeClientType.WIN, NativeClientType.MAC ->
                    OsrsPatcher.patch(
                        source,
                        OsrsPatchOptions(
                            javConfigUrl = javconfig,
                            worldListUrl = worldlist,
                            rsaModulus = modulus,
                            hostPolicy = if (acceptAllHosts == "true") OsrsHostPolicy.ANY else OsrsHostPolicy.ORIGINAL,
                            varpCount = varps,
                            siteDomain = siteurl,
                            clientName = name,
                            customHostDomain = hostDomain,
                        ),
                    )
            }
        val platform = if (type == NativeClientType.MAC) NativePlatform.MACOS else NativePlatform.WINDOWS
        check(result.platform == platform) { "Expected a $platform executable, found ${result.platform}" }
        result.warnings.forEach { warning -> logger.warn { warning } }
        val temporary = Files.createTempFile(outputFile.toAbsolutePath().parent, ".native-patch-", ".tmp")
        try {
            Files.write(temporary, result.bytes)
            Files.move(temporary, outputFile, REPLACE_EXISTING)
        } finally {
            Files.deleteIfExists(temporary)
        }
        logger.info { "$version ${type.systemShortName} patched client written to ${outputFile.absolutePathString()}" }
    }

    private companion object {
        private val logger = InlineLogger()
    }
}

public fun main(args: Array<String>) {
    ClientPatcherCommand().main(args)
}
