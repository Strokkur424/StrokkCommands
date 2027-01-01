plugins {
  id("commands-common")
  alias(libs.plugins.run.paper)
  alias(libs.plugins.shadow)
}

dependencies {
  // Not using the Gradle catalog, since the annotations still compile against Paper 1.21.11 for
  // Java 21 compatibility. However, for the test server we want 26.4.1.
  compileOnly("io.papermc.paper:paper-api:26.4.1.build.+")

  compileOnly(project(":annotations-paper"))
  annotationProcessor(project(":processor-paper"))

  implementation(libs.guice)
}

tasks.runServer {
  minecraftVersion(libs.versions.minecraft.get())
  jvmArgs("-Xmx2G", "-Xms2G", "-Dcom.mojang.eula.agree=true")
}

java {
  toolchain.languageVersion = JavaLanguageVersion.of(25)
}

tasks.withType<JavaCompile>().configureEach {
  options.release = 25
}
