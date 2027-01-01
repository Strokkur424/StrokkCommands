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
package net.strokkur.commands.internal.paper;

import com.google.auto.service.AutoService;
import net.strokkur.commands.internal.PlatformUtils;
import net.strokkur.commands.internal.arguments.RequiredCommandArgument;
import net.strokkur.commands.internal.exceptions.AnnotationException;
import net.strokkur.commands.internal.exceptions.ParameterArgumentException;
import net.strokkur.commands.internal.exceptions.UnknownSenderException;
import net.strokkur.commands.internal.intermediate.executable.CommandParameter;
import net.strokkur.commands.internal.intermediate.executable.Executable;
import net.strokkur.commands.internal.intermediate.executable.UnparsedCommandParameter;
import net.strokkur.commands.internal.intermediate.tree.ArgumentNode;
import net.strokkur.commands.internal.intermediate.tree.CommandNode;
import net.strokkur.commands.internal.paper.util.ExecutorType;
import net.strokkur.commands.internal.paper.util.PaperAttributeKeys;
import net.strokkur.commands.internal.paper.util.PaperClasses;
import net.strokkur.commands.internal.prototype.PrototypeNode;
import net.strokkur.commands.internal.prototype.requirements.ComparableRequirement;
import net.strokkur.commands.internal.prototype.requirements.PermissionRequirement;
import net.strokkur.commands.paper.DefaultToExecutor;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.paper.RequiresOP;
import net.strokkur.commands.permission.Permission;
import net.strokkur.jap.code.convert.ConvertToExpression;
import net.strokkur.jap.code.expression.Expressions;
import net.strokkur.jap.code.expression.builder.InvocationChainBuilder;
import net.strokkur.jap.code.type.CodeClassType;
import net.strokkur.jap.source.annotation.AnnotationsHolder;
import net.strokkur.jap.source.classmodel.SourceParameterLike;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@AutoService(PlatformUtils.class)
public final class PaperPlatformUtils implements PlatformUtils {

  @Override
  public void populateExecutesNode(Executable executable, CommandNode rootNode, CommandNode endNode, List<CommandParameter> parameters) throws UnknownSenderException {
    final ExecutorType type = getExecutorType(rootNode, parameters);
    executable.setAttribute(PaperAttributeKeys.EXECUTOR_TYPE, type);
    endNode.setAttribute(PaperAttributeKeys.EXECUTOR_TYPE, type);
  }

  @Override
  public void populateNode(AnnotationsHolder holder, CommandNode node) {
    final List<String> permission = holder.findAnnotationValue(Permission.class).stream()
      .map(Permission::value)
      .toList();

    if (!permission.isEmpty()) {
      node.forEachChildElseSelf(n -> n.editAttributeMutable(
        PaperAttributeKeys.PERMISSIONS,
        s -> s.addAll(permission),
        () -> new HashSet<>(permission)
      ));
    }

    if (holder.hasAnnotationInherited(RequiresOP.class)) {
      node.setAttribute(PaperAttributeKeys.REQUIRES_OP, true);
    }
  }

  @Override
  public boolean mayParameterBeArgument(SourceParameterLike param) {
    return !param.hasAnnotation(Executor.class);
  }

  @Override
  public void processCommandArgument(RequiredCommandArgument commandArgument, SourceParameterLike parameter) {
    if (parameter.hasAnnotation(DefaultToExecutor.class)) {
      commandArgument.setAttribute(PaperAttributeKeys.DEFAULTS_TO_EXECUTOR, true);
    }
  }

  @Override
  public boolean isArgumentOptional(CommandParameter param) {
    return param instanceof RequiredCommandArgument req && req.getAttributeNotNull(PaperAttributeKeys.DEFAULTS_TO_EXECUTOR);
  }

  @Override
  public CodeClassType platformType() {
    return PaperClasses.COMMAND_SOURCE_STACK.toClassType();
  }

  @Override
  public void preProcess(PrototypeNode node) {
    PlatformUtils.super.preProcess(node);

    // Handle op
    // - move up if all child nodes have it as well,
    // - clear from all children nodes if current node has it.
    if (!node.requires().containsKey("op") && !node.children().isEmpty()) {
      final boolean allRequireOp = node.children().stream().allMatch(sub -> sub.requires().containsKey("op"));
      if (allRequireOp) {
        node.requires().put("op", ComparableRequirement.flag(
          "op",
          Expressions.variable("source").chainMethod("getSender").chainMethod("isOp")
        ));
      }
    }
    if (node.requires().containsKey("op")) {
      node.forEachChild(sub -> sub.requires().remove("op"));
    }
  }

  @Override
  public PermissionRequirement permissionRequirement(Set<String> permissions) {
    return new PermissionRequirement(permissions) {
      @Override
      protected ConvertToExpression permToExpr(String perm) {
        return Expressions.variable("source").chainMethod("getSender").chainMethod("hasPermission", Expressions.string(perm));
      }
    };
  }

  @Override
  public InvocationChainBuilder literalBuilder(ConvertToExpression name) {
    return PaperClasses.COMMANDS.chainBuilder()
      .chainMethod("literal", name);
  }

  @Override
  public InvocationChainBuilder argumentBuilder(ConvertToExpression name, ConvertToExpression argument) {
    return PaperClasses.COMMANDS.chainBuilder()
      .chainMethod("argument", name, argument);
  }

  //
  // Utils
  //

  private ExecutorType getExecutorType(CommandNode rootNode, List<CommandParameter> parameters) throws AnnotationException {
    ExecutorType type = ExecutorType.NONE;
    for (CommandParameter parameter : parameters) {
      final SourceParameterLike param;
      if (parameter instanceof UnparsedCommandParameter(SourceParameterLike p, ParameterArgumentException ignored)) {
        param = p;
      } else if (parameter instanceof RequiredCommandArgument req) {
        param = req.parameter();
      } else {
        continue;
      }

      if (param.hasAnnotation(DefaultToExecutor.class)) {
        if (rootNode.stream().anyMatch(node -> node instanceof ArgumentNode arg &&
          arg.argument() instanceof RequiredCommandArgument req &&
          req.parameter().equals(param))) {
          // This argument exists on this command node path; the executor default is not used
          continue;
        }
      }

      if (!param.hasAnnotationInherited(Executor.class) && !param.hasAnnotation(DefaultToExecutor.class)) {
        continue;
      }

      if (param.type().isType(PaperClasses.PLAYER)) {
        return ExecutorType.PLAYER;
      }

      if (param.type().isType(PaperClasses.ENTITY)) {
        type = ExecutorType.ENTITY;
        continue;
      }

      throw new AnnotationException("Illegal class annotated with @Executor", param);
    }

    return type;
  }
}
