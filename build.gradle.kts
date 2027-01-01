import com.github.gradle.node.npm.task.NpmTask
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.springframework.boot.gradle.tasks.run.BootRun

val springVersion = "4.2.0"
val kotlinVersion = "2.5.0"
val postgresVersion = "42.7.15"
val entktVersion = "0.1.0-alpha.8"

plugins {
  id("org.jetbrains.kotlin.jvm") version "2.5.0"
  // Kotlin makes all classes final by default but Spring relies
  // upon classes being extendable to implement certain functionality.
  // In my case, Spring Security's `@PreAuthorize` annotation wasn't working
  // but when I marked the class as `open`, dependency injection wouldn't work.
  // However, this plugin seems to fix both issues.
  // Read here for more info: https://kotlinlang.org/docs/all-open-plugin.html
  id("org.jetbrains.kotlin.plugin.spring") version "2.5.0"
  id("org.springframework.boot") version "4.2.0" // can't use variable here :(
  id("io.spring.dependency-management") version "1.1.7"
  id("com.github.node-gradle.node") version "7.1.0"
  id("org.flywaydb.flyway") version "11.16.0"
  id("com.netflix.dgs.codegen") version "8.9.0"
  id("io.github.caseymcguire.spa-routing") version "0.6.1"
  id("io.entkt.flyway") version "0.1.0-alpha.8"
  id("java")
}

dependencyManagement {
  imports {
    mavenBom("com.netflix.graphql.dgs:graphql-dgs-platform-dependencies:12.2.0")
    mavenBom("org.springframework.boot:spring-boot-dependencies:${springVersion}")
    mavenBom("org.springframework.ai:spring-ai-bom:2.1.0")
    mavenBom("software.amazon.awssdk:bom:2.55.1")
  }
}

group = "com.caseymcguiredotcom"
version = "1.0-SNAPSHOT"

repositories {
  mavenLocal()
  mavenCentral()
}

dependencies {
  implementation("io.github.caseymcguire:spa-routing-spring-boot-starter:0.6.1")

  implementation("org.springframework.boot:spring-boot-starter-web")
  implementation("org.springframework.boot:spring-boot-starter-security")
  implementation("com.netflix.graphql.dgs:dgs-starter")
  implementation("com.graphql-java:graphql-java-extended-scalars")
  implementation("com.jayway.jsonpath:json-path:3.0.0")
  implementation("org.springframework.boot:spring-boot-starter-webflux")
  implementation("org.springframework.ai:spring-ai-starter-model-anthropic")
  implementation("org.springframework.ai:spring-ai-openai")
  implementation("org.springframework.ai:spring-ai-google-genai")
  implementation("org.springframework.ai:spring-ai-starter-mcp-server-webmvc")
  implementation("software.amazon.awssdk:s3")
  implementation("org.apache.pdfbox:pdfbox:3.0.7")

  schemas(project(":ent-schema"))
  entktCodegen("io.entkt:codegen:$entktVersion")
  entktCodegen("io.entkt:postgres:$entktVersion")
  entktCodegen("io.entkt:flyway:$entktVersion")
  implementation("io.entkt:runtime:$entktVersion")
  implementation("io.entkt:postgres:$entktVersion")
  implementation("io.entkt:migrations:$entktVersion")
  implementation("io.entkt:ent-explorer-core:$entktVersion")
  implementation("io.entkt:ent-explorer-spring:$entktVersion")

  implementation("org.postgresql:postgresql:$postgresVersion")
  implementation("org.springframework.boot:spring-boot-starter-flyway")
  implementation("org.flywaydb:flyway-database-postgresql")
  implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
  implementation("org.jetbrains.kotlinx:kotlinx-html-jvm:0.12.0")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactive")

  testImplementation("org.springframework.boot:spring-boot-starter-test")
  testImplementation("org.testcontainers:testcontainers-postgresql")
}

val herokuEnvironmentMap = mapOf(
  "JDBC_DATABASE_USERNAME" to "DB_USER",
  "JDBC_DATABASE_PASSWORD" to "DB_PASSWORD",
  "JDBC_DATABASE_URL" to "DB_URL"
)

springBoot {
  mainClass.set("com.caseymcguiredotcom.ApplicationKt")
}


val envVariables: Map<String, String> = {
  val getEnvironmentVariables = fun(): Map<String, String> {
    val map = hashMapOf<String, String>()

    herokuEnvironmentMap.entries.forEach {
      val herokuEnvName = it.key
      val appEnvName = it.value
      val envValue = System.getenv()[herokuEnvName]
      if (envValue != null) {
        map[appEnvName] = envValue
      }
    }

    val envFile = file(".env")
    if (!envFile.exists()) {
      return map
    }

    envFile.readLines()
      .filter { it.isNotBlank() && !it.trim().startsWith("#") }
      .forEach {
      val (key, value) = it.split("=", limit = 2)
      map[key] = value
    }

    val dbHost = map.getValue("DB_HOST")
    val dbPort = map.getValue("DB_PORT")
    val dbName = map.getValue("DB_NAME")
    map["DB_URL"] = "jdbc:postgresql://$dbHost:$dbPort/$dbName"
    return map
  }
  getEnvironmentVariables()
}()

val dbUser = envVariables.getValue("DB_USER")
val dbPassword = envVariables.getValue("DB_PASSWORD")
val dbUrl = envVariables.getValue("DB_URL")

// if you change this, you must update the `java.runtime.version` param in the 'system.properties' file to the same value
val targetJava = 21

java {
  toolchain {
    languageVersion.set(JavaLanguageVersion.of(targetJava))
  }
}

kotlin {
  jvmToolchain(targetJava)
  compilerOptions {
    jvmTarget.set(JvmTarget.JVM_21)
  }
}

tasks.withType<Test> {
  // spring-boot-starter-test brings JUnit 5; Gradle needs to be told to use it.
  useJUnitPlatform()
}

spaRouting {
  routeDefinitions {
    projectPath = ":spa-route-definitions"
    sourceDirectory = "src/main/kotlin/com/caseymcguiredotcom/spa/applications"
  }

  clientRoutes {
    outputDirectory = "src/main/web-frontend/__generated__/routes"
  }

  serverRoutes {
    packageName = "com.caseymcguiredotcom.generated.spa.routes"
    sourceRoot = "build/generated/source/spaRoutes/main"
  }

  bundleEntries {
    outputFile = "SinglePageApplicationBundles.ts"
  }
}

// For Java sources, prefer 'release' over source/target pairs
tasks.withType<JavaCompile>().configureEach {
  options.release.set(targetJava)
}

tasks.register<NpmTask>("buildFrontend") {
  dependsOn("generateBundleEntries", "generateClientRoutes")
  npmCommand.set(listOf("run", "build"))
}

tasks.register<NpmTask>("watchFrontend") {
  dependsOn("generateBundleEntries", "generateClientRoutes")
  npmCommand.set(listOf("run", "watch"))
}

tasks.register<NpmTask>("buildRelay") {
  npmCommand.set(listOf("run", "relay-compiler"))
}

// make sure the frontend build runs before the processResources task so the TypeScript files are compiled before
// being copied into the build folder
tasks.processResources {
  val taskNames = gradle.startParameter.taskNames
  // only run frontend tasks when we're doing a full build
  // we run 'bootRun' locally and 'herokuBuild' on Heroku
  if (taskNames.any { it.contains("bootRun", ignoreCase = true) || it.contains("herokuBuild", ignoreCase = true) }) {
    dependsOn("npm_install", "buildFrontend")
  }
}

tasks.getByName<BootRun>("bootRun") {
  environment = envVariables
  dependsOn("herokuBuild")
}

// For reasons I don't understand, adding this task causes Gradle to bug-out
/*tasks.register("foo") {
  tasks.findByName("bootRun")?.mustRunAfter("buildFrontend")
  tasks.findByName("buildFrontend")?.mustRunAfter("npm_install")
  dependsOn("bootRun", "buildFrontend", "npm_install")
}*/

tasks.register("herokuBuild") {
  val taskList = listOf("assemble", "npm_install")
  taskList.forEachIndexed { index, task ->
    if (index < taskList.size - 1) {
      tasks.findByName(task)?.mustRunAfter(taskList[index + 1])
    }
  }
  dependsOn(taskList)
}

// How to run flyway commands in command line
// In order to clean database: ./gradlew flywayClean
// In order to rerun migrations: ./gradlew flywayMigrate
// NOTE: these configurations are only for running flyway from the command line, not from inside spring. Those are
// configured separately by Spring itself
// (https://docs.spring.io/spring-boot/docs/current/reference/html/appendix-application-properties.html#spring.flyway.baseline-description)
flyway {
  url = dbUrl
  user = dbUser
  password = dbPassword
}


node {
  version.set("26.14.0")
  npmVersion.set("12.2.3")
  download.set(true)
}

entkt {
  packageName.set("com.caseymcguiredotcom.ent")
  viewerType.set("com.caseymcguiredotcom.auth.AppViewer")
  generateEntExplorer.set(true)
}

entktFlyway {
  migrationsDirectory.set(layout.projectDirectory.dir("src/main/resources/db/migration"))
}

tasks.withType<com.netflix.graphql.dgs.codegen.gradle.GenerateJavaTask> {
  schemaPaths = mutableListOf("${projectDir}/src/main/resources/schema")
  generateClient = true
  typeMapping = mutableMapOf("JSON" to "tools.jackson.databind.JsonNode")
  packageName = "com.caseymcguiredotcom.codegen.graphql"
  language = "kotlin"
}

tasks.register("generateDgs") {
  group = "build"
  description = "Alias for generateJava — runs DGS GraphQL codegen."
  dependsOn("generateJava")
}

// Prevent the -plain jar from being created because it doesn't contain a manifest file
// Since Heroku attempts to run all jar in 'build/libs', the build was failing.
tasks.getByName<Jar>("jar") {
  enabled = false
}
