package net.strokkur.build.arguments

import net.strokkur.jap.code.annotations.CodeAnnotation
import net.strokkur.jap.code.classmodel.CodeClass
import net.strokkur.jap.code.classmodel.CodeMethod
import net.strokkur.jap.code.classmodel.builder.ClassBuilder
import net.strokkur.jap.code.convert.ConvertToExpression
import net.strokkur.jap.code.convert.ConvertToStatement
import net.strokkur.jap.code.expression.Expressions
import net.strokkur.jap.code.statement.Statements
import net.strokkur.jap.code.type.CodeTypes
import net.strokkur.jap.code.util.Modifiers
import net.strokkur.jap.code.util.StyleConfig
import java.nio.file.Path

internal class ArgumentConverterBuilder(
  val target: String,
  val path: Path
) {
  val listToOne = listOf("player", "entity")
  val finePosValued = listOf("columnFinePosition", "finePosition")

  fun isHandledSeparately(type: ArgumentType): Boolean {
    return type.methodName in arrayOf("angle", "signedMessage", "time", "pattern")
  }

  // TODO: problem for tomorrow me :3

  fun createClass(): CodeClass {
    val builder = ClassBuilder(CodeTypes.of(target))
    builder.addAnnotations(
      CodeAnnotation.of(
        ConverterTypes.AUTO_SERVICE,
        ConverterTypes.BRIGADIER_ARGUMENT_CONVERTER.chainField("class")
      )
    )
    builder.addModifiers(Modifiers.PUBLIC, Modifiers.FINAL)
    builder.extendsClass(PlatformUtil.baseClass)

    val initializeBuilder = CodeMethod.builder("initializeArguments")
      .addModifiers(Modifiers.PROTECTED)
      .addAnnotations(CodeTypes.of(Override::class.java))

    val initializeArgumentsCode: MutableList<ConvertToStatement> = mutableListOf(
      Expressions.superExpr().chainMethod("initializeArguments"),
      Statements.blank()
    )

    val unhandled: MutableList<ArgumentType> = mutableListOf()
    for (argumentType in PlatformUtil.argumentTypeIterator(path)) {
      if (isHandledSeparately(argumentType)) {
        unhandled.add(argumentType)
        continue
      }

      val resolverType = resolverType(path, argumentType.returnTypeClass)
      if (resolverType != null) {
        if (resolverType.rawResolvedType.name() == "List") {
          val methodName = if (argumentType.methodName in listToOne) "putListToOneResolver" else "putListResolver"
          initializeArgumentsCode.add(
            Expressions.methodInvocation(methodName)
              .addParameters(
                Expressions.string(argumentType.methodName),
                ConverterTypes.CODE_TYPES.chainMethod(
                  "of",
                  Expressions.string(argumentType.returnType.identifiableName())
                ),
                ConverterTypes.CODE_TYPES.chainMethod(
                  "of",
                  Expressions.string(resolverType.resolvedType.identifiableName()),
                )
              )
              .setStyle(StyleConfig.MULTILINE)
          )
        } else if (resolverType.rawResolvedType.name() == "Collection") {
          initializeArgumentsCode.add(
            Expressions.methodInvocation("putCollectionResolver")
              .addParameters(
                Expressions.string(argumentType.methodName),
                ConverterTypes.CODE_TYPES.chainMethod(
                  "of",
                  Expressions.string(argumentType.returnType.identifiableName())
                ),
                ConverterTypes.CODE_TYPES.chainMethod(
                  "of",
                  Expressions.string(resolverType.resolvedType.identifiableName()),
                )
              )
              .setStyle(StyleConfig.MULTILINE)
          )
        } else if (argumentType.methodName in finePosValued) {
          if (argumentType.args.isEmpty()) {
            // This will be handled by the variant *with* args.
            continue
          }

          initializeArgumentsCode.add(
            Expressions.methodInvocation("putResolverValued")
              .addParameters(
                Expressions.string(argumentType.methodName),
                ConverterTypes.CODE_TYPES.chainMethod(
                  "of",
                  Expressions.string(argumentType.returnType.identifiableName())
                ),
                ConverterTypes.CODE_TYPES.chainMethod(
                  "of",
                  Expressions.string(resolverType.resolvedType.identifiableName()),
                ),
                CodeTypes.of("net.strokkur.commands.paper.arguments.FinePosArg").chainField("class")
              )
              .setStyle(StyleConfig.MULTILINE)
          )
        } else {
          initializeArgumentsCode.add(
            Expressions.methodInvocation("putResolver")
              .addParameters(
                Expressions.string(argumentType.methodName),
                ConverterTypes.CODE_TYPES.chainMethod(
                  "of",
                  Expressions.string(argumentType.returnType.identifiableName())
                ),
                ConverterTypes.CODE_TYPES.chainMethod(
                  "of",
                  Expressions.string(resolverType.resolvedType.identifiableName()),
                )
              )
              .setStyle(StyleConfig.MULTILINE)
          )
        }
        continue
      }

      initializeArgumentsCode.add(
        Expressions.methodInvocation("putSimple")
          .addParameters(
            Expressions.string(argumentType.methodName),
            Expressions.string(argumentType.returnType.identifiableName())
          )
      )
      rangeType(path, argumentType.returnTypeClass)?.let { range ->
        initializeArgumentsCode.add(
          Expressions.methodInvocation("putRange")
            .addParameters(
              Expressions.string(argumentType.methodName),
              Expressions.string(argumentType.returnType.identifiableName()),
              Expressions.string(range.identifiableName())
            )
        )
      }
    }

    initializeArgumentsCode.add(Statements.blank())
    for (registryKeyType in PlatformUtil.registryKeyTypeIterator(path)) {
      val type: ConvertToExpression

      val typeName = registryKeyType.type.identifiableName()
      if (typeName.endsWith("<?>")) {
        type = ConverterTypes.CODE_TYPES.chainMethod(
          "of",
          Expressions.string(typeName.substring(0, typeName.length - 3))
        ).chainMethod("typed", ConverterTypes.CODE_TYPES.chainMethod("genericWildcard"))
      } else {
        type = ConverterTypes.CODE_TYPES.chainMethod(
          "of",
          Expressions.string(typeName)
        )
      }

      initializeArgumentsCode.add(
        Expressions.methodInvocation("putRegistry")
          .addParameters(
            Expressions.string(registryKeyType.name),
            type
          )
      )
    }

    // Add unhandled arguments type to the start as a comment.
    val unhandledArgumentTypes = unhandled.map { "\n- ${it}" }.joinToString("")
    if (unhandled.isNotEmpty()) {
      initializeArgumentsCode.addFirst(
        Statements.comment(
          "The following arguments were skipped. These should be handled in the superclass:${unhandledArgumentTypes}"
        )
      )
    }

    initializeBuilder.setCode(*initializeArgumentsCode.toTypedArray())
    builder.addMethods(initializeBuilder)
    return builder.build()
  }
}
