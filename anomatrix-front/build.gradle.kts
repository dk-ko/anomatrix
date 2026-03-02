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

the<io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension>().apply {
    imports {
        mavenBom("org.springframework.boot:spring-boot-dependencies:$springBootVersion")
    }
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web:$springBootVersion")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa:$springBootVersion")
    implementation("org.springframework.boot:spring-boot-starter-validation:$springBootVersion")
    implementation("org.springframework.boot:spring-boot-starter-data-redis:$springBootVersion")
    implementation("org.springframework.kafka:spring-kafka")
    implementation("org.mariadb.jdbc:mariadb-java-client:3.3.3")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
    testImplementation("org.springframework.boot:spring-boot-starter-test:$springBootVersion")
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(21)
}
