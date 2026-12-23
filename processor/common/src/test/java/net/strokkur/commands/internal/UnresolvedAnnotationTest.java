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
package net.strokkur.commands.internal;

import net.strokkur.commands.Command;
import net.strokkur.commands.internal.intermediate.tree.CommandNode;
import net.strokkur.commands.internal.printer.CommonClassBuilder;
import net.strokkur.commands.internal.util.CommandInformation;
import net.strokkur.jap.source.classmodel.SourceClassLike;
import net.strokkur.jap.source.classmodel.SourceConstructor;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnresolvedAnnotationTest {

  @TempDir
  Path tempDir;

  @Test
  void unresolvedAnnotationIsSkippedInsteadOfCrashing() throws IOException {
    final List<Diagnostic<? extends JavaFileObject>> diagnostics = compile("""
      import net.strokkur.commands.Command;
      import net.strokkur.commands.Executes;

      @Command("test")
      public final class TestCommand {

        @Executes("foo")
        @MissingAnnotation("test.foo")
        void foo() {
        }
      }
      """);

    assertFalse(TestProcessor.processedClass, "command class with an unresolved annotation should be skipped");
    assertTrue(
      diagnostics.stream().anyMatch(diagnostic -> diagnostic.getKind() == Diagnostic.Kind.ERROR
        && diagnostic.getMessage(null).contains("cannot find symbol")),
      "javac should still report the missing symbol"
    );
    assertFalse(
      diagnostics.stream().anyMatch(diagnostic -> diagnostic.getMessage(null).contains("ClassCastException")),
      "the processor should not crash on the unresolved annotation type"
    );
    assertFalse(
      diagnostics.stream().anyMatch(diagnostic -> diagnostic.getMessage(null).contains("An error occurred")),
      "the processor should not emit its internal error for the skipped class"
    );
  }

  @Test
  void resolvedAnnotationIsStillProcessed() throws IOException {
    compile("""
      import net.strokkur.commands.Command;
      import net.strokkur.commands.Executes;

      @Command("test")
      public final class TestCommand {

        @Executes("foo")
        @Deprecated
        void foo() {
        }
      }
      """);

    assertTrue(TestProcessor.processedClass, "command class with only resolved annotations should still be processed");
  }

  private List<Diagnostic<? extends JavaFileObject>> compile(String source) throws IOException {
    final Path sourceFile = tempDir.resolve("TestCommand.java");
    Files.writeString(sourceFile, source);

    final JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    final DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
    try (StandardJavaFileManager fileManager = compiler.getStandardFileManager(diagnostics, null, null)) {
      final Iterable<? extends JavaFileObject> units = fileManager.getJavaFileObjects(sourceFile);
      final JavaCompiler.CompilationTask task = compiler.getTask(
        null,
        fileManager,
        diagnostics,
        List.of("-proc:only", "-classpath", System.getProperty("java.class.path")),
        null,
        units
      );
      TestProcessor.processedClass = false;
      task.setProcessors(List.of(new TestProcessor()));
      task.call();
    }

    return diagnostics.getDiagnostics();
  }

  private static final class TestProcessor extends StrokkCommandsProcessor<Command, TestCommandInformation> {
    static boolean processedClass = false;

    @Override
    protected Class<Command> targetAnnotationClass() {
      return Command.class;
    }

    @Override
    protected CommonClassBuilder<TestCommandInformation> createBuilder(CommandNode node, TestCommandInformation commandInformation) {
      throw new UnsupportedOperationException("createBuilder is not used in this test");
    }

    @Override
    protected TestCommandInformation getCommandInformation(SourceClassLike sourceClass) {
      processedClass = true;
      return new TestCommandInformation(sourceClass);
    }
  }

  private record TestCommandInformation(SourceClassLike sourceClass) implements CommandInformation {
    @Override
    public String name() {
      return "test";
    }

    @Override
    public @Nullable SourceConstructor constructor() {
      return null;
    }

    @Override
    public @Nullable String[] aliases() {
      return null;
    }

    @Override
    public boolean useInjection() {
      return false;
    }
  }
}
