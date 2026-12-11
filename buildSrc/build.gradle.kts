plugins {
  `kotlin-dsl`
}

repositories {
  gradlePluginPortal()
  maven("https://eldonexus.de/repository/maven-releases/")
}

dependencies {
  implementation("com.diffplug.spotless:spotless-plugin-gradle:8.0.0")
  implementation("dev.denwav.hypo:hypo-asm:3.1.0")
  implementation("dev.denwav.hypo:hypo-asm-hydrate:3.1.0")
  implementation("net.strokkur.japutil:code-gen:0.1.3")
}

kotlin {
  jvmToolchain(25)
}
