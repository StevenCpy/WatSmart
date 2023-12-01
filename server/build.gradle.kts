val ktor_version: String by project
val kotlin_version: String by project
val logback_version: String by project

kotlin {
    jvmToolchain(17)
}

plugins {
    kotlin("jvm")
    id("io.ktor.plugin") version "2.3.5"
}

group = "com.team201.project"
version = "0.0.1"

application {
    mainClass.set("com.team201.project.server.ApplicationKt")

    val isDevelopment: Boolean = project.ext.has("development")
    applicationDefaultJvmArgs = listOf("-Dio.ktor.development=$isDevelopment")
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":models"))

    implementation("io.ktor:ktor-server-core-jvm")
    implementation("io.ktor:ktor-server-request-validation:$ktor_version")
    implementation("io.ktor:ktor-server-status-pages:$ktor_version")
    implementation("io.ktor:ktor-server-content-negotiation:$ktor_version")
    implementation("io.ktor:ktor-serialization-kotlinx-json:$ktor_version")
    implementation("io.ktor:ktor-server-auth-jvm")
    implementation("io.ktor:ktor-server-netty-jvm")
    implementation("ch.qos.logback:logback-classic:$logback_version")
    testImplementation("io.ktor:ktor-server-tests-jvm")
    testImplementation("io.ktor:ktor-server-test-host:$ktor_version")
    testImplementation("org.jetbrains.kotlin:kotlin-test:$kotlin_version")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit:$kotlin_version")
    testImplementation("io.ktor:ktor-client-content-negotiation:$ktor_version")
    testImplementation("org.mockito.kotlin:mockito-kotlin:5.1.0")

    // Kotlin coroutine dependency
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.6.4")

    // MongoDB Kotlin driver dependency
    implementation("org.mongodb:mongodb-driver-kotlin-coroutine:4.10.1")
}

tasks.build {
    doLast {
        // running build with ./gradlew or team201-project build task
        try {
            File("server/build/libs/server-all.jar")
                .copyTo(File("server/server-all.jar"), overwrite = true)
        // running build with server build task
        } catch(ex: Exception) {
            File("build/libs/server-all.jar")
                .copyTo(File("server-all.jar"), overwrite = true)
        }

        println("server-all.jar successfully created and moved to root server directory!")
    }
}