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
package net.strokkur.commands.internal;

import net.strokkur.commands.internal.prototype.requirements.PermissionRequirement;
import net.strokkur.jap.code.convert.ConvertToExpression;
import net.strokkur.jap.code.expression.builder.InvocationChainBuilder;
import net.strokkur.jap.code.type.CodeClassType;
import net.strokkur.jap.code.type.CodeTypes;

import java.util.Set;

/**
 * Minimal platform provider for the processor-common tests.
 */
public final class TestPlatformUtils implements PlatformUtils {

  @Override
  public CodeClassType platformType() {
    return CodeTypes.of("java.lang.Object");
  }

  @Override
  public PermissionRequirement permissionRequirement(Set<String> permissions) {
    return new PermissionRequirement(permissions) {
      @Override
      protected ConvertToExpression permToExpr(String perm) {
        throw new UnsupportedOperationException("Not used in processor-common tests");
      }
    };
  }

  @Override
  public InvocationChainBuilder literalBuilder(ConvertToExpression name) {
    throw new UnsupportedOperationException("Not used in processor-common tests");
  }

  @Override
  public InvocationChainBuilder argumentBuilder(ConvertToExpression name, ConvertToExpression argument) {
    throw new UnsupportedOperationException("Not used in processor-common tests");
  }
}
