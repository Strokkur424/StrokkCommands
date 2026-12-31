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
package net.strokkur.commands.internal.paper;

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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnresolvedAnnotationCompilationTest {

  @TempDir
  Path tempDir;

  @Test
  void unresolvedPermissionOnExecutesMethodDoesNotCrashProcessor() throws IOException {
    final CompilationResult result = compile(List.of(
      new SourceFile("test/repro/TestCommand.java", """
        package test.repro;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;
        import org.bukkit.command.CommandSender;

        @Command("test")
        public final class TestCommand {
          @Executes("foo")
          @Permission("test.foo")
          void foo(CommandSender sender) {
            sender.sendMessage("foo");
          }
        }
        """)
    ));

    assertCleanCannotFindSymbolFailure(result, "Permission");
  }

  @Test
  void unresolvedAnnotationOnCommandClassDoesNotCrashProcessor() throws IOException {
    final CompilationResult result = compile(List.of(
      new SourceFile("test/repro/ClassAnnoCommand.java", """
        package test.repro;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;
        import org.bukkit.command.CommandSender;

        @Command("test")
        @UnresolvedClassAnnotation("bar")
        public final class ClassAnnoCommand {
          @Executes("foo")
          void foo(CommandSender sender) {
            sender.sendMessage("foo");
          }
        }
        """)
    ));

    assertCleanCannotFindSymbolFailure(result, "UnresolvedClassAnnotation");
  }

  @Test
  void unresolvedAnnotationOnParameterDoesNotCrashProcessor() throws IOException {
    final CompilationResult result = compile(List.of(
      new SourceFile("test/repro/ParamAnnoCommand.java", """
        package test.repro;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;
        import org.bukkit.command.CommandSender;

        @Command("test")
        public final class ParamAnnoCommand {
          @Executes("foo")
          void foo(CommandSender sender, @UnresolvedParamAnnotation String arg) {
            sender.sendMessage(arg);
          }
        }
        """)
    ));

    assertCleanCannotFindSymbolFailure(result, "UnresolvedParamAnnotation");
  }

  @Test
  void unresolvedAnnotationOnSubcommandFieldAndNestedClassDoesNotCrashProcessor() throws IOException {
    final CompilationResult result = compile(List.of(
      new SourceFile("test/repro/ExternalSub.java", """
        package test.repro;

        import net.strokkur.commands.Executes;
        import org.bukkit.command.CommandSender;

        public final class ExternalSub {
          @Executes("bar")
          @MissingSubPermission("test.sub")
          void bar(CommandSender sender) {
            sender.sendMessage("bar");
          }
        }
        """),
      new SourceFile("test/repro/SubcommandFieldCommand.java", """
        package test.repro;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Subcommand;

        @Command("parent")
        public final class SubcommandFieldCommand {
          @Subcommand("ext")
          ExternalSub ext = new ExternalSub();

          @Subcommand("nested")
          @MissingNestedAnnotation
          static final class NestedSub {
          }
        }
        """)
    ));

    assertCleanCannotFindSymbolFailure(result, "MissingSubPermission");
    assertCleanCannotFindSymbolFailure(result, "MissingNestedAnnotation");
  }

  @Test
  void unresolvedAnnotationOnRecordComponentDoesNotCrashProcessor() throws IOException {
    final CompilationResult result = compile(List.of(
      new SourceFile("test/repro/RecordAnnoCommand.java", """
        package test.repro;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;
        import org.bukkit.command.CommandSender;

        @Command("rec")
        public record RecordAnnoCommand(@UnresolvedRecordAnnotation String word) {
          @Executes
          void execute(CommandSender sender) {
            sender.sendMessage(word);
          }
        }
        """)
    ));

    assertCleanCannotFindSymbolFailure(result, "UnresolvedRecordAnnotation");
  }

  @Test
  void unresolvedMetaAnnotationDoesNotCrashProcessor() throws IOException {
    final CompilationResult result = compile(List.of(
      new SourceFile("test/repro/MetaAnnoCommand.java", """
        package test.repro;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;
        import org.bukkit.command.CommandSender;

        @UnresolvedMetaAnnotation
        @interface CustomMeta {}

        @Command("meta")
        public final class MetaAnnoCommand {
          @Executes("foo")
          @CustomMeta
          void foo(CommandSender sender) {
            sender.sendMessage("foo");
          }
        }
        """)
    ));

    assertCleanCannotFindSymbolFailure(result, "UnresolvedMetaAnnotation");
  }

  @Test
  void unresolvedAnnotationOnCustomRequirementProviderDoesNotCrashProcessor() throws IOException {
    final CompilationResult result = compile(List.of(
      new SourceFile("test/repro/BrokenProviderCommand.java", """
        package test.repro;

        import io.papermc.paper.command.brigadier.CommandSourceStack;
        import net.strokkur.commands.Command;
        import net.strokkur.commands.CustomRequirement;
        import net.strokkur.commands.Executes;
        import org.bukkit.command.CommandSender;

        @CustomRequirement
        @interface TestBrokenReq {}

        @Command("provider")
        public final class BrokenProviderCommand {
          @TestBrokenReq
          @UnresolvedProviderAnnotation
          public static boolean check(CommandSourceStack source) {
            return true;
          }

          @Executes("foo")
          void foo(CommandSender sender) {
            sender.sendMessage("foo");
          }
        }
        """)
    ));

    assertCleanCannotFindSymbolFailure(result, "UnresolvedProviderAnnotation");
  }

  @Test
  void unresolvedAnnotationOnDebugClassDoesNotCrashProcessor() throws IOException {
    final CompilationResult result = compile(List.of(
      new SourceFile("test/repro/BrokenDebugHolder.java", """
        package test.repro;

        import net.strokkur.commands.meta.StrokkCommandsDebug;

        @UnresolvedDebugAnnotation
        @StrokkCommandsDebug
        public final class BrokenDebugHolder {}
        """),
      new SourceFile("test/repro/SimpleDebugTargetCommand.java", """
        package test.repro;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;
        import org.bukkit.command.CommandSender;

        @Command("dbg")
        public final class SimpleDebugTargetCommand {
          @Executes("foo")
          void foo(CommandSender sender) {
            sender.sendMessage("foo");
          }
        }
        """)
    ));

    assertCleanCannotFindSymbolFailure(result, "UnresolvedDebugAnnotation");
  }

  @Test
  void unresolvedOnlyClassOnDebugAnnotationDoesNotCrashProcessor() throws IOException {
    final CompilationResult result = compile(List.of(
      new SourceFile("test/repro/BrokenDebugOnlyHolder.java", """
        package test.repro;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;
        import net.strokkur.commands.meta.StrokkCommandsDebug;
        import org.bukkit.command.CommandSender;

        @StrokkCommandsDebug(only = MissingOnlyClass.class)
        @Command("dbgonly")
        public final class BrokenDebugOnlyHolder {
          @Executes("foo")
          void foo(CommandSender sender) {
            sender.sendMessage("foo");
          }
        }
        """)
    ));

    assertCleanCannotFindSymbolFailure(result, "MissingOnlyClass");
  }

  @Test
  void unresolvedAnnotationOnCustomRequirementAnnotationDoesNotCrashProcessor() throws IOException {
    final CompilationResult result = compile(List.of(
      new SourceFile("test/repro/BrokenReqAnnotationCommand.java", """
        package test.repro;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.CustomRequirement;
        import net.strokkur.commands.Executes;
        import org.bukkit.command.CommandSender;

        @UnresolvedOnReqAnno
        @CustomRequirement
        @interface BrokenReqAnno {}

        @Command("reqanno")
        public final class BrokenReqAnnotationCommand {
          @Executes("foo")
          void foo(CommandSender sender) {
            sender.sendMessage("foo");
          }
        }
        """)
    ));

    assertCleanCannotFindSymbolFailure(result, "UnresolvedOnReqAnno");
  }

  @Test
  void unresolvedParameterTypeAndSuperclassDoNotCrashProcessor() throws IOException {
    final CompilationResult result = compile(List.of(
      new SourceFile("test/repro/UnresolvedTypeCommand.java", """
        package test.repro;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;
        import org.bukkit.command.CommandSender;

        @Command("badtype")
        public final class UnresolvedTypeCommand extends MissingBaseClass {
          @Executes("foo")
          void foo(CommandSender sender, MissingParamType arg) {
            sender.sendMessage("foo");
          }
        }
        """)
    ));

    assertCleanCannotFindSymbolFailure(result, "MissingBaseClass");
    assertCleanCannotFindSymbolFailure(result, "MissingParamType");
  }

  @Test
  void unresolvedAnnotationOnConstructorParameterAndHelperMethodDoesNotCrashProcessor() throws IOException {
    final CompilationResult result = compile(List.of(
      new SourceFile("test/repro/CtorAndHelperCommand.java", """
        package test.repro;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;
        import org.bukkit.command.CommandSender;

        @Command("ctorhelper")
        public final class CtorAndHelperCommand {
          public CtorAndHelperCommand(@MissingCtorAnno String name) {}

          @Executes("foo")
          void foo(CommandSender sender) {
            sender.sendMessage("foo");
          }

          @MissingHelperAnno
          void helper() {}
        }
        """)
    ));

    assertCleanCannotFindSymbolFailure(result, "MissingCtorAnno");
    assertCleanCannotFindSymbolFailure(result, "MissingHelperAnno");
  }

  @Test
  void unresolvedAnnotationValueClassDoesNotCrashProcessor() throws IOException {
    final CompilationResult result = compile(List.of(
      new SourceFile("test/repro/BrokenCustomArgCommand.java", """
        package test.repro;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;
        import net.strokkur.commands.paper.arguments.CustomArg;
        import org.bukkit.command.CommandSender;

        @Command("customarg")
        public final class BrokenCustomArgCommand {
          @Executes("foo")
          void foo(CommandSender sender, @CustomArg(MissingArgType.class) String arg) {
            sender.sendMessage(arg);
          }
        }
        """)
    ));

    assertCleanCannotFindSymbolFailure(result, "MissingArgType");
  }

  @Test
  void unresolvedTypeUseAnnotationOnGenericParameterDoesNotCrashProcessor() throws IOException {
    final CompilationResult result = compile(List.of(
      new SourceFile("test/repro/TypeUseAnnoCommand.java", """
        package test.repro;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;
        import org.bukkit.command.CommandSender;

        import java.util.Optional;

        @Command("typeuse")
        public final class TypeUseAnnoCommand {
          @Executes("foo")
          void foo(CommandSender sender, Optional<@UnresolvedTypeUse String> arg) {
            sender.sendMessage(arg.orElse("none"));
          }
        }
        """)
    ));

    assertCleanCannotFindSymbolFailure(result, "UnresolvedTypeUse");
  }

  @Test
  void validCommandGeneratesAlongsideUnresolvedCommand() throws IOException {
    final CompilationResult result = compile(List.of(
      new SourceFile("test/repro/GoodCommand.java", """
        package test.repro;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;
        import org.bukkit.command.CommandSender;

        @Command("good")
        public final class GoodCommand {
          @Executes("ok")
          void ok(CommandSender sender) {
            sender.sendMessage("ok");
          }
        }
        """),
      new SourceFile("test/repro/BrokenCommand.java", """
        package test.repro;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;
        import org.bukkit.command.CommandSender;

        @Command("broken")
        public final class BrokenCommand {
          @Executes("foo")
          @Permission("test.foo")
          void foo(CommandSender sender) {
            sender.sendMessage("foo");
          }
        }
        """)
    ));

    assertCleanCannotFindSymbolFailure(result, "Permission");
    assertTrue(
      Files.exists(result.generatedSourcesDir().resolve("test/repro/GoodCommandBrigadier.java")),
      "Valid command should still generate its Brigadier class"
    );
    assertFalse(
      Files.exists(result.generatedSourcesDir().resolve("test/repro/BrokenCommandBrigadier.java")),
      "Unresolved command should not generate a partial Brigadier class"
    );
  }

  @Test
  void resolvedPermissionOnExecutesMethodCompilesCleanly() throws IOException {
    final CompilationResult result = compile(List.of(
      new SourceFile("test/repro/ValidCommand.java", """
        package test.repro;

        import net.strokkur.commands.Command;
        import net.strokkur.commands.Executes;
        import net.strokkur.commands.permission.Permission;
        import org.bukkit.command.CommandSender;

        @Command("test")
        public final class ValidCommand {
          @Executes("foo")
          @Permission("test.foo")
          void foo(CommandSender sender) {
            sender.sendMessage("foo");
          }
        }
        """)
    ));

    assertTrue(result.success(), "Expected compilation to succeed, but got:\n" + result.formatDiagnostics());
    final Path generated = result.generatedSourcesDir().resolve("test/repro/ValidCommandBrigadier.java");
    assertTrue(Files.exists(generated), "Expected generated Brigadier class to exist");
    assertTrue(Files.readString(generated).contains("test.foo"), "Expected generated class to check permission");
  }

  private void assertCleanCannotFindSymbolFailure(CompilationResult result, String missingSymbol) {
    assertFalse(result.success(), "Expected compilation to fail for unresolved symbol " + missingSymbol);
    final String allOutput = result.formatDiagnostics();

    assertFalse(
      allOutput.contains("ClassCastException"),
      "Processor crashed with ClassCastException:\n" + allOutput
    );
    assertFalse(
      allOutput.contains("An error occurred"),
      "Processor emitted unexpected error:\n" + allOutput
    );
    assertFalse(
      allOutput.contains("IllegalArgumentException"),
      "Processor threw IllegalArgumentException:\n" + allOutput
    );
    assertFalse(
      allOutput.contains("Exception"),
      "Unexpected exception reported during compilation:\n" + allOutput
    );

    final boolean hasCannotFindSymbol = result.diagnostics().stream()
      .filter(d -> d.getKind() == Diagnostic.Kind.ERROR)
      .anyMatch(d -> {
        final String code = d.getCode();
        final String msg = d.getMessage(Locale.ENGLISH);
        final boolean isCantResolve = code != null && code.startsWith("compiler.err.cant.resolve")
          || msg.contains("cannot find symbol");
        return isCantResolve && msg.contains(missingSymbol);
      });
    assertTrue(
      hasCannotFindSymbol,
      "Expected javac 'cannot find symbol' error for " + missingSymbol + ", got:\n" + allOutput
    );
  }

  private CompilationResult compile(List<SourceFile> sources) throws IOException {
    final JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    assertNotNull(compiler, "System JavaCompiler must be available");

    final Path sourceDir = tempDir.resolve("src");
    final Path generatedDir = tempDir.resolve("generated");
    final Path classesDir = tempDir.resolve("classes");
    Files.createDirectories(sourceDir);
    Files.createDirectories(generatedDir);
    Files.createDirectories(classesDir);

    final List<Path> writtenFiles = new ArrayList<>();
    for (SourceFile source : sources) {
      final Path file = sourceDir.resolve(source.relativePath());
      Files.createDirectories(file.getParent());
      Files.writeString(file, source.content(), StandardCharsets.UTF_8);
      writtenFiles.add(file);
    }

    final DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
    final StringWriter compilerOutput = new StringWriter();

    try (StandardJavaFileManager fileManager = compiler.getStandardFileManager(
      diagnostics,
      Locale.ENGLISH,
      StandardCharsets.UTF_8
    )) {
      final Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromPaths(writtenFiles);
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
      task.setProcessors(List.of(new PaperStrokkCommandsProcessor()));

      final boolean success = Boolean.TRUE.equals(task.call());
      return new CompilationResult(success, diagnostics.getDiagnostics(), compilerOutput.toString(), generatedDir);
    }
  }

  private record SourceFile(String relativePath, String content) {}

  private record CompilationResult(
    boolean success,
    List<Diagnostic<? extends JavaFileObject>> diagnostics,
    String output,
    Path generatedSourcesDir
  ) {
    String formatDiagnostics() {
      final StringBuilder sb = new StringBuilder();
      if (!output.isBlank()) {
        sb.append("Compiler output:\n").append(output).append('\n');
      }
      for (Diagnostic<? extends JavaFileObject> diagnostic : diagnostics) {
        sb.append(diagnostic.getKind())
          .append(": ")
          .append(diagnostic.getMessage(Locale.ENGLISH))
          .append('\n');
      }
      return sb.toString();
    }
  }
}
