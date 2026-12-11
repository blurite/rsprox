plugins {
    `java-test-fixtures`
}

dependencies {
    implementation(platform(rootProject.libs.netty.bom))
    implementation(rootProject.libs.netty.buffer)
    implementation(rootProject.libs.netty.transport)
    implementation(rootProject.libs.netty.handler)
    implementation(rootProject.libs.rsprot.buffer)
    implementation(rootProject.libs.rsprot.compression)
    implementation(rootProject.libs.rsprot.protocol)
    implementation(rootProject.libs.rsprot.crypto)
    implementation(platform(rootProject.libs.log4j.bom))
    implementation(rootProject.libs.bundles.log4j)
    implementation(projects.cache.cacheApi)

    testFixturesApi(rootProject.libs.rsprot.buffer)
    testFixturesApi(rootProject.libs.rsprot.compression)
    testFixturesApi(rootProject.libs.rsprot.protocol)
    testFixturesApi(projects.cache.cacheApi)
    testFixturesApi(kotlin("test-junit5"))
    testFixturesImplementation(platform(rootProject.libs.netty.bom))
    testFixturesImplementation(rootProject.libs.netty.buffer)
    testFixturesImplementation(rootProject.libs.rsprot.crypto)
}
