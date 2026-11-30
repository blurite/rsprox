import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    alias(libs.plugins.shadowjar)
}

dependencies {
    implementation(projects.observer.linux)
    implementation(projects.observer.macos)
    implementation(libs.jna.platform)
    implementation(libs.bundles.jackson)
}

kotlin.compilerOptions {
    freeCompilerArgs.add("-Xadd-modules=jdk.hotspot.agent")
}

tasks.withType<ShadowJar> {
    archiveBaseName.set("rsprox-memory-reader")
    archiveClassifier.set("")
    archiveVersion.set("")
    mergeServiceFiles()
    manifest.attributes["Main-Class"] = "net.rsprox.observer.reader.MemoryReaderMain"
}
