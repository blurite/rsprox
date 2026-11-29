dependencies {
    implementation(projects.observer)
    implementation(projects.observer.jvm)
    implementation(libs.rsprot.crypto)
    implementation(libs.asm.core)
    implementation(libs.asm.tree)
}

base {
    archivesName.set("observer-hdos")
}
