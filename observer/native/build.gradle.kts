dependencies {
    implementation(projects.observer)
    implementation(projects.observer.linux)
    implementation(libs.iced.x86)
}

base {
    archivesName.set("observer-native")
}
