plugins {
    id("org.springframework.boot")
    id("io.spring.dependency-management")
    kotlin("jvm")
    kotlin("plugin.spring")
}

apply(plugin = "io.spring.dependency-management")

group = "dev.anomatrix"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

val springBootVersion: String by rootProject.extra

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web:$springBootVersion")
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(21)
}