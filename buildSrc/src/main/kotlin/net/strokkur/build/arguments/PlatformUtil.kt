package net.strokkur.build.arguments

import net.strokkur.jap.code.convert.ConvertToClassType
import java.nio.file.Path

@Suppress("ObjectPropertyName")
internal object PlatformUtil : ConverterDefinitionsPlatform {
  val _definitionsScopedValue: ScopedValue<ConverterDefinitionsPlatform> = ScopedValue.newInstance()

  override val argumentTypes: String
    get() = _definitionsScopedValue.get().argumentTypes

  override val registryKey: String
    get() = _definitionsScopedValue.get().registryKey

  override val baseClass: ConvertToClassType
    get() = _definitionsScopedValue.get().baseClass

  override fun isResolverType(typeName: String): Boolean =
    _definitionsScopedValue.get().isResolverType(typeName)

  override fun isRangeProvider(typeName: String): Boolean =
    _definitionsScopedValue.get().isRangeProvider(typeName)

  override fun registryKeyTypeIterator(path: Path): Iterable<RegistryKeyType> =
    _definitionsScopedValue.get().registryKeyTypeIterator(path)

  override fun argumentTypeIterator(path: Path): Iterable<ArgumentType> =
    _definitionsScopedValue.get().argumentTypeIterator(path)
}
