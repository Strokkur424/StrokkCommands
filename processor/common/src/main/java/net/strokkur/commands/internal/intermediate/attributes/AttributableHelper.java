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
package net.strokkur.commands.internal.intermediate.attributes;

import org.jspecify.annotations.Nullable;

import java.util.Map;

public interface AttributableHelper extends Attributable {

  Map<String, Object> attributeMap();

  @Override
  default <T> @Nullable T getAttribute(AttributeKey<T> key) {
    //noinspection unchecked
    return (T) attributeMap().getOrDefault(key.key(), key.defaultValue());
  }

  @Override
  default void transferAllAttributes(Attributable other) {
    attributeMap().forEach(other::setAttributeRaw);
  }

  @Override
  default <T> void setAttribute(AttributeKey<T> key, T value) {
    attributeMap().put(key.key(), value);
  }

  @Override
  default void setAttributeRaw(String key, Object value) {
    attributeMap().put(key, value);
  }

  @Override
  default void removeAttribute(AttributeKey<?> key) {
    attributeMap().remove(key.key());
  }

  @Override
  default boolean hasAttribute(AttributeKey<?> key) {
    return attributeMap().containsKey(key.key());
  }
}
