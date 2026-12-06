import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    alias(libs.plugins.shadowjar)
}

val jagexSignInHelper by configurations.creating {
    isCanBeConsumed = false
    isTransitive = false
}
val jagexBrowsers by configurations.creating {
    isTransitive = false
}
val swtVersion = libs.versions.swt.get()
val swtPlatforms =
    listOf("win32.win32.x86_64", "gtk.linux.x86_64", "gtk.linux.aarch64", "cocoa.macosx.x86_64", "cocoa.macosx.aarch64")

dependencies {
    implementation(projects.observer)
    implementation(projects.observer.linux)
    implementation(projects.observer.macos)
    implementation(projects.gui.splashScreen)
    implementation(libs.bundles.flatlaf)
    implementation(libs.bundles.jackson)
    implementation(libs.mig.layout)
    implementation(projects.proxy)
    implementation(projects.transcriber)
    implementation(libs.inline.logger)
    implementation(platform(rootProject.libs.log4j.bom))
    implementation(rootProject.libs.log4j.core)
    implementation(platform(rootProject.libs.netty.bom))
    implementation(rootProject.libs.netty.buffer)
    implementation(projects.shared)
    implementation(libs.swingx)
    implementation(platform(rootProject.libs.netty.bom))
    implementation(rootProject.libs.netty.buffer)
    implementation(rootProject.libs.netty.transport)
    implementation(rootProject.libs.netty.handler)
    implementation(rootProject.libs.netty.codec.http)
    implementation(projects.cache)
    implementation(projects.cache.cacheApi)
    jagexSignInHelper(projects.gui.jagexSignIn)
    for (platform in swtPlatforms) {
        jagexBrowsers("org.eclipse.platform:org.eclipse.swt.$platform:$swtVersion")
    }
}

tasks.processResources {
    from(jagexSignInHelper) {
        into("net/rsprox/gui/auth/browser")
        // Keep these as resources when Shadow assembles the application JAR.
        rename { "sign-in.jar.resource" }
    }
    from(jagexBrowsers) {
        into("net/rsprox/gui/auth/browser")
        rename { it.removePrefix("org.eclipse.swt.").removeSuffix("-$swtVersion.jar") + ".jar.resource" }
    }
}

tasks.withType<ShadowJar> {
    archiveBaseName.set("rsprox")
    archiveClassifier.set("")
    archiveVersion.set("")

    this.isZip64 = true
    mergeServiceFiles()
}

tasks.withType<Jar> {
    manifest {
        attributes["Main-Class"] = "net.rsprox.gui.ProxyToolGuiKt"
    }
}
