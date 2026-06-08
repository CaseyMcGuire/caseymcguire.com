pluginManagement {
  val spaRoutingCheckout = file("../spa-routing")
  if (spaRoutingCheckout.isDirectory) {
    includeBuild(spaRoutingCheckout)
  }

  repositories {
    gradlePluginPortal()
    mavenCentral()
  }
}

rootProject.name = "caseymcguiredotcom"
include("customgenerator")

val spaRoutingCheckout = file("../spa-routing")
if (spaRoutingCheckout.isDirectory) {
  includeBuild(spaRoutingCheckout)
}

fun includeSubmodulesFromDirectory(
  directoryName: String,
  excludedModuleNames: Set<String> = emptySet()
) {
  val submodulesDir = file(directoryName)
  if (submodulesDir.exists() && submodulesDir.isDirectory) {
    submodulesDir.listFiles()?.forEach { dir ->
      if (dir.isDirectory && dir.name !in excludedModuleNames && File(dir, "build.gradle.kts").exists()) {
        val moduleName = dir.name
        include(moduleName)
        project(":$moduleName").projectDir = dir
      }
    }
  } else {
    println("Directory '$directoryName' does not exist or is not a directory.")
  }
}

includeSubmodulesFromDirectory(
  directoryName = "submodules",
  excludedModuleNames = setOf("spa-routing")
)
