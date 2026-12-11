package net.strokkur.build.fidorial

import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.JavaExec

abstract class RunFidorial : JavaExec() {

  @get:InputFile
  abstract val serverFile: RegularFileProperty

  init {
    group = "runs"
    standardInput = System.`in`

    workingDir = project.layout.projectDirectory
      .dir("run")
      .asFile
    workingDir.mkdirs()

    classpath = project.files(serverFile)
    minHeapSize = "2G"
    maxHeapSize = "2G"
  }
}
