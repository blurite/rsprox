dependencies {
    implementation(projects.observer)
    implementation(projects.observer.linux)
    implementation(projects.observer.macos)
    implementation(projects.observer.jvm)
    implementation(libs.rsprot.crypto)
    implementation(libs.bundles.jackson)
    implementation(libs.asm.core)
    implementation(libs.asm.tree)
}

base {
    archivesName.set("observer-runelite")
}
