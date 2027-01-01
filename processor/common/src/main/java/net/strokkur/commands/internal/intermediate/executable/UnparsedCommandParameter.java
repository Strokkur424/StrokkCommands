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
package net.strokkur.commands.internal.intermediate.executable;

import net.strokkur.commands.internal.exceptions.ParameterArgumentException;
import net.strokkur.jap.source.classmodel.SourceParameterLike;
import org.jspecify.annotations.Nullable;

/// A catch-all [CommandParameter] that is not a proper command argument.
public record UnparsedCommandParameter(SourceParameterLike parameter, @Nullable ParameterArgumentException ex) implements CommandParameter {
  @Override
  public String toString() {
    return "UnusedArg(%s)".formatted(parameter);
  }
}
