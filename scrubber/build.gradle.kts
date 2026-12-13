dependencies {
    api(projects.protocol)
    api(libs.rsprot.protocol)

    testImplementation(projects.cache.cacheApi)
    testImplementation(projects.protocol.osrs243)
    testImplementation(platform(libs.netty.bom))
    testImplementation(libs.netty.buffer)
    testImplementation(libs.rsprot.buffer)
    testImplementation(libs.rsprot.compression)
}
