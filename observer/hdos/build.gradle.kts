dependencies {
    implementation(projects.observer)
    implementation(projects.observer.jvm)
    implementation(projects.observer.linux)
    implementation(projects.observer.macos)
    implementation(libs.rsprot.crypto)
    implementation(libs.asm.core)
    implementation(libs.asm.tree)
}

base {
    archivesName.set("observer-hdos")
}
