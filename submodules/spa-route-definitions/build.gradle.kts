import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  id("org.jetbrains.kotlin.jvm") version "2.5.0"
}

repositories {
  mavenLocal()
  mavenCentral()
}

dependencies {
  implementation("io.github.caseymcguire:spa-routing-core:0.6.1")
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
