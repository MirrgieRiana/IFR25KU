import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.kotlin.dsl.getByType

plugins {
    kotlin("jvm")
    id("net.neoforged.moddev") version "2.0.148"
    id("com.gradleup.shadow")
}

val shadowBundle = configurations.create("shadowBundle") {
    isCanBeResolved = true
    isCanBeConsumed = false
}

val neoforge_version = rootProject.property("neoforge_version") as String
val architectury_version = rootProject.property("architectury_version") as String

base {
    archivesName = "mc26experiment-neoforge"
}

// NeoForge(ModDevGradle)には、Fabric Loom の splitEnvironmentSourceSets()のような
// 既製の仕組みが無いので、「Isolated Source Sets」の手順で手動で client ソースセットを作るのだ～🌱
sourceSets {
    create("client")
}

// dependencies{}ブロックの中では project(...) が ProjectDependency を返す別の関数に化けてしまうので、
// 外側であらかじめ :common のソースセットを取得しておくのだ～🌱
val commonSourceSets = project(":common").extensions.getByType<SourceSetContainer>()
val commonMainSourceSet = commonSourceSets.getByName("main")
val commonClientSourceSetOutput = commonSourceSets.getByName("client").output

neoForge {
    version = neoforge_version

    addModdingDependenciesTo(sourceSets.getByName("client"))

    mods {
        register("mc26experiment") {
            // common は fabric と neoforge の 2 つから参照される独立したプロジェクトなので、
            // resources(mixins.json など)も含めて、ここで明示的にグループ化する必要があるのだ～🌱
            // (そうしないと、FML が mixins.json を neoforge 側のクラスパスの中にしか探さず、見つからないのだ～🌱)
            sourceSet(commonMainSourceSet)
            sourceSet(commonSourceSets.getByName("client"))
            sourceSet(sourceSets.main.get())
            sourceSet(sourceSets.getByName("client"))
        }
    }

    runs {
        register("client") {
            client()
        }
        register("server") {
            server()
        }
    }
}

dependencies {
    implementation(kotlin("stdlib"))
    jarJar(kotlin("stdlib"))

    implementation("dev.architectury:architectury-neoforge:$architectury_version")

    implementation(project(":common"))
    "clientImplementation"(sourceSets.main.get().output) // neoforge モジュール自身の main ソースセットにも依存させるのだ～🌱
    "clientImplementation"(commonClientSourceSetOutput)

    shadowBundle(project(":common"))
    shadowBundle(project(":mirrg"))
    shadowBundle(kotlin("stdlib"))
}

tasks.named<ShadowJar>("shadowJar") {
    from(commonClientSourceSetOutput)
    from(sourceSets.getByName("client").output)
    configurations = listOf(shadowBundle)
    archiveClassifier.set("all")
    // mirrg は他の MOD も同梱しうるため、名前を衝突させないように移すのだ～🌱
    relocate("mirrg", "mc26experiment.shadow.mirrg")

    relocate("kotlin", "mc26experiment.shadow.kotlin") {
        // 読み手が元の名前で認識できるように、kotlin.Metadata を移動対象から外すのだ～🌱
        exclude("kotlin.Metadata")
    }
    // kotlin-stdlib が引き込む IDE 用のアノテーションは、実行時には要らないのだ～🌱
    exclude("org/jetbrains/annotations/**")
    exclude("org/intellij/**")
    exclude("META-INF/maven/**")

    // relocate がリソースのファイル名の中の「kotlin」まで置換してしまうので、.kotlin_module の名前を戻すのだ～🌱
    doLast {
        val jarFile = archiveFile.get().asFile
        val tempFile = File(jarFile.parentFile, jarFile.name + ".tmp")
        try {
            ZipFile(jarFile).use { zipFile ->
                ZipOutputStream(tempFile.outputStream().buffered()).use { zipOutputStream ->
                    zipFile.entries().asSequence().forEach { zipEntry ->
                        val name = zipEntry.name.replace(".shadow.kotlin_module", ".kotlin_module")
                        zipOutputStream.putNextEntry(ZipEntry(name))
                        if (!zipEntry.isDirectory) zipFile.getInputStream(zipEntry).use { it.copyTo(zipOutputStream) }
                        zipOutputStream.closeEntry()
                    }
                }
            }
            Files.move(tempFile.toPath(), jarFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
        } finally {
            Files.deleteIfExists(tempFile.toPath())
        }
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(25)
}

tasks.withType<KotlinJvmCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_25)
    }
}

tasks.named<ProcessResources>("processResources") {
    inputs.property("version", project.version)
    filesMatching("META-INF/neoforge.mods.toml") {
        expand("version" to project.version)
    }
}

tasks.named<Jar>("jar") {
    from(sourceSets.getByName("client").output)
}
