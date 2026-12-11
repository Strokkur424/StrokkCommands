package net.strokkur.build.arguments.fidorial

import net.strokkur.build.arguments.ConverterDefinitionsPlatform
import net.strokkur.jap.code.convert.ConvertToClassType
import net.strokkur.jap.code.type.CodeTypes

internal object FidorialConverterDefinitions : ConverterDefinitionsPlatform {

  override val argumentTypes: String
    get() = "fr/fidorial/command/argument/Arguments"

  override val registryKey: String
    get() = "fr/fidorial/registry/RegistryKey"

  override val baseClass: ConvertToClassType
    get() = CodeTypes.of("net.strokkur.commands.internal.fidorial.FidorialUniqueBrigadierArgumentConverter")

  override fun isResolverType(typeName: String): Boolean {
    return typeName == "fr/fidorial/command/argument/resolvers/ArgumentResolver"
  }

  override fun isRangeProvider(typeName: String): Boolean {
    return false;
  }
}
