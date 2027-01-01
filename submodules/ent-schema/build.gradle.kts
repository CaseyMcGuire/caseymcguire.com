import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  id("org.jetbrains.kotlin.jvm") version "2.5.0"
  id("org.jetbrains.kotlin.plugin.serialization") version "2.5.0"
}

repositories {
  mavenLocal()
  mavenCentral()
}

dependencies {
  implementation("io.entkt:schema:0.1.0-alpha.8")
  implementation("io.entkt:postgres:0.1.0-alpha.8")
  implementation("org.jetbrains.kotlinx:kotlinx-serialization-core:1.11.0")
}

java {
  toolchain {
    languageVersion.set(JavaLanguageVersion.of(21))
  }
}

kotlin {
  jvmToolchain(21)
  compilerOptions {
    jvmTarget.set(JvmTarget.JVM_21)
  }
}
