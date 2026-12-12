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

import net.strokkur.commands.internal.BuildConstants;
import net.strokkur.commands.internal.intermediate.tree.CommandNode;
import net.strokkur.commands.internal.minestom.arguments.MinestomArgumentType;
import net.strokkur.commands.internal.minestom.util.MinestomClasses;
import net.strokkur.commands.internal.minestom.util.MinestomCommandInformation;
import net.strokkur.commands.internal.minestom.util.MinestomUtils;
import net.strokkur.commands.internal.printer.CommonClassBuilder;
import net.strokkur.commands.internal.printer.PrintedAccessPath;
import net.strokkur.commands.internal.prototype.PrototypeArgument;
import net.strokkur.commands.internal.prototype.PrototypeLiteral;
import net.strokkur.commands.internal.prototype.PrototypeNode;
import net.strokkur.commands.internal.prototype.PrototypeNodeBuilder;
import net.strokkur.commands.internal.prototype.PrototypeRoot;
import net.strokkur.jap.code.classmodel.CodeClass;
import net.strokkur.jap.code.classmodel.CodeField;
import net.strokkur.jap.code.classmodel.CodeMethod;
import net.strokkur.jap.code.classmodel.CodeParameterDefinition;
import net.strokkur.jap.code.classmodel.builder.ClassBuilder;
import net.strokkur.jap.code.classmodel.builder.MethodBuilder;
import net.strokkur.jap.code.convert.ConvertToExpression;
import net.strokkur.jap.code.convert.ConvertToMethod;
import net.strokkur.jap.code.convert.ConvertToStatement;
import net.strokkur.jap.code.documentation.CodeDocumentation;
import net.strokkur.jap.code.expression.CodeExpression;
import net.strokkur.jap.code.expression.Expressions;
import net.strokkur.jap.code.statement.Statements;
import net.strokkur.jap.code.type.CodeTypes;
import net.strokkur.jap.code.type.preset.JavaTypes;
import net.strokkur.jap.code.util.Modifiers;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class MinestomClassBuilder extends CommonClassBuilder<MinestomCommandInformation> {
  private final Set<String> initializedArguments = new HashSet<>();

  public MinestomClassBuilder(CommandNode rootNode, MinestomCommandInformation commandInformation) {
    super(
      rootNode,
      commandInformation,
      commandInformation.sourceClass().classType(),
      CodeTypes.of(commandInformation.sourceClass().classType().fullyQualifiedName() + "Generated")
    );
  }

  /// Minestom commands are very special... for this reason, we cannot use the common pre-defined
  /// class creation logic.
  @Override
  public CodeClass createClass() {
    final MethodBuilder registerMethodBuilder = CodeMethod.builder("register");
    registerMethodBuilder.addModifiers(Modifiers.PUBLIC, Modifiers.STATIC);
    registerMethodBuilder.addParameters(commandInformation.constructorParametersArray());
    registerMethodBuilder.addCode(
      Statements.variableDeclarationFinal(
        MinestomClasses.COMMAND_MANAGER,
        "commands",
        MinestomClasses.MINECRAFT_SERVER.chainMethod("getCommandManager")
      ),
      Expressions.variable("commands").chainMethod("register",
        selfType.ctor(commandInformation.constructorParameters().stream()
          .map(CodeParameterDefinition::name)
          .map(Expressions::variable)
          .toArray(ConvertToExpression[]::new)
        )
      )
    );

    final ClassBuilder builder = CodeClass.builder(selfType);
    builder.addModifiers(Modifiers.PUBLIC, Modifiers.FINAL);
    builder.extendsClass(MinestomClasses.COMMAND);
    builder.setDocumentation(classDocumentation(registerMethodBuilder));

    // Add static register method.
    builder.addMethods(registerMethodBuilder);

    // Add name/aliases constants.
    builder.addFields(
      CodeField.builder(JavaTypes.STRING, "NAME")
        .addModifiers(Modifiers.PUBLIC, Modifiers.STATIC, Modifiers.FINAL)
        .setInitializer(Expressions.string(commandInformation.name())),
      CodeField.builder(JavaTypes.STRING.toArray(), "ALIASES")
        .addModifiers(Modifiers.PUBLIC, Modifiers.STATIC, Modifiers.FINAL)
        .setInitializer(Expressions.initArray(commandInformation.aliasesExpressionArray()))
    );

    // Add constructor overload that uses the default name/aliases.
    builder.addConstructor(ctor -> ctor
      .addModifiers(Modifiers.PUBLIC)
      .addParameters(commandInformation.constructorParametersArray())
      .setCodeBlock(
        Expressions.methodInvocation("this")
          .addParameters(Expressions.fieldAccess("NAME"), Expressions.fieldAccess("ALIASES"))
          .addParameters(
            commandInformation.constructorParameters().stream()
              .map(CodeParameterDefinition::name)
              .map(Expressions::variable)
              .toArray(ConvertToExpression[]::new)
          )
      )
    );

    // Construct prototype node. We'll try to transform it in a way
    // usable for us here in Minestom.
    final PrototypeNodeBuilder nodeBuilder = PrototypeNodeBuilder.create();
    final PrototypeRoot root = nodeBuilder.createRoot(rootNode);
    // root.preProcess(); -- there is no need to pre-process on Minestom at the moment.

    final List<ConvertToStatement> mainConstructorStatements = new ArrayList<>();
    mainConstructorStatements.add(Expressions.methodInvocation(
      "super",
      Expressions.variable("command$name"),
      Expressions.variable("command$aliases")
    ));
    mainConstructorStatements.add(Statements.blank());

    final List<PrintedAccessPath> requiredPaths = nodeBuilder.requiredPaths().stream()
      .flatMap(p -> p.allRequired().stream())
      .distinct()
      .sorted(Comparator.comparing(PrintedAccessPath::name))
      .toList();
    if (!requiredPaths.isEmpty()) {
      for (PrintedAccessPath path : requiredPaths) {
        mainConstructorStatements.add(Statements.variableDeclarationFinal(
          path.access().getLast(),
          path.name(),
          path.getInitializer(commandInformation)
        ));
      }
      mainConstructorStatements.add(Statements.blank());
    }

    mainConstructorStatements.addAll(this.statementsForPrototype(root));

    // Add main constructor for proper logic.
    builder.addConstructor(ctor -> ctor
      .addModifiers(Modifiers.PUBLIC)
      .addParameter(JavaTypes.STRING, "command$name")
      .addParameter(JavaTypes.STRING.toArray(), "command$aliases")
      .addParameters(commandInformation.constructorParametersArray())
      .setCodeBlock(mainConstructorStatements.toArray(ConvertToStatement[]::new))
    );

    return builder.toClass();
  }

  private List<ConvertToStatement> statementsForPrototype(PrototypeNode node) {
    final List<ConvertToStatement> out = new ArrayList<>();

    if (this.argumentInitStatement(node) instanceof ConvertToStatement init) {
      out.add(init);
    }

    if (node.executes != null) {
      out.add(node.executes);
      out.add(Statements.blank());
    } else if (node.getDefaultExecutes() instanceof CodeExpression defaultExec) {
      out.add(defaultExec);
      out.add(Statements.blank());
    }

    for (PrototypeNode child : node.children()) {
      out.addAll(statementsForPrototype(child));
    }

    return out;
  }

  private @Nullable ConvertToStatement argumentInitStatement(PrototypeNode node) {
    if (node instanceof PrototypeRoot) {
      return null;
    }

    final String name = MinestomUtils.nameForNode(node);
    if (initializedArguments.contains(name)) {
      return null;
    }
    initializedArguments.add(name);

    if (node instanceof PrototypeLiteral lit) {
      return Statements.variableDeclarationFinal(
        MinestomClasses.ARGUMENT_LITERAL,
        name,
        MinestomClasses.ARGUMENT_TYPE.chainMethod("Literal", Expressions.string(lit.literal()))
      );
    } else if (node instanceof PrototypeArgument arg) {
      final MinestomArgumentType argType = (MinestomArgumentType) arg.argumentType();
      return Statements.variableDeclarationFinal(
        argType.codeType(),
        name,
        argType.initializer()
      );
    }

    return null;
  }

  private CodeDocumentation classDocumentation(ConvertToMethod registerMethod) {
    return CodeDocumentation.combineLines(
      CodeDocumentation.text("A class holding the command definition for the"),
      CodeDocumentation.combine(
        CodeDocumentation.text("command denoted in "),
        CodeDocumentation.classReference(sourceType),
        CodeDocumentation.text(", generated using "),
        CodeDocumentation.url("StrokkCommands", "https://commands.strokkur.net")
      ),
      CodeDocumentation.blank(),
      CodeDocumentation.text("You can register this command either fully statically using the util method"),
      CodeDocumentation.combine(
        CodeDocumentation.methodReference(registerMethod),
        CodeDocumentation.text(" or by constructing the instance yourself and using the "),
        CodeDocumentation.classReference(MinestomClasses.COMMAND_MANAGER),
        CodeDocumentation.text(", accessible via")
      ),
      CodeDocumentation.combine(
        CodeDocumentation.methodReference(CodeMethod.builder("getCommandManager"), MinestomClasses.MINECRAFT_SERVER),
        CodeDocumentation.text(". For example:")
      ),
      CodeDocumentation.codeBlock("""
          final CommandManager commands = MinecraftServer.getCommandManager();
          commands.register(new %s(%s));""".formatted(
          selfType.name(),
          commandInformation.constructorParameters().stream()
            .map(CodeParameterDefinition::name)
            .collect(Collectors.joining(", "))
        )
      ),
      CodeDocumentation.blank(),
      CodeDocumentation.author("Strokkur24 - StrokkCommands"),
      CodeDocumentation.version(BuildConstants.VERSION)
    );
  }
}
