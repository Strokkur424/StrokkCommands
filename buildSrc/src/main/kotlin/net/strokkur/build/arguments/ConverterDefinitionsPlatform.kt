package net.strokkur.build.arguments

import net.strokkur.build.arguments.paper.ArgumentTypesIterator
import net.strokkur.build.arguments.paper.RegistryKeyTypeIterator
import net.strokkur.jap.code.convert.ConvertToClassType
import java.nio.file.Path

internal interface ConverterDefinitionsPlatform {

  val argumentTypes: String

  val registryKey: String

  val baseClass: ConvertToClassType

  fun isResolverType(typeName: String): Boolean

  fun isRangeProvider(typeName: String): Boolean

  fun registryKeyTypeIterator(path: Path): Iterable<RegistryKeyType> = RegistryKeyTypeIterator(path)

  fun argumentTypeIterator(path: Path): Iterable<ArgumentType> = ArgumentTypesIterator(path)
}
