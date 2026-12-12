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
package net.strokkur.commands.internal.minestom.arguments;

import com.google.auto.service.AutoService;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.arguments.StringArgType;
import net.strokkur.commands.internal.StrokkCommandsProcessor;
import net.strokkur.commands.internal.arguments.ArgumentConverter;
import net.strokkur.commands.internal.arguments.ArgumentConverterUtil;
import net.strokkur.commands.internal.exceptions.ParameterArgumentException;
import net.strokkur.commands.internal.minestom.util.MinestomClasses;
import net.strokkur.commands.internal.util.Classes;
import net.strokkur.commands.internal.util.ForwardingMessagerWrapper;
import net.strokkur.jap.code.expression.Expressions;
import net.strokkur.jap.code.type.CodeClassType;
import net.strokkur.jap.code.type.CodePrimitiveType;
import net.strokkur.jap.code.type.CodeType;
import net.strokkur.jap.code.type.CodeTypes;
import net.strokkur.jap.code.type.preset.JavaTypes;
import net.strokkur.jap.source.classmodel.SourceEnum;
import net.strokkur.jap.source.classmodel.SourceParameterLike;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

@AutoService(ArgumentConverter.class)
public final class MinestomArgumentConverter implements ArgumentConverter, ForwardingMessagerWrapper {
  private final List<SingleArgumentConverter> matchers = new ArrayList<>();

  public MinestomArgumentConverter() {
    addPrimitive(CodePrimitiveType.BOOL, "net.minestom.server.command.builder.arguments.ArgumentBoolean");
    addPrimitive(CodePrimitiveType.INT, "net.minestom.server.command.builder.arguments.number.ArgumentInteger");
    addPrimitive(CodePrimitiveType.DOUBLE, "net.minestom.server.command.builder.arguments.number.ArgumentDouble");
    addPrimitive(CodePrimitiveType.FLOAT, "net.minestom.server.command.builder.arguments.number.ArgumentFloat");
    addPrimitive(CodePrimitiveType.LONG, "net.minestom.server.command.builder.arguments.number.ArgumentLong");

    addPattern();

    addString(
      p -> !p.hasAnnotation(StringArg.class) || p.getAnnotationValue(StringArg.class).value() == StringArgType.WORD,
      "Word"
    );
    addString(
      p -> p.hasAnnotation(StringArg.class) && p.getAnnotationValue(StringArg.class).value() == StringArgType.STRING,
      "String"
    );
    addGreedyString();

    addEnum();

    // TODO: Resource and ResourceOrTag args
    // TODO: IntRange and FloatRange args
    // TODO: RelativeBlockPosition, RelativeVec3, and RelativeVec2

    addBasic("TeamColor", "net.minestom.server.color.TeamColor");
    addBasic("HexColor", "net.minestom.server.color.Color");
    addBasic("Time", "java.time.Duration");
    addBasic("Particle", "net.minestom.server.particle.Particle");
    addBasic("Key", "net.kyori.adventure.key.Key");
    addBasic("EntityType", "net.minestom.server.entity.EntityType");
    addBasic("BlockState", "net.minestom.server.instance.block.Block");
    // TODO: Add convenience resolvers for some methods from EntityFinder
    addBasic("Entity", "net.minestom.server.utils.entity.EntityFinder");
    addBasic("ItemStack", "net.minestom.server.item.ItemStack");
    addBasic("Component", "net.kyori.adventure.text.Component");
    addBasic("UUID", "java.util.UUID");
    addBasic("NBT", "net.kyori.adventure.nbt.BinaryTag");
    addBasic("NbtCompound", "net.kyori.adventure.nbt.CompoundBinaryTag");
  }

  public MinestomArgumentType getAsArgumentType(SourceParameterLike parameter) {
    final ArgumentConverterUtil.Parsed parsed = ArgumentConverterUtil.getParseInformation(parameter);

    for (SingleArgumentConverter matcher : matchers) {
      if (matcher.matches(parameter, parsed.type())) {
        return matcher.parse(parameter, parsed.type());
      }
    }

    throw new ParameterArgumentException("Couldn't find parameter mapping for type: " + parsed.type());
  }

  private void add(ArgumentMatcher matches, ArgumentParser parse) {
    this.matchers.add(new DelegatingConverter(matches, parse));
  }

  private void addPrimitive(CodePrimitiveType expected, String typeFqn) {
    this.add(
      (p, t) -> t.isType(expected) || t.isType(expected.boxed()),
      (p, t) -> MinestomArgumentType.of(
        p.name(),
        expected.boxedName(),
        CodeTypes.of(typeFqn)
      )
    );
  }

  private void addPattern() {
    this.add(
      (p, t) -> p.hasAnnotation(Classes.PATTERN_ANNOTATION),
      (p, t) -> {
        if (!t.isType(JavaTypes.STRING)) {
          throw new ParameterArgumentException("Pattern argument type must be of type 'String'.");
        }

        final String rawPattern = p.getAnnotation(Classes.PATTERN_ANNOTATION).parameter("value").value().toString();
        final String pattern = rawPattern.replaceAll("\\\\", Matcher.quoteReplacement("\\\\"));

        // Compile-time check if the pattern is valid.
        try {
          final Pattern ignored = Pattern.compile(rawPattern);
        } catch (PatternSyntaxException ex) {
          // TODO: add parameter to this exception; possible after Paper pattern gets merged.
          throw new ParameterArgumentException("Invalid pattern provided: " + ex.getMessage());
        }

        return MinestomArgumentType.of(
          p.name(),
          "Pattern",
          CodeTypes.of("net.minestom.server.command.builder.arguments.ArgumentPattern"),
          CodeTypes.of(Pattern.class).chainMethod("compile", Expressions.string(pattern))
        );
      }
    );
  }

  private void addString(Predicate<SourceParameterLike> predicate, String stringTypeName) {
    this.add(
      (p, t) -> t.isType(JavaTypes.STRING) && predicate.test(p),
      (p, t) -> MinestomArgumentType.of(
        p.name(),
        stringTypeName,
        CodeTypes.of("net.minestom.server.command.builder.arguments.Argument" + stringTypeName)
      )
    );
  }

  private void addGreedyString() {
    this.add(
      (p, t) -> t.isType(JavaTypes.STRING)
        && p.hasAnnotation(StringArg.class)
        && p.getAnnotationValue(StringArg.class).value() == StringArgType.GREEDY,
      (p, t) -> MinestomArgumentType.of(
        p.name(),
        "StringArray",
        CodeTypes.of("net.minestom.server.command.builder.arguments.ArgumentStringArray")
      ).withRetriever(
        i -> Expressions.variable("context").chainMethod("getRaw", i)
      )
    );
  }

  private void addEnum() {
    // TODO: Replace with custom enum arg impl.
    // This is the Minestom native implementation. I don't like this one, because it keeps
    // LONG_ARG_TYPE as-is, or at best, into long_arg_type. I like to make my arg enum
    // values hyphenated, like so: long-arg-type. Will need to experiment a bit in the future,
    // possibly with a pattern arg type.
    this.add(
      (p, t) -> t instanceof CodeClassType classType
        && StrokkCommandsProcessor.sourceMapUtil().mapClassType(classType) instanceof SourceEnum,
      (p, t) -> MinestomArgumentType.of(
        p.name(),
        "Enum",
        CodeTypes.of("net.minestom.server.command.builder.arguments.ArgumentEnum").typed((CodeClassType) t),
        t.chainField("class")
      )
    );
  }

  private void addBasic(String name, String returnType) {
    final CodeClassType type = CodeTypes.of(returnType);
    this.add(
      (p, t) -> t.isType(type),
      (p, t) -> MinestomArgumentType.of(
        p.name(),
        name,
        MinestomClasses.ARGUMENT.typed(type)
      )
    );
  }

  @FunctionalInterface
  private interface ArgumentMatcher {
    boolean matches(SourceParameterLike param, CodeType type);
  }

  @FunctionalInterface
  private interface ArgumentParser {
    MinestomArgumentType parse(SourceParameterLike param, CodeType type) throws ParameterArgumentException;
  }

  private interface SingleArgumentConverter extends ArgumentMatcher, ArgumentParser {
  }

  private record DelegatingConverter(
    ArgumentMatcher matches,
    ArgumentParser parser
  ) implements SingleArgumentConverter {
    @Override
    public boolean matches(SourceParameterLike param, CodeType type) {
      return matches.matches(param, type);
    }

    @Override
    public MinestomArgumentType parse(SourceParameterLike param, CodeType type) throws ParameterArgumentException {
      return parser.parse(param, type);
    }
  }
}
