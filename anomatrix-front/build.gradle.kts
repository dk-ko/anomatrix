plugins {
    kotlin("jvm") version "1.9.22"
    kotlin("plugin.spring")
    kotlin("plugin.jpa")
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
    implementation("org.springframework.boot:spring-boot-starter-data-jpa:$springBootVersion")
    implementation("org.springframework.boot:spring-boot-starter-validation:$springBootVersion")
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(21)
}