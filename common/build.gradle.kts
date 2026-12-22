plugins {
    idea
}

loom {
    splitEnvironmentSourceSets()
    enableTransitiveAccessWideners = true
}

sourceSets {
    main {
        resources {
            srcDir(file("src/generated/resources"))
        }
    }
    test {
        compileClasspath += sourceSets.main.get().compileClasspath

        runtimeClasspath += sourceSets.main.get().runtimeClasspath
    }
    create("clientTest") {
        compileClasspath += sourceSets.main.get().output
        compileClasspath += sourceSets.main.get().compileClasspath
        compileClasspath += sourceSets.named("client").get().output
        compileClasspath += sourceSets.named("client").get().compileClasspath

        runtimeClasspath += sourceSets.main.get().output
        runtimeClasspath += sourceSets.main.get().runtimeClasspath
        runtimeClasspath += sourceSets.named("client").get().output
        runtimeClasspath += sourceSets.named("client").get().runtimeClasspath
        runtimeClasspath += sourceSets.named("client").get().compileClasspath
    }
}

configurations.named("clientTestImplementation") {
    extendsFrom(configurations.named("testImplementation").get())
}
configurations.named("clientTestRuntimeOnly") {
    extendsFrom(configurations.named("testRuntimeOnly").get())
}

idea {
    module {
        testSources.from(sourceSets["clientTest"].allJava.srcDirs)
    }
}

tasks.register<Test>("clientTest") {
    testClassesDirs = sourceSets.named("clientTest").get().output.classesDirs
    classpath = sourceSets.named("clientTest").get().runtimeClasspath
    useJUnitPlatform()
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

dependencies {
    compileOnly(loom.namedMinecraftJars) // モデル生成 API は Minecraft の client JAR にあるのだ～🌱
    compileOnly("net.fabricmc:fabric-loader:${libs.versions.fabricLoader.get()}")

    implementation("net.fabricmc.fabric-api:fabric-api:${libs.versions.fabricApi.get()}")

    // Architectury API. This is optional, and you can comment it out if you don't need it.
    implementation("dev.architectury:architectury:${libs.versions.architecturyApi.get()}")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:${libs.versions.kotlinCoroutines.get()}") // Kotlin Coroutines

    implementation(project(path = ":mirrg.kotlin"))

    // Library
    implementation("mirrg.kotlin:${libs.versions.mirrgKotlinHelium.get()}")


    compileOnly("me.shedaniel:RoughlyEnoughItems-api-fabric:${libs.versions.rei.get()}")
    compileOnly("me.shedaniel:RoughlyEnoughItems-default-plugin-fabric:${libs.versions.rei.get()}")
    compileOnly("me.shedaniel.cloth:basic-math:${libs.versions.clothBasicMath.get()}")

    implementation("com.github.glitchfiend:TerraBlender-fabric:${libs.versions.terraBlenderFabric.get()}")

    compileOnly("maven.modrinth:pf-emi:${libs.versions.emi.get()}+fabric")

    // テスト専用なのだ～🌱
    "clientTestImplementation"("org.mockito:mockito-core:${libs.versions.mockito.get()}")

}
tasks.named<Jar>("jar") {
    duplicatesStrategy = DuplicatesStrategy.WARN // clientとmainのclassの出力先を分けた関係で IFR25KU-common.kotlin_module がclientとmainで重複するため
}
