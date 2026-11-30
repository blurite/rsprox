dependencies {
    implementation(projects.observer)
    implementation(projects.observer.linux)
    implementation(projects.observer.macos)
    implementation(libs.iced.x86)
}

base {
    archivesName.set("observer-native")
}
