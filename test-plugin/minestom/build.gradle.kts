plugins {
  id("commands-common")
}

dependencies {
  implementation(libs.minestom)

  compileOnly(project(":annotations-minestom"))
  annotationProcessor(project(":processor-minestom"))
}

//tasks.runServer {
//  minecraftVersion(libs.versions.minecraft.get())
//  jvmArgs("-Xmx2G", "-Xms2G", "-Dcom.mojang.eula.agree=true")
//}

java.toolchain.languageVersion = JavaLanguageVersion.of(25)

tasks {
  register<JavaExec>("runMinestom") {
    description = "Runs the Minestom server."
    group = "run"
    classpath(sourceSets.main.map { it.runtimeClasspath })
    minHeapSize = "1G"
    maxHeapSize = "1G"
    workingDir = project.layout.projectDirectory.dir("run").asFile
    mainClass = "net.strokkur.test.minestom.TestServer"

    doFirst {
      workingDir.mkdirs()
    }
  }

  withType<JavaCompile> {
    options.release.set(25)
  }
}
