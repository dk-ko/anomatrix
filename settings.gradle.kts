plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.5.0"
}
rootProject.name = "anomatrix"
include("anomatrix-core")
include("anomatrix-example")
include("anomatrix-starter")
include("anomatrix-front")
include("anomatrix-alert")
include("anomatrix-config")
include("anomatrix-common")
include("anomatrix-gateway")
