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
package net.strokkur.commands.internal.arguments;

public record LiteralCommandArgument(String literal, boolean isArgumentParam, boolean isOptional) implements CommandArgument {

  public static LiteralCommandArgument literal(String literal, boolean isArgumentParam, boolean isOptional) {
    return new LiteralCommandArgument(literal, isArgumentParam, isOptional);
  }

  @Override
  public String argumentName() {
    return literal();
  }
}
