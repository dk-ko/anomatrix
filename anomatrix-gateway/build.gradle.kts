plugins {
    kotlin("jvm") version "1.9.22"
}

group = "dev.anomatrix"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // TODO 구현할 때 필요한 것 추가
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(21)
}