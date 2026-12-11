package net.strokkur.build.arguments

import net.strokkur.jap.code.type.CodeClassType

internal class RegistryKeyType(
  val type: CodeClassType,
  val name: String
) {
  override fun toString(): String {
    return "${type.simpleName()} $name"
  }
}
