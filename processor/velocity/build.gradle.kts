plugins {
  id("commands-publish")
}

dependencies {
  api(project(":annotations-velocity"))
  api(project(":processor-common"))
  annotationProcessor(libs.auto.service)

  testImplementation(libs.velocity.api)
  testImplementation(platform(libs.junit.bom))
  testImplementation(libs.junit.jupiter)
  testRuntimeOnly(libs.junit.platform)
}

tasks {
  test {
    useJUnitPlatform()
    testLogging {
      events("skipped", "failed")
    }
  }
}
