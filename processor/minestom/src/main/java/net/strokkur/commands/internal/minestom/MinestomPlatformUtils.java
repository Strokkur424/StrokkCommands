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
import net.strokkur.commands.internal.PlatformUtils;
import net.strokkur.commands.internal.exceptions.NotBrigadierException;
import net.strokkur.commands.internal.prototype.requirements.PermissionRequirement;
import net.strokkur.jap.code.convert.ConvertToExpression;
import net.strokkur.jap.code.expression.builder.InvocationChainBuilder;
import net.strokkur.jap.code.type.CodeClassType;
import net.strokkur.jap.code.type.preset.JavaTypes;

import java.util.Set;

@AutoService(PlatformUtils.class)
public final class MinestomPlatformUtils implements PlatformUtils {

  @Override
  public boolean isBrigadier() {
    return false;
  }

  @Override
  public CodeClassType platformType() {
    return JavaTypes.OBJECT.toClassType();
  }

  @Override
  public PermissionRequirement permissionRequirement(Set<String> permissions) {
    throw new UnsupportedOperationException();
  }

  @Override
  public InvocationChainBuilder literalBuilder(ConvertToExpression name) {
    throw new NotBrigadierException();
  }

  @Override
  public InvocationChainBuilder argumentBuilder(ConvertToExpression name, ConvertToExpression argument) {
    throw new NotBrigadierException();
  }
}
