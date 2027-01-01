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
package net.strokkur.commands;

import net.strokkur.commands.container.ManySubcommands;

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Declares a subcommand of a command definition.
///
/// This annotation can be used on all nested command-definition
/// instances of a root command-definition, including nested
/// classes and external subcommand fields.
///
/// The value of this annotation specifies the literal path to prepend
/// to the nested subcommand.
///
/// Example usage:
/// ```java
/// @Command("mycommand")
/// class MyCommand {
///
///   @Subcommand("hi")
///   static class HiSub {
///     /* ... /*
///   }
/// }
/// ```
@Retention(RetentionPolicy.SOURCE)
@Target({ElementType.TYPE, ElementType.FIELD})
@Repeatable(ManySubcommands.class)
public @interface Subcommand {
  /// {@return the literal path to prepend to the nested subcommand}
  String value() default "";
}
