/*
 * StrokkCommands - A super simple annotation based zero-shade Paper command API library.
 * Copyright (C) 2025 Strokkur24
 *
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 2.1 of the License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library; if not, see <https://www.gnu.org/licenses/>.
 */
package net.strokkur.commands.internal.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.RoundEnvironment;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ElementResolutionValidatorTest {

  @TempDir
  Path tempDir;

  @Test
  void acceptsResolvedClassWithGenericsRecordsAndNestedTypes() throws IOException {
    final Map<String, Boolean> results = validateSources(Map.of(
      "test/valid/ResolvedCommand.java", """
        package test.valid;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;
        import net.strokkur.commands.Subcommand;

        import java.util.List;
        import java.util.Optional;

        @Command("valid")
        public final class ResolvedCommand {
          @Executes("run")
          void run(String arg, Optional<Integer> count) {}

          <T extends Comparable<T>> List<? extends T> genericHelper(T value) {
            return List.of(value);
          }

          @Subcommand("nested")
          record NestedRecord(String label) {
            @Executes
            void go() {}
          }
        }
        """
    ));

    assertEquals(Boolean.TRUE, results.get("test.valid.ResolvedCommand"));
  }

  @Test
  void acceptsResolvedClassInUnnamedPackage() throws IOException {
    final Map<String, Boolean> results = validateSources(Map.of(
      "DefaultPkgCommand.java", """
        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;

        @Command("defaultpkg")
        public final class DefaultPkgCommand {
          @Executes("ping")
          void ping(String sender) {}
        }
        """
    ));

    assertEquals(Boolean.TRUE, results.get("DefaultPkgCommand"));
  }

  @Test
  void handlesCyclicSubcommandFieldsWithoutStackOverflow() throws IOException {
    final Map<String, Boolean> results = validateSources(Map.of(
      "test/cyclic/CyclicCommand.java", """
        package test.cyclic;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Subcommand;

        @Command("cyclic")
        public final class CyclicCommand {
          @Subcommand("self")
          CyclicCommand self;
        }
        """
    ));

    assertEquals(Boolean.TRUE, results.get("test.cyclic.CyclicCommand"));
  }

  @Test
  void rejectsUnresolvedAnnotationsAndTypesAcrossElementKinds() throws IOException {
    final Map<String, Boolean> results = validateSources(Map.of(
      "test/broken/BrokenMethodAnno.java", """
        package test.broken;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;

        @Command("a")
        public final class BrokenMethodAnno {
          @Executes("foo")
          @MissingPermission("test.foo")
          void foo() {}
        }
        """,
      "test/broken/BrokenClassAnno.java", """
        package test.broken;

        import net.strokkur.commands.Command;

        @Command("b")
        @MissingClassAnno
        public final class BrokenClassAnno {}
        """,
      "test/broken/BrokenParamAnno.java", """
        package test.broken;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;

        @Command("c")
        public final class BrokenParamAnno {
          @Executes("foo")
          void foo(@MissingParamAnno String s) {}
        }
        """,
      "test/broken/BrokenFieldType.java", """
        package test.broken;

        import net.strokkur.commands.Command;

        @Command("d")
        public final class BrokenFieldType {
          MissingFieldType field;
        }
        """,
      "test/broken/ValidSibling.java", """
        package test.broken;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;

        @Command("ok")
        public final class ValidSibling {
          @Executes("ok")
          void ok() {}
        }
        """
    ));

    assertFalse(results.get("test.broken.BrokenMethodAnno"));
    assertFalse(results.get("test.broken.BrokenClassAnno"));
    assertFalse(results.get("test.broken.BrokenParamAnno"));
    assertFalse(results.get("test.broken.BrokenFieldType"));
    assertTrue(results.get("test.broken.ValidSibling"));
  }

  private Map<String, Boolean> validateSources(Map<String, String> sources) throws IOException {
    final JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    assertNotNull(compiler, "System JavaCompiler must be available");

    final Path sourceDir = tempDir.resolve("src");
    Files.createDirectories(sourceDir);
    for (Map.Entry<String, String> entry : sources.entrySet()) {
      final Path file = sourceDir.resolve(entry.getKey());
      Files.createDirectories(file.getParent());
      Files.writeString(file, entry.getValue(), StandardCharsets.UTF_8);
    }

    final Map<String, Boolean> results = new HashMap<>();
    final DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();

    try (StandardJavaFileManager fileManager = compiler.getStandardFileManager(
      diagnostics,
      Locale.ENGLISH,
      StandardCharsets.UTF_8
    )) {
      final List<Path> files = sources.keySet().stream().map(sourceDir::resolve).toList();
      final Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromPaths(files);
      final List<String> options = List.of(
        "-classpath", System.getProperty("java.class.path"),
        "-proc:only"
      );

      final JavaCompiler.CompilationTask task = compiler.getTask(
        new StringWriter(),
        fileManager,
        diagnostics,
        options,
        null,
        compilationUnits
      );
      task.setProcessors(List.of(new AbstractProcessor() {
        @Override
        public Set<String> getSupportedAnnotationTypes() {
          return Set.of("*");
        }

        @Override
        public SourceVersion getSupportedSourceVersion() {
          return SourceVersion.latestSupported();
        }

        @Override
        public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
          if (roundEnv.processingOver()) {
            return false;
          }
          for (Element root : roundEnv.getRootElements()) {
            if (root instanceof TypeElement typeElement) {
              results.put(typeElement.getQualifiedName().toString(), ElementResolutionValidator.isResolved(typeElement));
            }
          }
          return false;
        }
      }));
      task.call();
    }

    return results;
  }
}
