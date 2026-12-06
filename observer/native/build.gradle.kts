dependencies {
    implementation(projects.observer)
    implementation(projects.observer.linux)
    implementation(projects.observer.macos)
    implementation(libs.iced.x86)
    implementation(libs.rsprot.crypto)
}

base {
    archivesName.set("observer-native")
}
