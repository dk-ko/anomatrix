plugins {
    kotlin("jvm") version "1.9.22" apply false
    kotlin("plugin.spring") version "1.9.22" apply false
    kotlin("plugin.jpa") version "1.9.22" apply false
    id("org.springframework.boot") version "3.4.5" apply false
    id("io.spring.dependency-management") version "1.1.7" apply false
}

allprojects {
    group = "dev.anomatrix"
    version = "1.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}

extra["springBootVersion"] = "3.4.5"