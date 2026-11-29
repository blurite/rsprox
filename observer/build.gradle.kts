dependencies {
    implementation(projects.observer.linux)
    implementation(libs.jna.platform)
    implementation(libs.rsprot.crypto)
}

val prepareLinuxObserverResources by tasks.registering(Sync::class) {
    dependsOn(":observer:linux:shadowJar")
    into(layout.buildDirectory.dir("generated/resources/linux-observer"))
    from(project(":observer:linux").layout.buildDirectory.file("libs/rsprox-linux-observer.jar")) {
        into("net/rsprox/observer")
        rename { "linux-observer.jar" }
    }
}

sourceSets.main {
    resources.srcDir(prepareLinuxObserverResources)
}

tasks.matching { it.name == "prepareKotlinIdeaImport" }.configureEach {
    dependsOn(prepareLinuxObserverResources)
}
