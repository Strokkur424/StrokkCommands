import net.strokkur.build.arguments.GenerateArgumentConverterDefinitions
import net.strokkur.build.arguments.PlatformType

plugins {
  id("commands-publish")
}

dependencies {
  api(project(":annotations-fidorial"))
  api(project(":processor-common"))
  annotationProcessor(libs.auto.service)
}

val parseFidorialJar = tasks.register<GenerateArgumentConverterDefinitions>("parseFidorialJar") {
  description = "Downloads and extracts command argument type information from an API JAR."

  val ver = "26.4-build.2%2B0.1.0"
  url = "https://repo.euphyllia.moe/repository/maven-public/fr/fidorial/fidorial-api/$ver/fidorial-api-$ver.jar"
  targetDir = layout.buildDirectory.dir("fidorial-gen")
  target = "net.strokkur.commands.internal.fidorial.FidorialBrigadierArgumentConverter"
  platform = PlatformType.FIDORIAL
}

sourceSets.main {
  java.srcDir(parseFidorialJar.flatMap { it.targetDir.dir("generated") })
}

tasks.compileJava {
  dependsOn(parseFidorialJar)
}
