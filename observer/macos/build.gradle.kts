import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    alias(libs.plugins.shadowjar)
}

dependencies {
    implementation(libs.jna.platform)
    implementation(libs.junixsocket)
}

base {
    archivesName.set("observer-macos")
}

tasks.withType<ShadowJar> {
    archiveBaseName.set("rsprox-macos-observer")
    archiveClassifier.set("")
    archiveVersion.set("")
    mergeServiceFiles()
    // Installer/UI changes must not invalidate the independently installed broker artifact.
    exclude("net/rsprox/observer/macos/MacCaptureService*.class")
    manifest.attributes["Main-Class"] = "net.rsprox.observer.macos.internal.MacObserverMain"
}
