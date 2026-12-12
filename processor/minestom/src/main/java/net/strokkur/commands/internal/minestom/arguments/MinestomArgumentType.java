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

import net.strokkur.commands.internal.arguments.IdentifiableArgumentType;
import net.strokkur.commands.internal.minestom.util.MinestomClasses;
import net.strokkur.jap.code.convert.ConvertToExpression;
import net.strokkur.jap.code.convert.ConvertToType;
import net.strokkur.jap.code.expression.Expressions;
import net.strokkur.jap.code.type.CodeType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public record MinestomArgumentType(
  String id,
  String argTypeName,
  CodeType codeType,
  List<ConvertToExpression> initParameters,
  Function<ConvertToExpression, ConvertToExpression> retriever,
  Function<ConvertToExpression, ConvertToExpression> retrieverWrap,
  boolean isOptional
) implements IdentifiableArgumentType {

  public static MinestomArgumentType of(String id, String argType, ConvertToType codeType, ConvertToExpression... extraParams) {
    final List<ConvertToExpression> initParams = new ArrayList<>();
    initParams.add(Expressions.string(id));
    initParams.addAll(List.of(extraParams));
    return new MinestomArgumentType(
      id, argType, codeType.toType(),
      Collections.unmodifiableList(initParams),
      i -> Expressions.variable("context").chainMethod("get", i),
      Function.identity(),
      false
    );
  }

  public MinestomArgumentType withOptional(boolean isOptional) {
    return new MinestomArgumentType(
      id,
      argTypeName,
      codeType,
      initParameters,
      retriever,
      retrieverWrap,
      isOptional
    );
  }

  public MinestomArgumentType withRetriever(Function<ConvertToExpression, ConvertToExpression> retriever) {
    return new MinestomArgumentType(
      id,
      argTypeName,
      codeType,
      initParameters,
      retriever,
      retrieverWrap,
      isOptional
    );
  }

  public MinestomArgumentType withRetrieverWrap(Function<ConvertToExpression, ConvertToExpression> retrieverWrap) {
    return new MinestomArgumentType(
      id,
      argTypeName,
      codeType,
      initParameters,
      retriever,
      retrieverWrap,
      isOptional
    );
  }

  @Override
  public String argumentTypeIdentifier() {
    return argTypeName();
  }

  @Override
  public ConvertToExpression initializer() {
    return MinestomClasses.ARGUMENT_TYPE.chainMethod(
      argTypeName(),
      initParameters.toArray(ConvertToExpression[]::new)
    );
  }
}
