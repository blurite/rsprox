val rs3FixtureDirectory = providers.gradleProperty("rs3FixtureDirectory")

tasks.test {
    exclude("**/Rs3FixtureTest.class")
}

tasks.register<Test>("verifyRs3Fixtures") {
    description = "Checks the RS3 patcher against the SHA-256-pinned native client fixtures."
    group = "verification"
    testClassesDirs =
        sourceSets.test
            .get()
            .output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform()
    include("**/Rs3FixtureTest.class")
    inputs.dir(rs3FixtureDirectory.map { rootProject.file(it) })
    doFirst {
        systemProperty("rsprox.rs3.fixtureDirectory", rootProject.file(rs3FixtureDirectory.get()).absolutePath)
    }
}
