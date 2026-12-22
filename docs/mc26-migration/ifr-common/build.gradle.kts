import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

plugins {
    kotlin("jvm") version "2.4.21"
    id("net.fabricmc.fabric-loom") version "1.18.4"
}

val repositoryRoot = layout.projectDirectory.dir("../../..")
val utilitiesOnly = providers.gradleProperty("utilitiesOnly").isPresent

repositories {
    mavenCentral()
    maven("https://maven.architectury.dev/") { content { includeGroup("dev.architectury") } }
    maven("https://api.modrinth.com/maven") { content { includeModule("maven.modrinth", "pf-emi") } }
    maven("https://maven.shedaniel.me/") {
        content {
            includeGroup("me.shedaniel")
            includeGroup("me.shedaniel.cloth")
        }
    }
    maven("https://maven.minecraftforge.net/") { content { includeModule("com.github.glitchfiend", "TerraBlender-fabric") } }
    maven("https://raw.githubusercontent.com/MirrgieRiana/mirrg.kotlin/refs/heads/maven/maven/") { content { includeGroup("mirrg.kotlin") } }
}

loom {
    splitEnvironmentSourceSets()
    enableTransitiveAccessWideners = true
}

val commonSources = repositoryRoot.dir("common/src")
val fabricSources = repositoryRoot.dir("fabric/src")
val migrationFabric = providers.gradleProperty("migrationFabric").isPresent
val migrationSources = providers.gradleProperty("migrationSources").orNull?.split(",").orEmpty()
val migrationClientSources = providers.gradleProperty("migrationClientSources").orNull?.split(",").orEmpty()

sourceSets.main {
    kotlin.srcDir(commonSources.dir("main/kotlin"))
    resources.srcDir(commonSources.dir("main/resources"))
    if (utilitiesOnly) {
        kotlin.include("miragefairy2024/util/**")
    } else {
        java.srcDir(commonSources.dir("main/java"))
        if (migrationFabric) {
            kotlin.srcDir(fabricSources.dir("main/kotlin"))
            java.srcDir(fabricSources.dir("main/java"))
            resources.srcDir(fabricSources.dir("main/resources"))
        }
        if (migrationSources.isNotEmpty()) {
            kotlin.include(migrationSources)
            java.include(migrationSources)
        }
    }
}

sourceSets.named("client") {
    kotlin.srcDir(commonSources.dir("client/kotlin"))
    java.srcDir(commonSources.dir("client/java"))
    resources.srcDir(commonSources.dir("client/resources"))
    if (migrationFabric) {
        kotlin.srcDir(fabricSources.dir("client/kotlin"))
        java.srcDir(fabricSources.dir("client/java"))
        resources.srcDir(fabricSources.dir("client/resources"))
    }
    if (migrationClientSources.isNotEmpty()) {
        kotlin.include(migrationClientSources)
        java.include(migrationClientSources)
    }
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.withType<KotlinJvmCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_25)
        freeCompilerArgs.add("-Xcontext-parameters")
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${libs.versions.minecraft.get()}")
    compileOnly("net.fabricmc:fabric-loader:${libs.versions.fabricLoader.get()}")
    implementation("net.fabricmc.fabric-api:fabric-api:${libs.versions.fabricApi.get()}")
    if (providers.gradleProperty("migrationClientClasspath").isPresent) {
        compileOnly(loom.namedMinecraftJars)
    }
    compileOnly("dev.architectury:architectury:${libs.versions.architecturyApi.get()}")
    compileOnly("com.github.glitchfiend:TerraBlender-fabric:${libs.versions.terraBlenderFabric.get()}")
    compileOnly("me.shedaniel:RoughlyEnoughItems-api-fabric:${libs.versions.rei.get()}")
    compileOnly("me.shedaniel:RoughlyEnoughItems-default-plugin-fabric:${libs.versions.rei.get()}")
    compileOnly("me.shedaniel.cloth:basic-math:${libs.versions.clothBasicMath.get()}")
    if (providers.gradleProperty("migrationEmiFork").isPresent) {
        compileOnly("maven.modrinth:pf-emi:${libs.versions.emi.get()}+fabric")
    }
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:${libs.versions.kotlinCoroutines.get()}")
    implementation("mirrg.kotlin:${libs.versions.mirrgKotlinHelium.get()}")
    implementation(project(":mirrg"))
}
