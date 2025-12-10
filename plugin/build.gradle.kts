plugins {
    kotlin("jvm") version "1.9.10"
    id("org.jetbrains.intellij") version "1.15.0"
}

group = "com.example"
version = "0.1.0"

repositories {
    mavenCentral()
}

intellij {
    version.set("IU-2023.3")
    type.set("IU")
    plugins.set(listOf())
}

tasks {
    withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
        kotlinOptions.jvmTarget = "17"
    }

    patchPluginXml {
        sinceBuild.set("233")
        untilBuild.set("")
    }
}

dependencies {
    implementation(kotlin("stdlib"))
}
