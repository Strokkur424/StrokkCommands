package net.strokkur.build.arguments.paper

import net.strokkur.jap.code.convert.ConvertToClassType
import net.strokkur.jap.code.type.CodeClassType
import net.strokkur.jap.code.type.CodeTypes

internal enum class PaperConverterTypes(val fqn: String) : ConvertToClassType {
  ARGUMENT_TYPES("io.papermc.paper.command.brigadier.argument.ArgumentTypes"),
  REGISTRY_KEY("io.papermc.paper.registry.RegistryKey"),
  REGISTRY_ARGUMENT_EXTRACTOR("io.papermc.paper.command.brigadier.argument.RegistryArgumentExtractor");

  override fun toClassType(): CodeClassType? {
    return CodeTypes.of(fqn)
  }
}
