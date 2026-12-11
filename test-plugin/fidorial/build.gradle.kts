import net.strokkur.build.fidorial.DownloadFidorial
import net.strokkur.build.fidorial.RunFidorial
import java.nio.file.Files
import java.nio.file.StandardCopyOption

plugins {
  id("commands-common")
}

dependencies {
  compileOnly(libs.fidorial.api)

  compileOnly(project(":annotations-fidorial"))
  annotationProcessor(project(":processor-fidorial"))
}

java {
  toolchain.languageVersion = JavaLanguageVersion.of(25)
}

tasks {
  withType<JavaCompile>().configureEach {
    options.release = 25
  }

  val downloadFidorial = register("downloadFidorial", DownloadFidorial::class) {
    description = "Downloads the Fidorial server jar."
    downloadLink =
      "https://github.com/Fidorial/Fidorial/releases/download/dev-26.4-build.2%2B0.1.0/Fidorial-26.4-build.2%2B0.1.0.jar"
  }

  register("runFidorial", RunFidorial::class) {
    description = "Runs the Fidorial server."
    dependsOn(downloadFidorial, named("jar"))
    serverFile = downloadFidorial.flatMap { it.serverFile }

    val pluginJar = named("jar", Jar::class).flatMap { it.archiveFile }
    val targetPath = project.layout.projectDirectory.file("run/plugins/testplugin.jar");
    doFirst {
      Files.copy(
        pluginJar.get().asFile.toPath(),
        targetPath.asFile.toPath(),
        StandardCopyOption.REPLACE_EXISTING
      )
    }
  }
}
