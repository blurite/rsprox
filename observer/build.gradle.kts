dependencies {
    implementation(projects.observer.linux)
    implementation(projects.observer.macos)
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

val prepareMacObserverResources by tasks.registering(Sync::class) {
    dependsOn(":observer:macos:shadowJar")
    into(layout.buildDirectory.dir("generated/resources/macos-observer"))
    from(project(":observer:macos").layout.buildDirectory.file("libs/rsprox-macos-observer.jar")) {
        into("net/rsprox/observer")
        rename { "macos-observer.jar" }
    }
}

sourceSets.main { resources.srcDir(prepareMacObserverResources) }

tasks.matching { it.name == "prepareKotlinIdeaImport" }.configureEach {
    dependsOn(prepareLinuxObserverResources)
    dependsOn(prepareMacObserverResources)
}
