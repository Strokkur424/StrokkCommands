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
package net.strokkur.commands.internal.velocity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.tools.Diagnostic;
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
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VelocityUnresolvedAnnotationCompilationTest {

  @TempDir
  Path tempDir;

  @Test
  void unresolvedPermissionOnExecutesMethodDoesNotCrashVelocityProcessor() throws IOException {
    final Path sourceDir = tempDir.resolve("src");
    final Path generatedDir = tempDir.resolve("generated");
    final Path classesDir = tempDir.resolve("classes");
    Files.createDirectories(sourceDir);
    Files.createDirectories(generatedDir);
    Files.createDirectories(classesDir);

    final Path sourceFile = sourceDir.resolve("test/repro/VelocityTestCommand.java");
    Files.createDirectories(sourceFile.getParent());
    Files.writeString(sourceFile, """
      package test.repro;

      import com.velocitypowered.api.command.CommandSource;
      import net.strokkur.commands.Command;
      import net.strokkur.commands.Executes;

      @Command("vtest")
      public final class VelocityTestCommand {
        @Executes("foo")
        @Permission("test.foo")
        void foo(CommandSource source) {
          source.sendPlainMessage("foo");
        }
      }
      """, StandardCharsets.UTF_8);

    final JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    assertNotNull(compiler, "System JavaCompiler must be available");

    final DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
    final StringWriter compilerOutput = new StringWriter();

    final boolean success;
    try (StandardJavaFileManager fileManager = compiler.getStandardFileManager(
      diagnostics,
      Locale.ENGLISH,
      StandardCharsets.UTF_8
    )) {
      final Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromPaths(List.of(sourceFile));
      final List<String> options = List.of(
        "-classpath", System.getProperty("java.class.path"),
        "-d", classesDir.toString(),
        "-s", generatedDir.toString()
      );

      final JavaCompiler.CompilationTask task = compiler.getTask(
        compilerOutput,
        fileManager,
        diagnostics,
        options,
        null,
        compilationUnits
      );
      task.setLocale(Locale.ENGLISH);
      task.setProcessors(List.of(new VelocityStrokkCommandsProcessor()));

      success = Boolean.TRUE.equals(task.call());
    }

    assertFalse(success, "Expected compilation to fail for unresolved Permission");
    final StringBuilder outputBuilder = new StringBuilder(compilerOutput.toString());
    for (Diagnostic<? extends JavaFileObject> diagnostic : diagnostics.getDiagnostics()) {
      outputBuilder.append(diagnostic.getKind())
        .append(": ")
        .append(diagnostic.getMessage(Locale.ENGLISH))
        .append('\n');
    }
    final String allOutput = outputBuilder.toString();

    assertFalse(allOutput.contains("ClassCastException"), "Processor crashed with ClassCastException:\n" + allOutput);
    assertFalse(allOutput.contains("An error occurred"), "Processor emitted unexpected error:\n" + allOutput);
    assertFalse(allOutput.contains("Exception"), "Unexpected exception reported during compilation:\n" + allOutput);
    assertTrue(
      diagnostics.getDiagnostics().stream()
        .filter(d -> d.getKind() == Diagnostic.Kind.ERROR)
        .anyMatch(d -> {
          final String code = d.getCode();
          final String msg = d.getMessage(Locale.ENGLISH);
          final boolean isCantResolve = code != null && code.startsWith("compiler.err.cant.resolve")
            || msg.contains("cannot find symbol");
          return isCantResolve && msg.contains("Permission");
        }),
      "Expected javac 'cannot find symbol' error for Permission, got:\n" + allOutput
    );
  }

  @Test
  void resolvedPermissionOnExecutesMethodCompilesCleanlyOnVelocity() throws IOException {
    final Path sourceDir = tempDir.resolve("src");
    final Path generatedDir = tempDir.resolve("generated");
    final Path classesDir = tempDir.resolve("classes");
    Files.createDirectories(sourceDir);
    Files.createDirectories(generatedDir);
    Files.createDirectories(classesDir);

    final Path sourceFile = sourceDir.resolve("test/repro/VelocityValidCommand.java");
    Files.createDirectories(sourceFile.getParent());
    Files.writeString(sourceFile, """
      package test.repro;

      import com.velocitypowered.api.command.CommandSource;
      import net.strokkur.commands.Command;
      import net.strokkur.commands.Executes;
      import net.strokkur.commands.permission.Permission;

      @Command("vtest")
      public final class VelocityValidCommand {
        @Executes("foo")
        @Permission("test.foo")
        void foo(CommandSource source) {
          source.sendPlainMessage("foo");
        }
      }
      """, StandardCharsets.UTF_8);

    final JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    assertNotNull(compiler, "System JavaCompiler must be available");

    final DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
    final StringWriter compilerOutput = new StringWriter();

    final boolean success;
    try (StandardJavaFileManager fileManager = compiler.getStandardFileManager(
      diagnostics,
      Locale.ENGLISH,
      StandardCharsets.UTF_8
    )) {
      final Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromPaths(List.of(sourceFile));
      final List<String> options = List.of(
        "-classpath", System.getProperty("java.class.path"),
        "-d", classesDir.toString(),
        "-s", generatedDir.toString()
      );

      final JavaCompiler.CompilationTask task = compiler.getTask(
        compilerOutput,
        fileManager,
        diagnostics,
        options,
        null,
        compilationUnits
      );
      task.setLocale(Locale.ENGLISH);
      task.setProcessors(List.of(new VelocityStrokkCommandsProcessor()));

      success = Boolean.TRUE.equals(task.call());
    }

    assertTrue(success, "Expected compilation to succeed, got:\n" + compilerOutput);
    final Path generated = generatedDir.resolve("test/repro/VelocityValidCommandBrigadier.java");
    assertTrue(Files.exists(generated), "Expected generated Velocity Brigadier class to exist");
    assertTrue(Files.readString(generated).contains("test.foo"), "Expected generated class to check permission");
  }
}
