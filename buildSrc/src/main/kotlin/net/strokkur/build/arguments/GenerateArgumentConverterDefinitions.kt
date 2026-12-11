package net.strokkur.build.arguments

import net.strokkur.jap.code.CodeGenUtil
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import java.net.URI

abstract class GenerateArgumentConverterDefinitions : DefaultTask() {
  @get:Input
  abstract val url: Property<String>

  @get:Input
  abstract val target: Property<String>

  @get:Input
  abstract val platform: Property<PlatformType>

  @get:OutputDirectory
  abstract val targetDir: DirectoryProperty

  @TaskAction
  fun run() {
    val apiJar = targetDir.file("external-data/api.jar").get().asFile
    apiJar.parentFile.mkdirs()

    val url = URI(url.get()).toURL()
    url.openStream().use { input ->
      apiJar.outputStream().use { output ->
        input.copyTo(output)
      }
    }

    ScopedValue.where(PlatformUtil._definitionsScopedValue, platform.get().platform).run {
      val createdClass = ArgumentConverterBuilder(target.get(), apiJar.toPath()).createClass()
      val javaSource = CodeGenUtil.createJavaFile(createdClass)

      val targetFile = targetDir.file("generated/${target.get().replace(".", "/")}.java").get().asFile
      targetFile.parentFile.mkdirs()
      targetFile.writeText(javaSource)
    }
  }
}
