plugins {
  id("commands-publish")
}

dependencies {
  api(project(":annotations-fidorial"))
  api(project(":processor-common"))
  annotationProcessor(libs.auto.service)
}
