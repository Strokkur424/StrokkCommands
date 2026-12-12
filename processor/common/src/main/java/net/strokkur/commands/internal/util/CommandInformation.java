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
package net.strokkur.commands.internal.util;

import net.strokkur.jap.code.classmodel.CodeParameterDefinition;
import net.strokkur.jap.code.convert.ConvertToAnnotation;
import net.strokkur.jap.code.expression.Expressions;
import net.strokkur.jap.code.expression.simple.CodeStringExpression;
import net.strokkur.jap.source.classmodel.SourceClassLike;
import net.strokkur.jap.source.classmodel.SourceConstructor;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

public interface CommandInformation {

  String name();

  @Nullable
  SourceConstructor constructor();

  SourceClassLike sourceClass();

  String @Nullable [] aliases();

  boolean useInjection();

  default List<CodeParameterDefinition> constructorParameters() {
    if (!(constructor() instanceof SourceConstructor ctor)) {
      return List.of();
    }
    return ctor.parameters().stream()
      .map(param -> CodeParameterDefinition.of(param.type(), param.name(), param.annotations().toArray(ConvertToAnnotation[]::new)))
      .toList();
  }

  default CodeParameterDefinition[] constructorParametersArray() {
    return this.constructorParameters().toArray(CodeParameterDefinition[]::new);
  }

  default CodeStringExpression[] aliasesExpressionArray() {
    if (this.aliases() instanceof String[] exists) {
      return Arrays.stream(exists)
        .map(Expressions::string)
        .toArray(CodeStringExpression[]::new);
    }
    return new CodeStringExpression[0];
  }
}
