import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import io.github.themrmilchmann.gradle.publish.curseforge.ChangelogFormat
import io.github.themrmilchmann.gradle.publish.curseforge.GameVersion
import io.github.themrmilchmann.gradle.publish.curseforge.ReleaseType
import publishing.CurseforgeClient

plugins {
    id("net.neoforged.moddev")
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

sourceSets {
    main {
        resources {
            srcDir(file("src/generated/resources"))
        }
    }
}

neoForge {
    version = libs.versions.neoforge.get()
    mods {
        register("miragefairy2024") {
            sourceSet(sourceSets.main.get())
            sourceSet(commonSourceSets.main.get())
            sourceSet(commonSourceSets["client"])
        }
    }
    runs {
        register("client") {
            client()
            jvmArguments.addAll("-Xmx4G", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8")
            programArguments.addAll("--username", "Player1")
        }
        register("server") {
            server()
            gameDirectory.set(layout.projectDirectory.dir("run_server"))
            jvmArguments.addAll("-Xmx4G", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8")
        }
    }
}

repositories {
    maven("https://maven.architectury.dev/") { content { includeGroup("dev.architectury") } }
    maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
    maven("https://maven.neoforged.net/releases") // NeoForged
    maven("https://maven.su5ed.dev/releases") { // forgified-fabric-api
        content {
            includeGroup("org.sinytra")
            includeGroup("org.sinytra.forgified-fabric-api")
        }
    }
    //maven("https://thedarkcolour.github.io/KotlinForForge/") { // kotlin-for-forge

    //}
    maven("https://maven.shedaniel.me") { // RoughlyEnoughItems
        content {
            includeGroup("me.shedaniel")
            includeGroup("me.shedaniel.cloth")
        }
    }
    maven("https://maven.minecraftforge.net/") { // com.github.glitchfiend:TerraBlender-neoforge
        content {
            includeModule("com.github.glitchfiend", "TerraBlender-neoforge")
        }
    }
    maven("https://maven.blamejared.com") { // JEI
        content {
            includeGroup("mezz.jei")
        }
    }
    maven("https://modmaven.dev") { // JEI（非常用）
        content {
            includeGroup("mezz.jei")
        }
    }
    maven("https://raw.githubusercontent.com/MirrgieRiana/mirrg.kotlin/refs/heads/maven/maven/") { // mirrg.kotlin.helium
        content {
            includeGroup("mirrg.kotlin")
        }
    }
}

dependencies {

    // Platform
    implementation("org.sinytra.forgified-fabric-api:forgified-fabric-api:${libs.versions.forgifiedFabricApi.get()}") // Forgified Fabric API
    runtimeOnly("maven.modrinth:kotlin-for-forge:${libs.versions.kotlinForForge.get()}") // Kotlin
    runtimeOnly(kotlin("reflect")) // KotlinForForge の開発環境用
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:${libs.versions.kotlinCoroutines.get()}") // Kotlin Coroutines
    implementation("dev.architectury:architectury-neoforge:${libs.versions.architecturyApi.get()}") // Architectury API

    // Module
    implementation(project(":common")) { isTransitive = false }
    implementation(commonSourceSets["client"].output)
    "shadowBundle"(project(":common")) { isTransitive = false }
    implementation(project(":mirrg.kotlin"))
    "shadowBundle"(project(path = ":mirrg.kotlin")) { isTransitive = false } // mirrg.kotlin shadow

    // Library
    implementation("mirrg.kotlin:${libs.versions.mirrgKotlinHelium.get()}")
    "shadowBundle"("mirrg.kotlin:${libs.versions.mirrgKotlinHelium.get()}") { isTransitive = false }

    runtimeOnly("me.shedaniel:RoughlyEnoughItems-neoforge:${libs.versions.rei.get()}")
    compileOnly("me.shedaniel:RoughlyEnoughItems-api-neoforge:${libs.versions.rei.get()}")
    compileOnly("me.shedaniel:RoughlyEnoughItems-default-plugin-neoforge:${libs.versions.rei.get()}")
    compileOnly("me.shedaniel.cloth:basic-math:${libs.versions.clothBasicMath.get()}")

    runtimeOnly("maven.modrinth:jei:dptdI3yM")
    runtimeOnly("maven.modrinth:mezzconfig:5mEMrzgT")

    compileOnly("maven.modrinth:pf-emi:${libs.versions.emi.get()}+neoforge")
    runtimeOnly("maven.modrinth:pf-emi:${libs.versions.emi.get()}+neoforge")

    compileOnly("maven.modrinth:jade:${libs.versions.jadeNeoForge.get()}")
    runtimeOnly("maven.modrinth:jade:${libs.versions.jadeNeoForge.get()}")

    //runtimeOnly("curse.maven:journeymap-32274:${libs.versions.journeyMapCurseForgeNeoForge.get()}") // なぜか入れるとエラーになる

    implementation("com.github.glitchfiend:TerraBlender-neoforge:${libs.versions.terraBlenderNeoForge.get()}")
}

// https://github.com/modrinth/minotaur
modrinth {
    token = System.getenv("MODRINTH_TOKEN")
    projectId = "ifr25ku"
    versionNumber = project.version.toString() + "+neoforge" // Minecraftバージョンを入れるとalphaバージョンで長すぎて蹴られる
    versionType = if ("alpha" in project.version.toString()) "alpha" else if ("beta" in project.version.toString()) "beta" else "release"
    uploadFile = tasks["shadowJar"]
    additionalFiles.add(tasks["sourcesJar"])
    //gameVersions = ["1.20.2"]
    //loaders = ["neoforge"]
    changelog.set("This project maintains a comprehensive [CHANGELOG](https://ifr25ku.mirrgieriana.net/CHANGELOG.html) in Japanese.")
    dependencies {
        required.project("forgified-fabric-api")
        required.project("kotlin-for-forge")
        required.project("terrablender")
        required.project("architectury-api")
        optional.project("rei")
        optional.project("pf-emi")
    }
}
rootProject.tasks.named("upload").configure { dependsOn(tasks.named("modrinth")) }

curseforge {
    apiToken = rootProject.layout.projectDirectory.file("curseforge_token.txt").asFile.takeIf { it.exists() }?.readText()?.trim() ?: System.getenv("CURSEFORGE_TOKEN")
    publications.create("neoforge") {
        projectId = "1346991"
        val client by lazy { CurseforgeClient(curseforge.apiToken.get()) }
        gameVersions.add(provider { client.createMinecraftGameVersion(libs.versions.minecraft.get()).let { GameVersion(it.first, it.second) } })
        gameVersions.add(provider { client.createGameVersion("environment", "server").let { GameVersion(it.first, it.second) } })
        gameVersions.add(provider { client.createGameVersion("environment", "client").let { GameVersion(it.first, it.second) } })
        gameVersions.add(provider { client.createGameVersion("modloader", "neoforge").let { GameVersion(it.first, it.second) } })
        artifacts.create("main") {
            from(tasks.named("shadowJar"))
            displayName.set("")
            releaseType = if ("alpha" in project.version.toString()) ReleaseType.ALPHA else if ("beta" in project.version.toString()) ReleaseType.BETA else ReleaseType.RELEASE
            changelog {
                format = ChangelogFormat.MARKDOWN
                content = "This project maintains a comprehensive [CHANGELOG](https://ifr25ku.mirrgieriana.net/CHANGELOG.html) in Japanese."
            }
            relations {
                requiredDependency("forgified-fabric-api")
                requiredDependency("kotlin-for-forge")
                requiredDependency("terrablender-neoforge")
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
tasks.named("publishNeoforgePublicationToCurseForge").configure { dependsOn(tasks.named("shadowJar")) }
rootProject.tasks.named("upload").configure { dependsOn(tasks.named("publishNeoforgePublicationToCurseForge")) }

tasks.named<ProcessResources>("processResources") {
    inputs.property("version", project.version)
    inputs.property("kotlin_for_forge_version", libs.versions.kotlinForForge.get())

    filesMatching("META-INF/neoforge.mods.toml") {
        expand(
            "version" to project.version,
            "forgified_fabric_api_version" to libs.versions.forgifiedFabricApi.get(),
            "kotlin_for_forge_version" to libs.versions.kotlinForForge.get(),
        )
    }
}

tasks.named<Jar>("jar") { archiveClassifier.set("dev") }

tasks.named<ShadowJar>("shadowJar") {
    configurations = listOf(project.configurations.getByName("shadowBundle"))
    from(commonSourceSets["client"].output)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    archiveClassifier.set("")
    archiveBaseName = "ifr25ku" // Modrinth・CurseForgeのプロジェクト名に準拠
    version = rootProject.version.toString() + "+neoforge"
    relocate("mirrg.kotlin", "miragefairy2024.shadow.mirrg.kotlin")
    relocate("mirrg.kotlin.helium", "miragefairy2024.shadow.mirrg.kotlin.helium")
    exclude("**/*refmap.json")
    filesMatching("META-INF/neoforge.mods.toml") {
        filter { line: String -> line.removePrefix("# distribution-only ") }
    }
}

tasks.named<Jar>("sourcesJar") {
    with(project(":common").tasks.named<Jar>("sourcesJar").get())
    archiveBaseName = "ifr25ku" // Modrinth・CurseForgeのプロジェクト名に準拠
    version = rootProject.version.toString() + "+neoforge"
}
