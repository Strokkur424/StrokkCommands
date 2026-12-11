package net.strokkur.build.arguments.paper

import dev.denwav.hypo.asm.HypoAsm
import dev.denwav.hypo.types.pattern.TypePattern
import dev.denwav.hypo.types.pattern.TypePatterns
import dev.denwav.hypo.types.sig.TypeSignature
import net.strokkur.build.arguments.PlatformUtil
import net.strokkur.build.arguments.RegistryKeyType
import net.strokkur.build.arguments.toCodeType
import net.strokkur.jap.code.type.CodeClassType
import java.nio.file.Path

internal class RegistryKeyTypeIterator(path: Path) : Iterable<RegistryKeyType> {
  private val types: List<RegistryKeyType>

  init {
    val typeArgument = TypePattern.capture(TypePatterns.isClass())
    val pattern = TypePatterns.isClassNamed(PlatformUtil.registryKey)
      .and(TypePatterns.hasTypeArguments(typeArgument));

    types = HypoAsm.use<List<RegistryKeyType>, Exception>(path) { ctx ->
      val data = ctx.findClass(PlatformUtil.registryKey)!!
      return@use data.fields()
        .filter { it.signature() != null && pattern.match(it.signature()!!).matches() }
        .map {
          RegistryKeyType(
            toCodeType(typeArgument[pattern.match(it.signature()!!)] as TypeSignature) as CodeClassType,
            it.name()
          )
        }
        .sortedWith { r1, r2 -> r1.name.compareTo(r2.name) }
    }
  }

  override fun iterator(): Iterator<RegistryKeyType> = types.iterator()
}
