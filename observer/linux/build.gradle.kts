import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    alias(libs.plugins.shadowjar)
}

dependencies {
    implementation(libs.jna.platform)
}

base {
    archivesName.set("observer-linux")
}

tasks.withType<ShadowJar> {
    archiveBaseName.set("rsprox-linux-observer")
    archiveClassifier.set("")
    archiveVersion.set("")
    manifest.attributes["Main-Class"] = "net.rsprox.observer.linux.internal.LinuxObserverMain"
}
