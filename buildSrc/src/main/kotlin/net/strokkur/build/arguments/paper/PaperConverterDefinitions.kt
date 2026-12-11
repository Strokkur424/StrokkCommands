package net.strokkur.build.arguments.paper

import net.strokkur.build.arguments.ConverterDefinitionsPlatform
import net.strokkur.jap.code.convert.ConvertToClassType
import net.strokkur.jap.code.type.CodeTypes

internal object PaperConverterDefinitions : ConverterDefinitionsPlatform {

  override val argumentTypes: String
    get() = "io/papermc/paper/command/brigadier/argument/ArgumentTypes"

  override val registryKey: String
    get() = "io/papermc/paper/registry/RegistryKey"

  override val baseClass: ConvertToClassType
    get() = CodeTypes.of("net.strokkur.commands.internal.paper.PaperUniqueBrigadierArgumentConverter")

  override fun isResolverType(typeName: String): Boolean {
    return typeName == "io/papermc/paper/command/brigadier/argument/resolvers/ArgumentResolver"
      || typeName == "io/papermc/paper/command/brigadier/argument/resolvers/selector/SelectorArgumentResolver"
  }

  override fun isRangeProvider(typeName: String): Boolean {
    return typeName == "io/papermc/paper/command/brigadier/argument/range/RangeProvider"
  }
}
