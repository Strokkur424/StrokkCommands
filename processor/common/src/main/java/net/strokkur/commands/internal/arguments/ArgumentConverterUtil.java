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
package net.strokkur.commands.internal.arguments;

import net.strokkur.commands.internal.exceptions.ParameterArgumentException;
import net.strokkur.commands.internal.util.ForwardingMessagerWrapper;
import net.strokkur.jap.code.type.CodeClassType;
import net.strokkur.jap.code.type.CodePrimitiveType;
import net.strokkur.jap.code.type.CodeType;
import net.strokkur.jap.code.type.CodeTypes;
import net.strokkur.jap.source.classmodel.SourceParameterLike;

import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;

public final class ArgumentConverterUtil implements ForwardingMessagerWrapper {

  private static ArgumentConverterUtil get() {
    class Holder {
      static final ArgumentConverterUtil INSTANCE = new ArgumentConverterUtil();
    }

    return Holder.INSTANCE;
  }

  public static Parsed getParseInformation(SourceParameterLike parameter) throws ParameterArgumentException {
    final String argumentName = parameter.name();
    final CodeType type = parameter.type().toType().withoutAnnotations();

    final boolean isOptional = isOptional(type);
    final CodeType typeToCheck;
    try {
      typeToCheck = typeToCheck(type);
    } catch (RuntimeException e) {
      throw new ParameterArgumentException("Cannot have an `Optional` parameter type without a valid type argument.");
    }

    get().debug("Parsing parameter: %s (effective type: %s)", parameter, typeToCheck);
    return new Parsed(
      argumentName,
      typeToCheck,
      isOptional
    );
  }

  private static boolean isOptional(CodeType type) {
    return type.withoutGenerics().isType(CodeTypes.of(Optional.class))
      || type.isType(CodeTypes.of(OptionalInt.class))
      || type.isType(CodeTypes.of(OptionalLong.class))
      || type.isType(CodeTypes.of(OptionalDouble.class));
  }

  private static CodeType typeToCheck(CodeType type) {
    if (type.withoutGenerics().isType(CodeTypes.of(Optional.class))) {
      return ((CodeClassType) type).genericTypes().getFirst().enclosure().encloses();
    } else if (type.isType(CodeTypes.of(OptionalInt.class))) {
      return CodePrimitiveType.INT;
    } else if (type.isType(CodeTypes.of(OptionalLong.class))) {
      return CodePrimitiveType.LONG;
    } else if (type.isType(CodeTypes.of(OptionalDouble.class))) {
      return CodePrimitiveType.DOUBLE;
    } else {
      return type;
    }
  }

  public record Parsed(
    String argumentName,
    CodeType type,
    boolean isOptional
  ) {}

  private ArgumentConverterUtil() {
    // ...
  }
}
