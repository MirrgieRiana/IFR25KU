plugins {
    kotlin("jvm") version "2.2.21"
}

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    compileOnly("com.google.code.gson:gson:${libs.versions.gson.get()}")
    compileOnly("org.slf4j:slf4j-api:${libs.versions.slf4j.get()}")
}
