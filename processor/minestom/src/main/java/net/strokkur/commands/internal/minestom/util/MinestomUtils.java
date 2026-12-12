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
package net.strokkur.commands.internal.minestom.util;

import net.strokkur.commands.internal.arguments.CommandArgument;
import net.strokkur.commands.internal.arguments.LiteralCommandArgument;
import net.strokkur.commands.internal.arguments.RequiredCommandArgument;
import net.strokkur.commands.internal.minestom.arguments.MinestomArgumentType;
import net.strokkur.commands.internal.prototype.PrototypeArgument;
import net.strokkur.commands.internal.prototype.PrototypeLiteral;
import net.strokkur.commands.internal.prototype.PrototypeNode;

public final class MinestomUtils {

  public static String nameForArg(CommandArgument arg) {
    return switch (arg) {
      case LiteralCommandArgument lit -> "literal$" + sanitize(lit.argumentName());
      case RequiredCommandArgument req -> {
        final MinestomArgumentType type = (MinestomArgumentType) req.argumentType();
        yield "argument$" + type.id() + "$" + type.argTypeName();
      }
      default -> throw new IllegalArgumentException("Cannot get name for arg: " + arg);
    };
  }

  public static String nameForNode(PrototypeNode node) {
    return switch (node) {
      case PrototypeLiteral lit -> "literal$" + sanitize(lit.literal());
      case PrototypeArgument arg -> {
        final MinestomArgumentType type = (MinestomArgumentType) arg.argumentType();
        yield "argument$" + type.id() + "$" + type.argTypeName();
      }
      default -> throw new IllegalArgumentException("Cannot get name for root node");
    };
  }

  private static String sanitize(String str) {
    return str.replace("-", "");
  }

  private MinestomUtils() {
    // util class
  }
}
