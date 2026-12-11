package net.strokkur.build.arguments

import net.strokkur.jap.code.type.CodeClassType
import net.strokkur.jap.code.type.CodeType

internal class ArgumentType(
  val methodName: String,
  val returnType: CodeClassType,
  val returnTypeClass: String,
  val args: Array<CodeType>
) {
  override fun toString(): String {
    val argsString = args.joinToString(", ") { it.simpleName() }
    val nameAndArgs = "${methodName}(${argsString})"

    return nameAndArgs + (" ".repeat(30 - nameAndArgs.length)) + returnType.identifiableName()
  }
}
