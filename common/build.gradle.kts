plugins {
    idea
}

architectury {
    common((rootProject.properties["enabled_platforms"] as String).split(","))
}

loom {
    splitEnvironmentSourceSets()
    mixin {
        add(sourceSets.main.get(), "miragefairy2024-common-main-refmap.json")
        add(sourceSets.named("client").get(), "miragefairy2024-common-client-refmap.json")
    }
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

val clientTestSourceSet = sourceSets.named("clientTest").get()
val clientMixinTestRuntime = configurations.create("clientMixinTestRuntime") {
    isCanBeConsumed = false
}

// Fabric Loader 0.16.13 は日本語のクラスファイル名をディレクトリの URL から解決できないので、テストを jar からロードするのだ～🌱
val clientTestJar = tasks.register<Jar>("clientTestJar") {
    destinationDirectory.set(layout.buildDirectory.dir("test-libs"))
    archiveClassifier.set("client-test")
    from(clientTestSourceSet.output)
}

val clientMixinTest = tasks.register<Test>("clientMixinTest") {
    testClassesDirs = clientTestSourceSet.output.classesDirs
    classpath = files(clientTestJar) + (clientTestSourceSet.runtimeClasspath - clientTestSourceSet.output) + clientMixinTestRuntime
    filter.includeTestsMatching("*.ViewScreenTest")
    // EMI の API 用 jar には Mod のメタデータが含まれるため、Fabric Loader による EMI 本体のロードを無効にするのだ～🌱
    systemProperty("fabric.debug.disableModIds", "emi")
    useJUnitPlatform()
}

tasks.register<Test>("clientTest") {
    dependsOn(clientMixinTest)
    testClassesDirs = clientTestSourceSet.output.classesDirs
    classpath = clientTestSourceSet.runtimeClasspath
    filter.excludeTestsMatching("*.ViewScreenTest")
    useJUnitPlatform()
}

// runServer で Architectury Transformer がクライアント用のクラスを変換しようとして落ちるので、成果物を分けるのだ～🌱
configurations.create("mainNamedElements") {
    isCanBeResolved = false
    isCanBeConsumed = true
}
tasks.register<Jar>("mainJar") {
    destinationDirectory.set(layout.buildDirectory.dir("devlibs"))
    archiveClassifier.set("dev-main")
    from(sourceSets.named("main").get().output)
}
configurations.named("mainNamedElements") {
    outgoing.artifact(tasks.named("mainJar"))
}

repositories {
    maven("https://maven.shedaniel.me") { // RoughlyEnoughItems
        content {
            includeGroup("me.shedaniel")
        }
    }
    maven("https://maven.terraformersmc.com/releases") { // EMI
        content {
            includeGroup("dev.emi")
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
    // We depend on Fabric Loader here to use the Fabric @Environment annotations,
    // which get remapped to the correct annotations on each platform.
    // Do NOT use other classes from Fabric Loader.
    modImplementation("net.fabricmc:fabric-loader:${libs.versions.fabricLoader.get()}")

    modImplementation("net.fabricmc.fabric-api:fabric-api:${libs.versions.fabricApi.get()}")

    // Architectury API. This is optional, and you can comment it out if you don't need it.
    modImplementation("dev.architectury:architectury:${libs.versions.architecturyApi.get()}")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:${libs.versions.kotlinCoroutines.get()}") // Kotlin Coroutines

    implementation(project(path = ":mirrg.kotlin"))

    // Library
    implementation("mirrg.kotlin:${libs.versions.mirrgKotlinHelium.get()}")

    modRuntimeOnly("me.shedaniel:RoughlyEnoughItems-fabric:${libs.versions.rei.get()}")
    modCompileOnly("me.shedaniel:RoughlyEnoughItems-api-fabric:${libs.versions.rei.get()}")
    modCompileOnly("me.shedaniel:RoughlyEnoughItems-default-plugin-fabric:${libs.versions.rei.get()}")
    modCompileOnly("me.shedaniel.cloth:basic-math:${libs.versions.clothBasicMath.get()}")

    modImplementation("com.github.glitchfiend:TerraBlender-fabric:${libs.versions.terraBlenderFabric.get()}")

    modCompileOnly("dev.emi:emi-fabric:${libs.versions.emi.get()}:api")

    // テスト専用なのだ～🌱
    "clientTestImplementation"("org.mockito:mockito-core:${libs.versions.mockito.get()}")
    "clientMixinTestRuntime"("net.fabricmc:fabric-loader-junit:${libs.versions.fabricLoader.get()}") { isTransitive = false }

}
configurations.named("architecturyTransformerClasspath") {
    extendsFrom(configurations.named("clientCompileClasspath").get()) // transformProductionFabric でバニラのclient用クラスが見れなくて死ぬ対策
}

tasks.named<Jar>("jar") {
    duplicatesStrategy = DuplicatesStrategy.WARN // clientとmainのclassの出力先を分けた関係で IFR25KU-common.kotlin_module がclientとmainで重複するため
}
