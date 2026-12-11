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

import net.strokkur.commands.fidorial.arguments.AngleArg;
import net.strokkur.commands.fidorial.arguments.TimeArg;
import net.strokkur.commands.internal.arguments.BrigadierArgumentConverter;
import net.strokkur.commands.internal.arguments.BrigadierArgumentType;
import net.strokkur.commands.internal.exceptions.ParameterArgumentException;
import net.strokkur.commands.internal.util.Classes;
import net.strokkur.jap.code.convert.ConvertToClassType;
import net.strokkur.jap.code.convert.ConvertToExpression;
import net.strokkur.jap.code.convert.ConvertToMethodInvocation;
import net.strokkur.jap.code.expression.Expressions;
import net.strokkur.jap.code.expression.builder.MethodInvocationBuilder;
import net.strokkur.jap.code.type.CodeClassType;
import net.strokkur.jap.code.type.CodePrimitiveType;
import net.strokkur.jap.code.type.CodeType;
import net.strokkur.jap.code.type.CodeTypes;
import net.strokkur.jap.code.type.preset.JavaTypes;
import net.strokkur.jap.source.annotation.SourceAnnotation;
import net.strokkur.jap.source.classmodel.SourceParameterLike;
import org.jspecify.annotations.Nullable;

import java.lang.annotation.Annotation;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

abstract class FidorialUniqueBrigadierArgumentConverter extends BrigadierArgumentConverter {
  private static final Classes ARGUMENTS = Classes.create("fr.fidorial.command.argument.Arguments");
  private static final ConvertToMethodInvocation ARGUMENTS_ACCESS = ARGUMENTS.chainMethod("arguments");

  private static final Classes REGISTRY_KEY = Classes.create("fr.fidorial.registry.RegistryKey");
  private static final Classes REGISTRY_ARGUMENT_EXTRACTOR = Classes.create("io.papermc.paper.command.brigadier.argument.RegistryArgumentExtractor");

  private static final Classes ANGLE_RESOLVER = Classes.create("fr.fidorial.command.argument.resolvers.AngleResolver");

  @Override
  protected @Nullable BrigadierArgumentType handleCustomArgumentAnnotations(String argumentName, CodeType type, SourceParameterLike parameter) {
//    if (parameter.hasAnnotation(CustomArg.class)) {
//      final SourceAnnotation customArg = parameter.getAnnotation(CustomArg.class);
//      final CodeClassType classType = customArg.parameter("value").classValue();
//      return BrigadierArgumentType.of(
//        "custom-arg-" + customArg.type(),
//        classType.ctor(),
//        Expressions.variable("ctx").chainMethod("getArgument",
//          Expressions.string(argumentName),
//          ((CodeClassType) parameter.type().toType()).withoutGenerics().chainField("class")
//        )
//      );
//    }

    // - time()                java.lang.Integer
    // - time(int)             java.lang.Integer
    if (parameter.hasAnnotation(TimeArg.class)) {
      if (type != CodePrimitiveType.INT && type.isType(JavaTypes.INTEGER)) {
        throw new ParameterArgumentException("@TimeArg must be of type 'int'");
      }

      final SourceAnnotation timeArg = parameter.getAnnotation(TimeArg.class);
      return BrigadierArgumentType.of(
        "time",
        timeArg.isSet("value") ?
          ARGUMENTS_ACCESS.chainMethod("time", timeArg.parameter("value").expression()) :
          ARGUMENTS_ACCESS.chainMethod("time"),
        Classes.INTEGER_ARGUMENT_TYPE.chainMethod("getInteger",
          Expressions.variable("ctx"),
          Expressions.string(argumentName)
        )
      );
    }

    // - angle()               io.papermc.paper.command.brigadier.argument.resolvers.AngleResolver
    if (parameter.hasAnnotation(AngleArg.class)) {
      if (type != CodePrimitiveType.FLOAT && type.isType(JavaTypes.FLOAT)) {
        throw new ParameterArgumentException("@AngleArg must be of type 'float'");
      }

      return BrigadierArgumentType.of(
        "angle",
        ARGUMENTS_ACCESS.chainMethod("angle"),
        Expressions.variable("ctx")
          .chainMethod("getArgument",
            Expressions.string(argumentName),
            ANGLE_RESOLVER.chainField("class")
          )
          .chainMethod("resolve",
            Expressions.variable("ctx").chainMethod("getSource")
          )
      );
    }

    // - pattern(Pattern, Component)   java.lang.String
    if (parameter.hasAnnotation(Classes.PATTERN)) {
      if (!type.isType(JavaTypes.STRING)) {
        throw new ParameterArgumentException("@Pattern must be of type 'String'");
      }

      final String pattern = parameter.getAnnotation(Classes.PATTERN).parameter("value").value().toString()
        .replaceAll("\\\\", Matcher.quoteReplacement("\\\\"));

      return BrigadierArgumentType.of(
        "pattern",
        ARGUMENTS_ACCESS.chainMethod("pattern", CodeTypes.of(Pattern.class).chainMethod("compile", Expressions.string(pattern)), Expressions.nullExpr()),
        Expressions.variable("ctx").chainMethod("getArgument",
          Expressions.string(argumentName),
          JavaTypes.STRING.chainField("class")
        )
      );
    }

    return null;
  }

  private MethodInvocationBuilder resolveExpr(String name, ConvertToClassType unresolved) {
    return Expressions.variable("ctx").chainMethod(
      "getArgument",
      Expressions.string(name),
      unresolved.chainField("class")
    ).chainMethod(
      "resolve",
      Expressions.variable("ctx").chainMethod("getSource")
    );
  }

  protected void putResolver(String methodName, ConvertToClassType unresolved, ConvertToClassType resolved) {
    putSimple(methodName, unresolved.toClassType().identifiableName());
    putFor((p, name) -> BrigadierArgumentType.of(
      methodName,
      ARGUMENTS_ACCESS.chainMethod(methodName),
      resolveExpr(name, unresolved)
    ), resolved);
  }

  protected void putResolverValued(String methodName, ConvertToClassType unresolved, ConvertToClassType resolved, Class<? extends Annotation> anno) {
    putSimple(methodName, unresolved.toClassType().identifiableName());
    putFor((p, name) -> {
      final ConvertToExpression arg = p.hasAnnotation(anno) ?
        p.getAnnotation(anno).parameter("value").expression() :
        null;
      final MethodInvocationBuilder method = ARGUMENTS.chainMethod(methodName);
      return BrigadierArgumentType.of(
        methodName,
        arg != null ? method.addParameters(arg) : method,
        resolveExpr(name, unresolved)
      );
    }, resolved);
  }

  protected void putListResolver(String methodName, ConvertToClassType unresolved, ConvertToClassType resolved) {
    putSimple(methodName, unresolved.toClassType().identifiableName());

    // List<T>
    putFor((p, name) -> BrigadierArgumentType.of(
      methodName,
      ARGUMENTS_ACCESS.chainMethod(methodName),
      resolveExpr(name, unresolved)
    ), JavaTypes.LIST.typed(resolved));
    // List<T> -> Collection<T>
    putFor((p, name) -> BrigadierArgumentType.of(
      methodName,
      ARGUMENTS_ACCESS.chainMethod(methodName),
      resolveExpr(name, unresolved)
    ), JavaTypes.COLLECTION.typed(resolved));
    // T[]
    putFor((p, name) -> BrigadierArgumentType.of(
      methodName,
      ARGUMENTS_ACCESS.chainMethod(methodName),
      resolveExpr(name, unresolved).chainMethod("toArray", resolved.toArray().methodReference("new"))
    ), resolved.toArray());
  }

  protected void putListToOneResolver(String methodName, ConvertToClassType unresolved, ConvertToClassType resolved) {
    putSimple(methodName, unresolved.toClassType().identifiableName());

    // List<T> -> T
    putFor((p, name) -> BrigadierArgumentType.of(
      methodName,
      ARGUMENTS_ACCESS.chainMethod(methodName),
      resolveExpr(name, unresolved).chainMethod("getFirst")
    ), resolved);
  }

  protected void putCollectionResolver(String methodName, ConvertToClassType unresolved, ConvertToClassType resolved) {
    putSimple(methodName, unresolved.toClassType().identifiableName());

    // Collection<T>
    putFor((p, name) -> BrigadierArgumentType.of(
      methodName,
      ARGUMENTS_ACCESS.chainMethod(methodName),
      resolveExpr(name, unresolved)
    ), JavaTypes.COLLECTION.typed(resolved));
    // Collection<T> -> List<T>
    putFor((p, name) -> BrigadierArgumentType.of(
      methodName,
      ARGUMENTS_ACCESS.chainMethod(methodName),
      resolveExpr(name, unresolved).chainMethod("stream").chainMethod("toList")
    ), JavaTypes.LIST.typed(resolved));
    // Collection<T> -> T
    putFor((p, name) -> BrigadierArgumentType.of(
      methodName,
      ARGUMENTS_ACCESS.chainMethod(methodName),
      resolveExpr(name, unresolved).chainMethod("stream").chainMethod("findFirst").chainMethod("orElseThrow")
    ), resolved);
    // T[]
    putFor((p, name) -> BrigadierArgumentType.of(
      methodName,
      ARGUMENTS_ACCESS.chainMethod(methodName),
      resolveExpr(name, unresolved).chainMethod("toArray", resolved.toArray().methodReference("new"))
    ), resolved.toArray());
  }

  protected void putSimple(String methodName, String returnTypeFqn) {
    final CodeClassType returnType = CodeTypes.of(returnTypeFqn);
    putFor((p, name) -> BrigadierArgumentType.of(
      methodName,
      ARGUMENTS_ACCESS.chainMethod(methodName),
      Expressions.variable("ctx").chainMethod(
        "getArgument",
        Expressions.string(name),
        returnType.withoutGenerics().chainField("class")
      )
    ), returnType);
  }

  protected void putRange(String methodName, String returnTypeFqn, String rangeType) {
    final CodeClassType returnType = CodeTypes.of(returnTypeFqn);
    putFor((p, name) -> BrigadierArgumentType.of(
      methodName,
      ARGUMENTS_ACCESS.chainMethod(methodName),
      Expressions.variable("ctx").chainMethod(
        "getArgument",
        Expressions.string(name),
        returnType.withoutGenerics().chainField("class")
      ).chainMethod("range")
    ), CodeTypes.of("com.google.common.collect.Range").typed(CodeTypes.of(rangeType)));
  }

  protected void putRegistry(String name, CodeClassType type) {
    putFor((p, argName) -> BrigadierArgumentType.of(
      name,
      ARGUMENTS_ACCESS.chainMethod("resource", REGISTRY_KEY.chainField(name)),
      Expressions.variable("ctx").chainMethod(
        "getArgument",
        Expressions.string(argName),
        type.withoutGenerics().chainField("class")
      )
    ), type);
    // putFor((p, argName) -> BrigadierArgumentType.of(
    //   name,
    //   ARGUMENTS_ACCESS.chainMethod("resourceKey", REGISTRY_KEY.chainField(name)),
    //   REGISTRY_ARGUMENT_EXTRACTOR.chainMethod(
    //     "getTypedKey",
    //     Expressions.variable("ctx"),
    //     REGISTRY_KEY.chainField(name),
    //     Expressions.string(argName)
    //   )
    // ), REGISTRY_KEY.typed(type));
  }
}
