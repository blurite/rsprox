dependencies {
    implementation(projects.patch.patchNative)
    testImplementation(libs.jna.platform)
}

val fixtureDirectory = providers.gradleProperty("osrsFixtureDirectory")

tasks.test {
    exclude("**/OsrsFixtureTest.class")
    exclude("**/OsrsConnectionTest.class")
}

tasks.register<Test>("verifyOsrsFixtures") {
    description = "Checks the OSRS patcher against the SHA-256-pinned native client fixtures."
    group = "verification"
    testClassesDirs =
        sourceSets.test
            .get()
            .output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform()
    include("**/OsrsFixtureTest.class")
    inputs.dir(fixtureDirectory.map { rootProject.file(it) })
    doFirst {
        systemProperty("rsprox.osrs.fixtureDirectory", rootProject.file(fixtureDirectory.get()).absolutePath)
    }
}

val runtimeConfig = providers.gradleProperty("osrsRuntimeJavConfig")
val runtimeRevisions = providers.gradleProperty("osrsRuntimeRevisions").orElse("")

tasks.register<Test>("verifyOsrsConnections") {
    description = "Launches archived native OSRS clients and verifies the assigned JS5 socket."
    group = "verification"
    testClassesDirs =
        sourceSets.test
            .get()
            .output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform()
    include("**/OsrsConnectionTest.class")
    inputs.dir(fixtureDirectory.map { rootProject.file(it) })
    inputs.file(runtimeConfig.map { rootProject.file(it) })
    inputs.property("runtimeRevisions", runtimeRevisions)
    outputs.upToDateWhen { false }
    doFirst {
        systemProperty("rsprox.osrs.fixtureDirectory", rootProject.file(fixtureDirectory.get()).absolutePath)
        systemProperty("rsprox.osrs.runtimeJavConfig", rootProject.file(runtimeConfig.get()).absolutePath)
        systemProperty("rsprox.osrs.runtimeRevisions", runtimeRevisions.get())
    }
}
