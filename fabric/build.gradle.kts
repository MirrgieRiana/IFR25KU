import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import io.github.themrmilchmann.gradle.publish.curseforge.ChangelogFormat
import io.github.themrmilchmann.gradle.publish.curseforge.GameVersion
import io.github.themrmilchmann.gradle.publish.curseforge.ReleaseType
import publishing.CurseforgeClient

plugins {
    id("com.gradleup.shadow")
    id("com.modrinth.minotaur")
    id("io.github.themrmilchmann.curseforge-publish")
}

configurations.create("shadowBundle") {
    isCanBeResolved = true
    isCanBeConsumed = false
}

evaluationDependsOn(":common")
val commonSourceSets = project(":common").extensions.getByType<SourceSetContainer>()

loom {
    splitEnvironmentSourceSets()
    accessWidenerPath = file("src/main/resources/miragefairy2024.accesswidener")
    mods {
        register("miragefairy2024") {
            sourceSet(sourceSets.main.get())
            sourceSet(sourceSets["client"])
            sourceSet("main", ":common")
            sourceSet("client", ":common")
        }
    }
}

repositories {
    maven("https://maven.architectury.dev/") { content { includeGroup("dev.architectury") } }
    maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
    maven("https://maven.shedaniel.me") { // RoughlyEnoughItems
        content {
            includeGroup("me.shedaniel")
            includeGroup("me.shedaniel.cloth")
        }
    }
    maven("https://maven.minecraftforge.net/") { // com.github.glitchfiend:TerraBlender-fabric
        content {
            includeModule("com.github.glitchfiend", "TerraBlender-fabric")
        }
    }
    maven("https://raw.githubusercontent.com/MirrgieRiana/mirrg.kotlin/refs/heads/maven/maven/") { // mirrg.kotlin.helium
        content {
            includeGroup("mirrg.kotlin")
        }
    }
}

run {
    val outputDir = rootProject.file("common/src/generated/resources")
    loom {
        runs {
            // これにより、datagen API を実行する新しい gradle タスク "runDatagen" が追加されます。
            register("datagen") {
                inherit(runs["client"])
                name("Data Generation")
                vmArg("-Dfabric-api.datagen")
                vmArg("-Dfabric-api.datagen.output-dir=$outputDir")
                vmArg("-Dfabric-api.datagen.modid=miragefairy2024")
                vmArg("-Dmiragefairy2024.datagen.platform=common")

                runDir("build/datagen")
            }
        }
    }
    val markerFile = layout.buildDirectory.file("datagen-markers/.lastrun").get().asFile
    val inputFiles = files(
        tasks.named("compileJava"),
        tasks.named("compileKotlin"),
        tasks.named("compileClientJava"),
        tasks.named("compileClientKotlin"),
        project(":common").tasks.named("compileJava"),
        project(":common").tasks.named("compileKotlin"),
        project(":common").tasks.named("compileClientJava"),
        project(":common").tasks.named("compileClientKotlin"),
    )
    tasks.named<JavaExec>("runDatagen") {
        onlyIf {
            if (!markerFile.exists()) return@onlyIf true
            val lastRun = markerFile.lastModified()
            inputFiles.asFileTree.any { it.lastModified() > lastRun }
        }
        doLast {
            markerFile.parentFile.mkdirs()
            markerFile.writeText("")
        }
    }
    rootProject.tasks.named("datagen").configure { dependsOn(tasks.named("runDatagen")) }
}
run {
    val outputDir = rootProject.file("neoforge/src/generated/resources")
    loom {
        runs {
            // これにより、datagen API を実行する新しい gradle タスク "runDatagenNeoForge" が追加されます。
            register("datagenNeoForge") {
                inherit(runs["client"])
                name("NeoForge Data Generation")
                vmArg("-Dfabric-api.datagen")
                vmArg("-Dfabric-api.datagen.output-dir=$outputDir")
                vmArg("-Dfabric-api.datagen.modid=miragefairy2024")
                vmArg("-Dmiragefairy2024.datagen.platform=neoforge")

                runDir("build/datagen")
            }
        }
    }
    val markerFile = layout.buildDirectory.file("datagen-markers/.lastrunNeoForge").get().asFile
    val inputFiles = files(
        tasks.named("compileJava"),
        tasks.named("compileKotlin"),
        tasks.named("compileClientJava"),
        tasks.named("compileClientKotlin"),
        project(":common").tasks.named("compileJava"),
        project(":common").tasks.named("compileKotlin"),
        project(":common").tasks.named("compileClientJava"),
        project(":common").tasks.named("compileClientKotlin"),
    )
    tasks.named<JavaExec>("runDatagenNeoForge") {
        onlyIf {
            if (!markerFile.exists()) return@onlyIf true
            val lastRun = markerFile.lastModified()
            inputFiles.asFileTree.any { it.lastModified() > lastRun }
        }
        doLast {
            markerFile.parentFile.mkdirs()
            markerFile.writeText("")
        }
    }
    rootProject.tasks.named("datagen").configure { dependsOn(tasks.named("runDatagenNeoForge")) }
}

dependencies {
    compileOnly(loom.namedMinecraftJars) // ブロックモデルのデータ生成時だけ参照するのだ～🌱

    // Loader
    implementation("net.fabricmc:fabric-loader:${libs.versions.fabricLoader.get()}") // Fabric Loader

    // Platform
    implementation("net.fabricmc.fabric-api:fabric-api:${libs.versions.fabricApi.get()}") // Fabric API
    // implementation("net.fabricmc.fabric-api:fabric-api-deprecated:${libs.versions.fabricApi.get()}") // Deprecated Fabric API
    implementation("net.fabricmc:fabric-language-kotlin:${libs.versions.fabricKotlin.get()}") // Kotlin
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:${libs.versions.kotlinCoroutines.get()}") // Kotlin Coroutines
    implementation("dev.architectury:architectury-fabric:${libs.versions.architecturyApi.get()}") // Architectury API

    // Module
    implementation(project(":common"))
    "clientImplementation"(commonSourceSets["client"].output)
    "shadowBundle"(project(":common")) { isTransitive = false }
    implementation(project(path = ":mirrg.kotlin")) // mirrg.kotlin
    "shadowBundle"(project(path = ":mirrg.kotlin")) { isTransitive = false } // mirrg.kotlin shadow

    // Library
    implementation("mirrg.kotlin:${libs.versions.mirrgKotlinHelium.get()}")
    "shadowBundle"("mirrg.kotlin:${libs.versions.mirrgKotlinHelium.get()}") { isTransitive = false }

    runtimeOnly("me.shedaniel:RoughlyEnoughItems-fabric:${libs.versions.rei.get()}")
    compileOnly("me.shedaniel:RoughlyEnoughItems-api-fabric:${libs.versions.rei.get()}")
    compileOnly("me.shedaniel:RoughlyEnoughItems-default-plugin-fabric:${libs.versions.rei.get()}")
    compileOnly("me.shedaniel.cloth:basic-math:${libs.versions.clothBasicMath.get()}")

    compileOnly("maven.modrinth:jade:${libs.versions.jadeFabric.get()}")
    runtimeOnly("maven.modrinth:jade:${libs.versions.jadeFabric.get()}")

    implementation("com.github.glitchfiend:TerraBlender-fabric:${libs.versions.terraBlenderFabric.get()}")

    compileOnly("maven.modrinth:pf-emi:${libs.versions.emi.get()}+fabric")
    runtimeOnly("maven.modrinth:pf-emi:${libs.versions.emi.get()}+fabric")

}

// https://github.com/modrinth/minotaur
modrinth {
    token = System.getenv("MODRINTH_TOKEN")
    projectId = "ifr25ku"
    versionNumber = project.version.toString() + "+fabric" // Minecraftバージョンを入れるとalphaバージョンで長すぎて蹴られる
    versionType = if ("alpha" in project.version.toString()) "alpha" else if ("beta" in project.version.toString()) "beta" else "release"
    uploadFile = tasks["shadowJar"]
    additionalFiles.add(tasks["sourcesJar"])
    gameVersions = listOf(libs.versions.minecraft.get())
    loaders = listOf("fabric")
    changelog.set("This project maintains a comprehensive [CHANGELOG](https://ifr25ku.mirrgieriana.net/CHANGELOG.html) in Japanese.")
    dependencies {
        required.project("fabric-api")
        required.project("fabric-language-kotlin")
        required.project("terrablender")
        required.project("architectury-api")
        optional.project("rei")
        optional.project("pf-emi")
    }
}
rootProject.tasks.named("upload").configure { dependsOn(tasks.named("modrinth")) }

curseforge {
    apiToken = rootProject.layout.projectDirectory.file("curseforge_token.txt").asFile.takeIf { it.exists() }?.readText()?.trim() ?: System.getenv("CURSEFORGE_TOKEN")
    publications.create("fabric") {
        projectId = "1346991"
        val client by lazy { CurseforgeClient(curseforge.apiToken.get()) }
        gameVersions.add(provider { client.createMinecraftGameVersion(libs.versions.minecraft.get()).let { GameVersion(it.first, it.second) } })
        gameVersions.add(provider { client.createGameVersion("environment", "server").let { GameVersion(it.first, it.second) } })
        gameVersions.add(provider { client.createGameVersion("environment", "client").let { GameVersion(it.first, it.second) } })
        gameVersions.add(provider { client.createGameVersion("modloader", "fabric").let { GameVersion(it.first, it.second) } })
        artifacts.create("main") {
            from(tasks.named("shadowJar"))
            displayName.set("")
            releaseType = if ("alpha" in project.version.toString()) ReleaseType.ALPHA else if ("beta" in project.version.toString()) ReleaseType.BETA else ReleaseType.RELEASE
            changelog {
                format = ChangelogFormat.MARKDOWN
                content = "This project maintains a comprehensive [CHANGELOG](https://ifr25ku.mirrgieriana.net/CHANGELOG.html) in Japanese."
            }
            relations {
                requiredDependency("fabric-api")
                requiredDependency("fabric-language-kotlin")
                requiredDependency("terrablender-fabric")
                requiredDependency("architectury-api")
                optionalDependency("roughly-enough-items")
                optionalDependency("pf-emi")
            }
        }
        artifacts.create("sources") {
            from(tasks.named("sourcesJar"))
        }
    }
}
tasks.named("publishFabricPublicationToCurseForge").configure { dependsOn(tasks.named("shadowJar")) }
rootProject.tasks.named("upload").configure { dependsOn(tasks.named("publishFabricPublicationToCurseForge")) }

tasks.named<ProcessResources>("processResources") {
    inputs.property("version", project.version)

    filesMatching("fabric.mod.json") {
        expand("version" to project.version)
    }
}

tasks.named<Jar>("jar") {
    archiveClassifier.set("dev")
    from(sourceSets["client"].output)
}

tasks.named<ShadowJar>("shadowJar") {
    from(sourceSets["client"].output)
    configurations = listOf(project.configurations.getByName("shadowBundle"))
    from(commonSourceSets["client"].output)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    archiveClassifier.set("")
    archiveBaseName = "ifr25ku" // Modrinth・CurseForgeのプロジェクト名に準拠
    version = rootProject.version.toString() + "+fabric"
    relocate("mirrg.kotlin", "miragefairy2024.shadow.mirrg.kotlin")
    relocate("mirrg.kotlin.helium", "miragefairy2024.shadow.mirrg.kotlin.helium")
}

tasks.named<Jar>("sourcesJar") {
    with(project(":common").tasks.named<Jar>("sourcesJar").get())
    archiveBaseName = "ifr25ku" // Modrinth・CurseForgeのプロジェクト名に準拠
    version = rootProject.version.toString() + "+fabric"
}
