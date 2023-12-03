import org.jetbrains.compose.desktop.application.dsl.TargetFormat

val ktor_version: String by project

kotlin {
    jvmToolchain(17)
}

plugins {
    kotlin("jvm")
    id("org.jetbrains.compose")
}

group = "com.team201.project"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    google()
}

dependencies {
    // Note, if you develop a library, you should use compose.desktop.common.
    // compose.desktop.currentOs should be used in launcher-sourceSet
    // (in a separate module for demo project and in testMain).
    // With compose.desktop.common you will also lose @Preview functionality
    implementation(compose.desktop.currentOs)
    implementation(project(":models"))

    implementation("io.ktor:ktor-client-core:$ktor_version")
    implementation("io.ktor:ktor-client-cio:$ktor_version")
    implementation("io.ktor:ktor-client-content-negotiation:$ktor_version")
    implementation("io.ktor:ktor-serialization-kotlinx-json:$ktor_version")
    implementation("org.slf4j:slf4j-nop:2.0.9")
    implementation("org.jetbrains.compose.material3:material3-desktop:1.5.11")
    implementation("io.ktor:ktor-client-logging-jvm:2.3.5")
}

compose.desktop {
    application {
        mainClass = "MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "team201-project"
            packageVersion = "1.0.4"
        }
    }
}
