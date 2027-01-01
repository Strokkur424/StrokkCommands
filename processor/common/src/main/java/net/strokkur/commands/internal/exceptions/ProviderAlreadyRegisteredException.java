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
package net.strokkur.commands.internal.exceptions;

import net.strokkur.jap.source.classmodel.SourceAnnotationInterface;

public class ProviderAlreadyRegisteredException extends Exception {
  private final SourceAnnotationInterface annotationClass;

  public ProviderAlreadyRegisteredException(SourceAnnotationInterface annotation) {
    super("The annotation @" + annotation.classType().fullyQualifiedName() + " already has a registered provider!");
    this.annotationClass = annotation;
  }

  public SourceAnnotationInterface getAnnotationClass() {
    return annotationClass;
  }
}
