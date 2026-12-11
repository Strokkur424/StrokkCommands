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
package net.strokkur.commands.internal.fidorial;/*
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

import net.strokkur.commands.internal.fidorial.util.FidorialClasses;
import net.strokkur.commands.internal.fidorial.util.FidorialCommandInformation;
import net.strokkur.commands.internal.intermediate.tree.CommandNode;
import net.strokkur.commands.internal.printer.CommonClassBuilder;
import net.strokkur.jap.code.classmodel.CodeField;
import net.strokkur.jap.code.classmodel.builder.ClassBuilder;
import net.strokkur.jap.code.classmodel.builder.MethodBuilder;
import net.strokkur.jap.code.convert.ConvertToMethod;
import net.strokkur.jap.code.documentation.CodeDocumentation;
import net.strokkur.jap.code.expression.Expressions;
import net.strokkur.jap.code.expression.builder.MethodInvocationBuilder;
import net.strokkur.jap.code.type.CodeTypes;
import net.strokkur.jap.code.type.preset.JavaTypes;
import net.strokkur.jap.code.util.Modifiers;
import net.strokkur.jap.source.classmodel.SourceConstructor;
import net.strokkur.jap.source.classmodel.SourceMethodParameter;

import java.util.Set;

class FidorialClassBuilder extends CommonClassBuilder<FidorialCommandInformation> {
  FidorialClassBuilder(CommandNode rootNode, FidorialCommandInformation commandInformation) {
    super(rootNode, commandInformation);
  }

  @Override
  protected void populateStaticFields(ClassBuilder builder) {
    super.populateStaticFields(builder);

    final MethodInvocationBuilder setOf = CodeTypes.of(Set.class).chainMethod("of");
    if (commandInformation.aliases() != null) {
      for (String alias : commandInformation.aliases()) {
        setOf.addParameters(Expressions.string(alias));
      }
    }

    builder.addFields(CodeField.builder(CodeTypes.of(Set.class).typed(JavaTypes.STRING), "ALIASES")
      .addModifiers(Modifiers.PUBLIC, Modifiers.STATIC, Modifiers.FINAL)
      .setInitializer(setOf)
    );
  }

  @Override
  protected MethodBuilder getRegisterMethodBuilder() {
    final MethodInvocationBuilder createInvocation = new MethodInvocationBuilder()
      .setName("create");

    if (!commandInformation.useInjection()) {
      if (commandInformation.constructor() instanceof SourceConstructor sourceCtor) {
        for (SourceMethodParameter parameter : sourceCtor.parameters()) {
          final String variableName;
          if (parameter.type().isType(FidorialClasses.PLUGIN_CONTEXT)) {
            variableName = "ctx";
          } else {
            variableName = parameter.name();
          }

          createInvocation.addParameters(Expressions.variable(variableName));
        }
      }
    }

    final MethodInvocationBuilder registerExpr = Expressions.variable("ctx")
      .chainMethod("server")
      .chainMethod("commands")
      .chainMethod("register", Expressions.variable("ctx").chainMethod("meta"), createInvocation);
    if (commandInformation.aliases() != null && commandInformation.aliases().length > 0) {
      registerExpr.addParameters(Expressions.variable("ALIASES"));
    }

    final MethodBuilder builder = super.getRegisterMethodBuilder()
      .addParameter(FidorialClasses.PLUGIN_CONTEXT, "ctx")
      .setCode(registerExpr);

    addConstructorParametersTo(builder, f -> !f.type().isType(FidorialClasses.PLUGIN_CONTEXT));
    return builder;
  }

  @Override
  protected void applyRegisterMethodJavadoc(MethodBuilder registerMethod, ConvertToMethod createMethod) {
    registerMethod.setDocumentation(CodeDocumentation.combineLines(
      CodeDocumentation.text("Shortcut for registering the command node returned from"),
      CodeDocumentation.combine(CodeDocumentation.methodReference(createMethod), CodeDocumentation.text(". This method uses the provided aliases")),
      CodeDocumentation.text("from the original source file."),

      CodeDocumentation.header("Registering the command", 3),

      CodeDocumentation.text("The example below shows an example of how to do this. For more information,"),
      CodeDocumentation.combine(CodeDocumentation.text("refer to "), CodeDocumentation.url("The Velocity Command API docs", "https://docs.papermc.io/velocity/dev/command-api/#registering-a-command")),

      CodeDocumentation.blank(),

      CodeDocumentation.codeBlock("""
        @Subscribe
        void onProxyInitialize(final ProxyInitializeEvent event) {
          %s.register(this.proxy, this);
        }""".formatted(selfType.name()))
    ));
  }
}
