plugins {
    kotlin("jvm")
}

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    compileOnly("com.google.code.gson:gson:${libs.versions.gson.get()}")
    compileOnly("org.slf4j:slf4j-api:${libs.versions.slf4j.get()}")
}
