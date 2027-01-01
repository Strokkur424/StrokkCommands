/*
 * StrokkCommands - A super simple annotation-based zero-shade Minecraft command API library.
 * Copyright (C) 2027 Strokkur24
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
package net.strokkur.commands.internal.prototype;

import net.strokkur.commands.internal.arguments.CommandArgument;
import net.strokkur.commands.internal.arguments.LiteralCommandArgument;
import net.strokkur.commands.internal.arguments.MultiLiteralCommandArgument;
import net.strokkur.commands.internal.arguments.RequiredCommandArgument;
import net.strokkur.commands.internal.exceptions.ParameterArgumentException;
import net.strokkur.commands.internal.intermediate.access.ExecuteAccess;
import net.strokkur.commands.internal.intermediate.attributes.AttributeKey;
import net.strokkur.commands.internal.intermediate.executable.DefaultExecutable;
import net.strokkur.commands.internal.intermediate.executable.Executable;
import net.strokkur.commands.internal.intermediate.executable.UnparsedCommandParameter;
import net.strokkur.commands.internal.intermediate.record.RecordArguments;
import net.strokkur.commands.internal.intermediate.registrable.ExecutorWrapperProvider;
import net.strokkur.commands.internal.intermediate.registrable.RequirementProvider;
import net.strokkur.commands.internal.intermediate.registrable.SuggestionProvider;
import net.strokkur.commands.internal.intermediate.tree.ArgumentNode;
import net.strokkur.commands.internal.intermediate.tree.CommandNode;
import net.strokkur.commands.internal.printer.PrintedAccessPath;
import net.strokkur.commands.internal.prototype.requirements.ComparableRequirement;
import net.strokkur.commands.internal.util.Classes;
import net.strokkur.commands.internal.util.ForwardingMessagerWrapper;
import net.strokkur.jap.code.classmodel.CodeBlock;
import net.strokkur.jap.code.convert.ConvertToExpression;
import net.strokkur.jap.code.convert.ConvertToFieldMethodSource;
import net.strokkur.jap.code.convert.ConvertToStatement;
import net.strokkur.jap.code.expression.CodeExpression;
import net.strokkur.jap.code.expression.Expressions;
import net.strokkur.jap.code.expression.builder.ConstructorInvocationBuilder;
import net.strokkur.jap.code.expression.builder.MethodInvocationBuilder;
import net.strokkur.jap.code.statement.Statements;
import net.strokkur.jap.code.type.CodeClassType;
import net.strokkur.jap.code.type.CodeType;
import net.strokkur.jap.code.type.CodeTypes;
import net.strokkur.jap.code.util.StyleConfig;
import net.strokkur.jap.source.classmodel.SourceMethodParameter;
import net.strokkur.jap.source.classmodel.SourceParameterLike;
import org.jetbrains.annotations.MustBeInvokedByOverriders;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.Set;

/// This class is supposed to be re-created each time a new command class is printed.
/// For this reason, no reset method, or similar, is provided.
public abstract class PrototypeNodeBuilder implements ForwardingMessagerWrapper {
  private final Deque<RecordArguments> recordStack = new ArrayDeque<>();
  private final Deque<ExecutorWrapperProvider> executorWrapperStack = new ArrayDeque<>();

  protected final Set<PrintedAccessPath> requiredPaths = new HashSet<>();
  private final Deque<ExecuteAccess<?>> accessStack = new ArrayDeque<>();
  private final Deque<String> literalQueue = new ArrayDeque<>();

  protected final List<String> warnings = new ArrayList<>();
  protected final List<String> errors = new ArrayList<>();

  public static PrototypeNodeBuilder create() {
    return ServiceLoader.load(PrototypeNodeBuilder.class, PrototypeNode.class.getClassLoader())
      .findFirst()
      .orElseThrow(() -> new RuntimeException("No implementation of PrototypeNodeBuilder found."));
  }

  /// Gets initial validation statements to be put into an executes-block. This is used for stuff
  /// like sender filtering.
  protected abstract List<? extends ConvertToStatement> validationStatements(Executable executable);

  /// Converts a non-argument parameter into an expression.
  protected abstract ConvertToExpression convertUnparsedParameter(SourceParameterLike parameter, @Nullable ParameterArgumentException ex)
    throws ParameterArgumentException;

  public PrototypeRoot createRoot(CommandNode rootNode) {
    final PrototypeRoot root = new PrototypeRoot(rootNode.name());

    scope(rootNode, () -> {
      handleAttributes(root, rootNode);
      for (CommandNode child : rootNode.children()) {
        appendTo(root, child);
      }
    });

    return root;
  }

  @MustBeInvokedByOverriders
  protected void handleAttributes(PrototypeNode prototype, CommandNode node) {
    if (node.hasAttribute(AttributeKey.SUGGESTION_PROVIDER)) {
      final SuggestionProvider provider = node.getAttributeNotNull(AttributeKey.SUGGESTION_PROVIDER);
      if (prototype.suggests == null) {
        prototype.suggests = provider;
      } else if (!prototype.suggests.equals(provider)) {
        warnings.add("Command with path '" + prototype.toCommandString() + "' has conflicting suggestion providers!");
      }
    }

    if (node.hasAttribute(AttributeKey.REQUIREMENT_PROVIDER)) {
      final RequirementProvider provider = node.getAttributeNotNull(AttributeKey.REQUIREMENT_PROVIDER);
      if (!prototype.addRequirement(ComparableRequirement.provided(provider))) {
        warnings.add("Command with path '" + prototype.toCommandString() + "' has duplicate requirement providers!");
      }
    }

    final Executable executable = node.getAttribute(AttributeKey.EXECUTABLE);
    if (executable != null) {
      if (prototype.executes == null) {
        scopeLiteralQueueAccess(prototype, () -> prototype.executes = getExecutes(prototype, executable));
      } else {
        warnings.add("Command with path '" + prototype.toCommandString() + "' has conflicting executes declarations!");
      }
    }

    final DefaultExecutable defaultExecutable = node.getAttribute(AttributeKey.DEFAULT_EXECUTABLE);
    if (defaultExecutable != null) {
      scopeLiteralQueueAccess(prototype, () -> prototype.defaultExecutes = getExecutes(prototype, defaultExecutable));
    }
  }

  private void appendTo(PrototypeNode prototype, CommandNode node) {
    scope(node, () -> {
      if (node instanceof ArgumentNode arg) {
        switch (arg.argument()) {
          case LiteralCommandArgument(String lit, boolean isArgumentParam, boolean ignored) -> {
            appendLiteralTo(prototype, node, lit, isArgumentParam);
          }
          case MultiLiteralCommandArgument(List<String> literals, boolean ignored) -> {
            literals.forEach(lit -> appendLiteralTo(prototype, node, lit, true));
          }
          case RequiredCommandArgument req -> {
            final Optional<PrototypeArgument> found = prototype.findChild(
              PrototypeArgument.class,
              p -> p.argumentType.equals(req.argumentType()) || p.name.equals(req.argumentName())
            );

            final PrototypeArgument next;
            if (found.isEmpty()) {
              next = new PrototypeArgument(req.argumentName(), req.argumentType());
              prototype.addChild(next);
            } else {
              next = found.get();

              // Do validation to ensure both argument type and name match, otherwise something went wrong.
              if (!next.argumentType.argumentTypeIdentifier().equals(req.argumentType().argumentTypeIdentifier())) {
                // Different argument type, but same name.
                errors.add("Argument named " + req.argumentName() + " defined twice with different types. (Path: " + next.toCommandString() + ")");
                return;
              } else if (!next.name.equals(req.argumentName())) {
                // Different argument names, but same type.
                errors.add("Argument named %s clashes with argument named %s, as they have the same type. (Path: %s)".formatted(
                  req.argumentName(), next.name, next.toCommandString()
                ));
                return;
              }
            }
            handleAttributes(next, node);
            node.children().forEach(child -> appendTo(next, child));
          }
          default -> throw new IllegalStateException("Illegal argument node type: " + arg.argument().getClass());
        }
      } else {
        handleAttributes(prototype, node);
        node.children().forEach(child -> appendTo(prototype, child));
      }
    });
  }

  private void appendLiteralTo(PrototypeNode prototype, CommandNode node, String literal, boolean argumentParam) {
    final Optional<PrototypeLiteral> found = prototype.findChild(PrototypeLiteral.class, p -> p.literal.equals(literal));
    final PrototypeNode next;
    if (found.isEmpty()) {
      next = new PrototypeLiteral(literal);
      prototype.addChild(next);
    } else {
      next = found.get();
    }

    if (argumentParam) {
      literalQueue.push(literal);
    }
    handleAttributes(next, node);
    node.children().forEach(child -> appendTo(next, child));
    if (argumentParam) {
      literalQueue.pop();
    }
  }

  //
  // Executes block creation.
  //

  private CodeExpression getExecutes(PrototypeNode node, Executable executable) throws ParameterArgumentException {
    final List<ConvertToStatement> statements = new ArrayList<>(validationStatements(executable));

    if (!recordStack.isEmpty()) {
      final RecordArguments args = recordStack.peek();
      final ConstructorInvocationBuilder builder = args.record().ctor();
      builder.setStyle(StyleConfig.MULTILINE);

      args.parameters().stream()
        .map(param -> switch (param) {
          case CommandArgument arg -> getArgumentValueExpr(node, arg);
          case UnparsedCommandParameter(SourceParameterLike parameter, ParameterArgumentException ex) -> convertUnparsedParameter(parameter, ex);
        }).forEach(builder::addParameters);

      statements.add(createCallStatement(node, builder, executable));
    } else {
      final PrintedAccessPath path = PrintedAccessPath.of(accessStack.reversed());
      statements.add(createCallStatement(node, path.getAccess(), executable));
      addRequiredPath(path);
    }

    statements.add(Statements.returnStmt(Classes.COMMAND.chainField("SINGLE_SUCCESS")));

    CodeExpression out = Expressions.lambda("ctx", CodeBlock.of(statements));
    for (ExecutorWrapperProvider wrapper : executorWrapperStack.reversed()) {
      out = wrapWithExecutorWrapper(out, executable, wrapper);
    }

    return out;
  }

  private CodeExpression wrapWithExecutorWrapper(CodeExpression expr, Executable exec, ExecutorWrapperProvider provider) throws ParameterArgumentException {
    final MethodInvocationBuilder builder = provider.wrapperMethod().enclosed().toClassType().chainMethod(provider.wrapperMethod().name());
    builder.addParameters(expr);
    if (provider.wrapperType().withMethod()) {
      final MethodInvocationBuilder ref = Expressions.methodInvocation("getMethodReflectively");
      ref.addParameters(exec.sourceClass().toClassType().chainField("class"));
      ref.addParameters(Expressions.string(exec.executesMethod().name()));
      for (SourceMethodParameter parameter : exec.executesMethod().parameters()) {
        final CodeType type = parameter.type().toType() instanceof CodeClassType cct ?
          cct.withoutGenerics() :
          parameter.type().toType();
        ref.addParameters(type.chainField("class"));
      }
      builder.addParameters(ref);
    }
    return builder.toExpression();
  }

  private ConvertToStatement createCallStatement(PrototypeNode node, ConvertToFieldMethodSource source, Executable executable) throws ParameterArgumentException {
    final MethodInvocationBuilder builder = source.chainMethod(executable.executesMethod().name());

    executable.parameters()
      .forEach(arg -> builder.addParameters(switch (arg) {
        case CommandArgument argument -> getArgumentValueExpr(node, argument);
        case UnparsedCommandParameter(SourceParameterLike parameter, ParameterArgumentException ex) -> convertUnparsedParameter(parameter, ex);
      }));

    if (executable.parameters().size() > 1) {
      builder.setStyle(StyleConfig.MULTILINE);
    }

    return builder;
  }

  private ConvertToExpression yieldLiteralArgumentExpr(CommandArgument arg) {
    if (arg.isOptional()) {
      if (literalQueue.isEmpty()) {
        return CodeTypes.of(Optional.class).chainMethod("empty");
      } else {
        return CodeTypes.of(Optional.class).chainMethod("of")
          .addParameters(Expressions.string(literalQueue.removeLast()));
      }
    } else {
      if (literalQueue.isEmpty()) {
        return Expressions.nullExpr();
      } else {
        return Expressions.string(literalQueue.removeLast());
      }
    }
  }

  protected ConvertToExpression expressionFromRequiredArgument(PrototypeNode node, RequiredCommandArgument req) {
    final boolean isPresent = node.isArgumentPresent(req.argumentName());
    if (req.argumentType().isOptional()) {
      final MethodInvocationBuilder builder = req.parameterType().withoutGenerics()
        .chainMethod(isPresent ? "of" : "empty");
      if (isPresent) {
        builder.addParameters(req.argumentType().retriever());
      }
      return builder;
    } else {
      return isPresent ? req.argumentType().retriever() : Expressions.nullExpr();
    }
  }

  private ConvertToExpression getArgumentValueExpr(PrototypeNode node, CommandArgument argument) {
    return switch (argument) {
      case RequiredCommandArgument required -> expressionFromRequiredArgument(node, required);
      case LiteralCommandArgument lit -> yieldLiteralArgumentExpr(lit);
      case MultiLiteralCommandArgument multiLit -> yieldLiteralArgumentExpr(multiLit);
      default -> throw new IllegalStateException("Unexpected argument type: " + argument.getClass().getName());
    };
  }

  private void scope(CommandNode node, Runnable run) {
    final Optional<ExecuteAccess<?>> access = node.getAttributeOptional(AttributeKey.ACCESS);
    final Optional<RecordArguments> recordArguments = node.getAttributeOptional(AttributeKey.RECORD_ARGUMENTS);
    final Optional<ExecutorWrapperProvider> executorWrapper = node.getAttributeOptional(AttributeKey.EXECUTOR_WRAPPER);
    final boolean executorWrapperUnset = node.getAttributeNotNull(AttributeKey.EXECUTOR_WRAPPER_UNSET);

    access.ifPresent(accessStack::push);
    recordArguments.ifPresent(recordStack::push);

    final Deque<ExecutorWrapperProvider> storedWrappers;
    if (executorWrapperUnset) {
      storedWrappers = new ArrayDeque<>(executorWrapperStack);
      executorWrapperStack.clear();
    } else {
      storedWrappers = null;
      executorWrapper.ifPresent(executorWrapperStack::push);
    }

    run.run();

    access.ifPresent(ignored -> accessStack.pop());
    recordArguments.ifPresent(ignored -> recordStack.pop());
    if (executorWrapperUnset) {
      executorWrapperStack.addAll(storedWrappers);
    } else {
      executorWrapper.ifPresent(ignored -> executorWrapperStack.pop());
    }
  }

  private void scopeLiteralQueueAccess(PrototypeNode node, Runnable run) {
    final Deque<String> stored = new ArrayDeque<>(literalQueue);
    run.run();
    if (!literalQueue.isEmpty()) {
      warnings.add("Literal queue was not empty after code block for path '" + node.toCommandString() + "'. You should report this.");
      literalQueue.clear();
    }
    literalQueue.addAll(stored);
  }

  private void addRequiredPath(PrintedAccessPath path) {
    requiredPaths.add(path);
  }

  //
  // Getters
  //

  public Set<PrintedAccessPath> requiredPaths() {
    return requiredPaths;
  }

  public List<String> warnings() {
    return warnings;
  }

  public List<String> errors() {
    return errors;
  }
}
