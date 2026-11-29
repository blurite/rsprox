dependencies {
    implementation(projects.observer)
    implementation(projects.observer.linux)
    implementation(libs.rsprot.crypto)
    implementation(libs.bundles.jackson)
    implementation(libs.okhttp3)
    implementation(libs.asm.core)
    implementation(libs.asm.tree)
}

base {
    archivesName.set("observer-runelite")
}

val prepareMemoryReaderResources by tasks.registering(Sync::class) {
    dependsOn(":observer:memory-reader:shadowJar")
    into(layout.buildDirectory.dir("generated/resources/memory-reader"))
    from(project(":observer:memory-reader").layout.buildDirectory.file("libs/rsprox-memory-reader.jar")) {
        into("net/rsprox/observer")
        rename { "memory-reader.jar" }
    }
}

// Declare the generated input as a resource root so IDEs see it as well as Gradle packaging.
sourceSets.main {
    resources.srcDir(prepareMemoryReaderResources)
}

tasks.matching { it.name == "prepareKotlinIdeaImport" }.configureEach {
    dependsOn(prepareMemoryReaderResources)
}
