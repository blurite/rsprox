package net.rsprox.patch.osrs

import org.w3c.dom.Document
import org.w3c.dom.Element
import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.nio.file.Path
import java.nio.file.StandardCopyOption.COPY_ATTRIBUTES
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.OutputKeys
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively

public object OsrsMacApplication {
    /** Stages a complete app bundle. The modified bundle requires signing on macOS before launch. */
    @OptIn(ExperimentalPathApi::class)
    public fun stage(
        sourceBundle: Path,
        outputBundle: Path,
        options: OsrsPatchOptions,
    ): OsrsPatchedClient {
        val source = sourceBundle.toRealPath()
        val outputParent =
            outputBundle
                .toAbsolutePath()
                .normalize()
                .parent
                .toRealPath()
        val output = outputParent.resolve(outputBundle.fileName)
        require(output.fileName.toString().endsWith(".app")) { "OSRS macOS output must be an .app bundle" }
        require(!output.startsWith(source) && !Files.exists(output, NOFOLLOW_LINKS)) {
            "OSRS app output must be a new path outside the source bundle"
        }

        val plist = source.resolve("Contents/Info.plist").toRealPath()
        check(plist.startsWith(source)) { "OSRS app Info.plist resolves outside its bundle" }
        val metadata = readMetadata(plist)
        val executable = source.resolve("Contents/MacOS").resolve(metadata.executableName).toRealPath()
        check(executable.startsWith(source)) { "OSRS app executable resolves outside its bundle" }
        val patched = OsrsPatcher.patch(Files.readAllBytes(executable), options)
        check(patched.platform == OsrsPlatform.MACOS) { "OSRS app executable is not a Mach-O image" }

        val stage = Files.createTempDirectory(outputParent, ".osrs-stage-")
        try {
            Files.walk(source).use { paths ->
                paths.filter { it != source }.forEach { path ->
                    if (Files.isSymbolicLink(path)) {
                        check(!Files.readSymbolicLink(path).isAbsolute && path.toRealPath().startsWith(source)) {
                            "OSRS app symlink leaves its bundle: ${source.relativize(path)}"
                        }
                    }
                    Files.copy(path, stage.resolve(source.relativize(path)), NOFOLLOW_LINKS, COPY_ATTRIBUTES)
                }
            }
            Files.write(stage.resolve(source.relativize(executable)), patched.bytes)
            if (metadata.needsExecutableName) {
                writeMetadata(metadata, stage.resolve(source.relativize(plist)))
            }
            Files.move(stage, output)
            return patched
        } catch (failure: Exception) {
            try {
                stage.deleteRecursively()
            } catch (cleanupFailure: Exception) {
                failure.addSuppressed(cleanupFailure)
            }
            throw failure
        }
    }

    private fun readMetadata(path: Path): Metadata {
        val factory = DocumentBuilderFactory.newInstance()
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "")
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false)
        factory.isExpandEntityReferences = false
        val document = Files.newInputStream(path).use { factory.newDocumentBuilder().parse(it) }
        val root = document.documentElement
        val dictionary = root.elements().singleOrNull()
        check(root.tagName == "plist" && dictionary?.tagName == "dict") { "OSRS Info.plist is missing its dictionary" }
        val elements = dictionary.elements()
        val executableKeys = elements.filter { it.tagName == "key" && it.textContent == "CFBundleExecutable" }
        check(executableKeys.size <= 1) { "OSRS Info.plist contains duplicate CFBundleExecutable keys" }
        val key = executableKeys.singleOrNull()
        val value = key?.let { elements.getOrNull(elements.indexOf(it) + 1) }
        check(key == null || value?.tagName == "string") { "OSRS Info.plist has an invalid CFBundleExecutable" }
        val executable = value?.textContent?.takeIf(String::isNotBlank)
        if (executable != null) {
            check(executable != "." && executable != ".." && '/' !in executable && '\\' !in executable) {
                "OSRS Info.plist executable must be a file name"
            }
            return Metadata(document, executable, false)
        }

        val executableName = "osclient"
        val entry =
            value ?: document.createElement("string").also {
                val newKey = document.createElement("key").apply { textContent = "CFBundleExecutable" }
                dictionary.appendChild(newKey)
                dictionary.appendChild(it)
            }
        entry.textContent = executableName
        return Metadata(document, executableName, true)
    }

    private fun writeMetadata(
        metadata: Metadata,
        path: Path,
    ) {
        val factory = TransformerFactory.newInstance()
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "")
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "")
        val writer = factory.newTransformer()
        val document = metadata.document
        document.doctype?.publicId?.let { writer.setOutputProperty(OutputKeys.DOCTYPE_PUBLIC, it) }
        document.doctype?.systemId?.let { writer.setOutputProperty(OutputKeys.DOCTYPE_SYSTEM, it) }
        Files.newOutputStream(path).use { writer.transform(DOMSource(document), StreamResult(it)) }
    }

    private fun Element.elements(): List<Element> =
        (0 until childNodes.length).mapNotNull { childNodes.item(it) as? Element }

    private class Metadata(
        val document: Document,
        val executableName: String,
        val needsExecutableName: Boolean,
    )
}
