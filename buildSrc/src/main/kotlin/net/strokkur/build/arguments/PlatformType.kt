package net.strokkur.build.arguments

import net.strokkur.build.arguments.fidorial.FidorialConverterDefinitions
import net.strokkur.build.arguments.paper.PaperConverterDefinitions

enum class PlatformType(internal val platform: ConverterDefinitionsPlatform) {
  PAPER(PaperConverterDefinitions),
  FIDORIAL(FidorialConverterDefinitions)
}
