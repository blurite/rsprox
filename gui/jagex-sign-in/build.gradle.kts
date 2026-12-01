dependencies {
    compileOnly("org.eclipse.platform:org.eclipse.swt.win32.win32.x86_64:${libs.versions.swt.get()}") {
        isTransitive = false
    }
}
