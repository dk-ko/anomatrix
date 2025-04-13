plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.5.0"
}
rootProject.name = "anomatrix"
include("anomatrix-core")
include("anomatrix-example")
include("anomatrix-consumer")
include("anomatrix-starter")
