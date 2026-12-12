plugins {
  id("commands-publish")
}

dependencies {
  api(project(":annotations-minestom"))
  api(project(":processor-common"))
  annotationProcessor(libs.auto.service)
}
