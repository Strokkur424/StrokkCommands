package net.strokkur.build.arguments.paper

import dev.denwav.hypo.asm.AsmClassDataProvider
import dev.denwav.hypo.core.HypoContext
import dev.denwav.hypo.model.ClassProviderRoot
import dev.denwav.hypo.types.kind.ClassType
import dev.denwav.hypo.types.pattern.TypePattern
import dev.denwav.hypo.types.pattern.TypePatterns
import net.strokkur.build.arguments.ArgumentType
import net.strokkur.build.arguments.PlatformUtil
import net.strokkur.build.arguments.toCodeType
import net.strokkur.jap.code.type.CodeTypes
import java.nio.file.Path

internal class ArgumentTypesIterator(path: Path) : Iterable<ArgumentType> {
  val argumentTypes: List<ArgumentType>

  init {
    val ctx = HypoContext.builder()
      .withProvider(AsmClassDataProvider.of(ClassProviderRoot.fromJar(path)))
      .withContextProvider(AsmClassDataProvider.of(ClassProviderRoot.ofJdk()))
      .build()

    val typeArgument = TypePattern.capture(TypePatterns.isClass())
    val pattern = TypePatterns.isClassNamed("com/mojang/brigadier/arguments/ArgumentType")
      .and(TypePatterns.hasTypeArguments(typeArgument));

    val data = ctx.provider.findClass(PlatformUtil.argumentTypes)!!
    argumentTypes = data.methods()
      .filter { !it.name().contains("resource") }
      .filter { it.signature()?.let { pattern.match(it.returnType).matches() } ?: false }
      .map { data ->
        val returnType = (typeArgument.getOrNull(pattern.match(data.signature()!!.returnType)) as ClassType).name
        return@map ArgumentType(
          data.name(),
          CodeTypes.of(returnType.replace('/', '.')),
          returnType,
          data.params()
            .map { toCodeType(it) }
            .toTypedArray()
        )
      }
      .sortedWith { a1, a2 -> a1.methodName.compareTo(a2.methodName) }

    ctx.close()
  }

  override fun iterator(): Iterator<ArgumentType> {
    return argumentTypes.iterator()
  }
}
