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
package net.strokkur.commands.internal.minestom;

import com.google.auto.service.AutoService;
import net.strokkur.commands.internal.arguments.RequiredCommandArgument;
import net.strokkur.commands.internal.intermediate.executable.Executable;
import net.strokkur.commands.internal.minestom.arguments.MinestomArgumentType;
import net.strokkur.commands.internal.minestom.util.MinestomClasses;
import net.strokkur.commands.internal.minestom.util.MinestomUtils;
import net.strokkur.commands.internal.printer.PrintedAccessPath;
import net.strokkur.commands.internal.prototype.PrototypeNode;
import net.strokkur.commands.internal.prototype.PrototypeNodeBuilder;
import net.strokkur.jap.code.convert.ConvertToExpression;
import net.strokkur.jap.code.convert.ConvertToStatement;
import net.strokkur.jap.code.expression.CodeExpression;
import net.strokkur.jap.code.expression.Expressions;
import net.strokkur.jap.code.expression.builder.MethodInvocationBuilder;
import net.strokkur.jap.source.classmodel.SourceParameterLike;

import java.util.ArrayList;
import java.util.List;

@AutoService(PrototypeNodeBuilder.class)
public final class MinestomPrototypeNodeBuilder extends PrototypeNodeBuilder {

  // TODO: Executor wrappers are not supported.
  // TODO: Records are not supported.
  // TODO: Add sender type filtering.

  @Override
  protected CodeExpression getExecutes(PrototypeNode node, Executable executable) {
    final List<ConvertToExpression> expressions = new ArrayList<>();
    expressions.add(Expressions.lambda(
      List.of("sender", "context"),
      innerStatements(node, executable).toArray(ConvertToStatement[]::new)
    ));
    expressions.addAll(node.parentStream()
      .map(MinestomUtils::nameForNode)
      .map(Expressions::variable)
      .toList()
      .reversed()
    );

    return Expressions.methodInvocation(
      "addSyntax",
      expressions.toArray(ConvertToExpression[]::new)
    ).toExpression();
  }

  private List<ConvertToStatement> innerStatements(PrototypeNode node, Executable executable) {
    final List<ConvertToStatement> statements = new ArrayList<>();

    final PrintedAccessPath path = PrintedAccessPath.of(accessStack.reversed());
    statements.add(createCallStatement(node, path.getAccess(), executable));
    addRequiredPath(path);

    return statements;
  }

  @Override
  protected List<? extends ConvertToStatement> validationStatements(Executable executable) {
    //final ExecutorType executorType = executable.getAttributeNotNull(PaperAttributeKeys.EXECUTOR_TYPE);
    //if (executorType != ExecutorType.NONE) {
    //  return List.of(
    //    Statements.ifStmt(
    //      Expressions.variable("ctx").chainMethod("getSource").chainMethod("getExecutor")
    //        .instanceOf(executorType.classType(), "executor")
    //        .not(),
    //      Classes.SIMPLE_COMMAND_EXCEPTION_TYPE.ctor(
    //        Classes.LITERAL_MESSAGE.ctor(Expressions.string("This command requires %s %s executor!".formatted(
    //          executorType == ExecutorType.ENTITY ? "an" : "a",
    //          executorType.classType().toClassType().simpleName()
    //        )))
    //      ).setStyle(StyleConfig.MULTILINE).chainMethod("create").throwStmt()
    //    ),
    //    Statements.blank()
    //  );
    //}

    return List.of();
  }

  @Override
  protected ConvertToExpression expressionFromRequiredArgument(PrototypeNode node, RequiredCommandArgument req) {
    final MinestomArgumentType arg = (MinestomArgumentType) req.argumentType();
    final ConvertToExpression retriever = arg.retrieverWrap().apply(
      arg.retriever().apply(Expressions.variable(MinestomUtils.nameForArg(req)))
    );

    final boolean isPresent = node.isArgumentPresent(req.argumentName());
    if (req.argumentType().isOptional()) {
      final MethodInvocationBuilder builder = req.parameterType().withoutGenerics()
        .chainMethod(isPresent ? "of" : "empty");
      if (isPresent) {
        builder.addParameters(retriever);
      }
      return builder;
    } else {
      return isPresent ? retriever : Expressions.nullExpr();
    }
  }

  @Override
  protected ConvertToExpression convertUnparsedParameter(SourceParameterLike parameter) {
    if (parameter.type().isType(MinestomClasses.COMMAND_SENDER)) {
      return Expressions.variable("sender");
    }

    if (parameter.type().isType(MinestomClasses.COMMAND_CONTEXT)) {
      return Expressions.variable("context");
    }

    //if (parameter.hasAnnotationInherited(Executor.class)) {
    //  return Expressions.variable("executor");
    //}
    //if (parameter.type().isType(Classes.COMMAND_CONTEXT.typed(PaperClasses.COMMAND_SOURCE_STACK))) {
    //  return Expressions.variable("ctx");
    //}
    //if (parameter.type().isType(PaperClasses.COMMAND_SOURCE_STACK)) {
    //  return Expressions.variable("ctx").chainMethod("getSource");
    //}
    //if (parameter.type().isType(PaperClasses.COMMAND_SENDER)) {
    //  return Expressions.variable("ctx").chainMethod("getSource").chainMethod("getSender");
    //}
    //final DefaultExecutable.Type type = DefaultExecutable.Type.getType(parameter.type());
    //if (type == DefaultExecutable.Type.LIST || type == DefaultExecutable.Type.ARRAY) {
    //  return Objects.requireNonNull(type.getter());
    //}

    throw new IllegalStateException("Unknown parameter type: " + parameter.type().toType().fullyQualifiedName());
  }

}
