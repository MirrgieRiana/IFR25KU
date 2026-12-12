pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven(url = "https://maven.fabricmc.net/")
        maven(url = "https://maven.minecraftforge.net/")
        maven(url = "https://maven.neoforged.net/releases")
    }
    includeBuild("build-logic")
}

rootProject.name = "IFR25KU"

include("mirrg.kotlin")

include("common")
include("fabric")
include("neoforge")
include("site")

include("wave-maker")
include("dev-tools")
