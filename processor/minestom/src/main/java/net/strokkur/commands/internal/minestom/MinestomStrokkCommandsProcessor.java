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
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.UseInjection;
import net.strokkur.commands.internal.StrokkCommandsProcessor;
import net.strokkur.commands.internal.intermediate.tree.CommandNode;
import net.strokkur.commands.internal.minestom.util.MinestomCommandInformation;
import net.strokkur.commands.internal.printer.CommonClassBuilder;
import net.strokkur.jap.source.classmodel.SourceClass;
import net.strokkur.jap.source.classmodel.SourceClassLike;
import net.strokkur.jap.source.classmodel.SourceConstructor;

import javax.annotation.processing.Processor;
import javax.annotation.processing.RoundEnvironment;
import java.util.Optional;

@AutoService(Processor.class)
public final class MinestomStrokkCommandsProcessor extends StrokkCommandsProcessor<Command, MinestomCommandInformation> {

  @Override
  protected CommonClassBuilder<MinestomCommandInformation> createBuilder(CommandNode node, MinestomCommandInformation commandInformation) {
    return new MinestomClassBuilder(node, commandInformation);
  }

  @Override
  protected MinestomCommandInformation getCommandInformation(SourceClassLike sourceClass) {
    final Optional<Aliases> aliases = sourceClass.findAnnotationValue(Aliases.class);
    final SourceConstructor constructor = sourceClass instanceof SourceClass source
      ? source.constructors().stream().findFirst().orElse(null)
      : null;

    return new MinestomCommandInformation(
      sourceClass.getAnnotationValue(Command.class).value().split(" ")[0],
      constructor,
      sourceClass,
      aliases.map(Aliases::value).orElse(null),
      sourceClass.hasAnnotationInherited(UseInjection.class)
    );
  }

  @Override
  protected Class<Command> targetAnnotationClass() {
    return Command.class;
  }

  @Override
  protected void initRegistries(RoundEnvironment roundEnv) {
    // no
  }
}
