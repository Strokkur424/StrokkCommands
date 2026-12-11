package net.strokkur.build.fidorial

import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFile
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

abstract class DownloadFidorial : DefaultTask() {

  @get:Input
  abstract val downloadLink: Property<String>

  @get:OutputFile
  val serverFile: Provider<RegularFile> = project.layout.buildDirectory.file("fidorial/server.jar")

  @TaskAction
  fun download() {
    val response = HttpClient.newBuilder()
      .followRedirects(HttpClient.Redirect.ALWAYS)
      .build()
      .send(
        HttpRequest.newBuilder(downloadLink.map { URI.create(it) }.get())
          .header("User-Agent", "Strokkur424/StrokkCommands (strokkur.24@gmail.com)")
          .GET()
          .build(),
        HttpResponse.BodyHandlers.ofFile(serverFile.get().asFile.toPath())
      )
    if (response.statusCode() !in 200..299) {
      throw RuntimeException("Failed to download server from $serverFile")
    }
  }
}
