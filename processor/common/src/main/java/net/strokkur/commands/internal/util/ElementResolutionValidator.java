/*
 * StrokkCommands - A super simple annotation based zero-shade Paper command API library.
 * Copyright (C) 2025 Strokkur24
 *
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 2.1 of the License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library; if not, see <https://www.gnu.org/licenses/>.
 */
package net.strokkur.commands.internal.util;

import net.strokkur.commands.Subcommand;
import net.strokkur.commands.container.ManySubcommands;
import net.strokkur.jap.source.annotation.AnnotationsHolder;
import org.jspecify.annotations.Nullable;

import javax.lang.model.AnnotatedConstruct;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.AnnotationValue;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.RecordComponentElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.TypeParameterElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.ArrayType;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.ErrorType;
import javax.lang.model.type.ExecutableType;
import javax.lang.model.type.IntersectionType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.type.TypeVariable;
import javax.lang.model.type.UnionType;
import javax.lang.model.type.WildcardType;
import javax.lang.model.util.SimpleAnnotationValueVisitor14;
import javax.lang.model.util.SimpleTypeVisitor14;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/// Validates that an [Element] and all annotations and types referenced on it are resolved
/// (i.e. contain no [ErrorType] / [TypeKind#ERROR] or malformed error symbols) before passing
/// the element into `source-map`.
///
/// If an annotation or type cannot be resolved, skipping the element lets `javac` complete
/// cleanly and report its standard `cannot find symbol` diagnostic instead of crashing inside
/// annotation processing.
public final class ElementResolutionValidator {

  private static final String SUBCOMMAND_FQN = Subcommand.class.getCanonicalName();
  private static final String MANY_SUBCOMMANDS_FQN = ManySubcommands.class.getCanonicalName();
  private static final String STRING_FQN = String.class.getCanonicalName();

  private static final SimpleTypeVisitor14<Boolean, ValidationContext> TYPE_VALIDATOR =
    new SimpleTypeVisitor14<>(true) {
      @Override
      public Boolean visitError(ErrorType t, ValidationContext ctx) {
        return false;
      }

      @Override
      public Boolean visitDeclared(DeclaredType t, ValidationContext ctx) {
        final Element asElement = t.asElement();
        if (!(asElement instanceof TypeElement typeElement) || !hasValidPackageEnclosure(typeElement)) {
          return false;
        }

        final TypeMirror enclosingType = t.getEnclosingType();
        if (enclosingType.getKind() != TypeKind.NONE && !validateType(enclosingType, ctx)) {
          return false;
        }

        for (TypeMirror typeArgument : t.getTypeArguments()) {
          if (!validateType(typeArgument, ctx)) {
            return false;
          }
        }

        return true;
      }

      @Override
      public Boolean visitArray(ArrayType t, ValidationContext ctx) {
        return validateType(t.getComponentType(), ctx);
      }

      @Override
      public Boolean visitWildcard(WildcardType t, ValidationContext ctx) {
        final TypeMirror extendsBound = t.getExtendsBound();
        if (extendsBound != null && !validateType(extendsBound, ctx)) {
          return false;
        }

        final TypeMirror superBound = t.getSuperBound();
        return superBound == null || validateType(superBound, ctx);
      }

      @Override
      public Boolean visitTypeVariable(TypeVariable t, ValidationContext ctx) {
        if (!ctx.visitedTypeVars.add(t)) {
          return true;
        }

        final TypeMirror upperBound = t.getUpperBound();
        if (upperBound != null && !validateType(upperBound, ctx)) {
          return false;
        }

        final TypeMirror lowerBound = t.getLowerBound();
        return lowerBound == null
          || lowerBound.getKind() == TypeKind.NULL
          || lowerBound.getKind() == TypeKind.NONE
          || validateType(lowerBound, ctx);
      }

      @Override
      public Boolean visitIntersection(IntersectionType t, ValidationContext ctx) {
        for (TypeMirror bound : t.getBounds()) {
          if (!validateType(bound, ctx)) {
            return false;
          }
        }
        return true;
      }

      @Override
      public Boolean visitUnion(UnionType t, ValidationContext ctx) {
        for (TypeMirror alternative : t.getAlternatives()) {
          if (!validateType(alternative, ctx)) {
            return false;
          }
        }
        return true;
      }

      @Override
      public Boolean visitExecutable(ExecutableType t, ValidationContext ctx) {
        if (!validateType(t.getReturnType(), ctx)) {
          return false;
        }
        for (TypeMirror paramType : t.getParameterTypes()) {
          if (!validateType(paramType, ctx)) {
            return false;
          }
        }
        for (TypeMirror thrownType : t.getThrownTypes()) {
          if (!validateType(thrownType, ctx)) {
            return false;
          }
        }
        for (TypeVariable typeVar : t.getTypeVariables()) {
          if (!validateType(typeVar, ctx)) {
            return false;
          }
        }
        return true;
      }
    };

  private static final SimpleAnnotationValueVisitor14<Boolean, AnnotationValueContext> VALUE_VALIDATOR =
    new SimpleAnnotationValueVisitor14<>(true) {
      @Override
      public Boolean visitString(String s, AnnotationValueContext ctx) {
        return isStringType(ctx.expectedType);
      }

      @Override
      public Boolean visitType(TypeMirror t, AnnotationValueContext ctx) {
        return validateType(t, ctx.validationContext);
      }

      @Override
      public Boolean visitAnnotation(AnnotationMirror a, AnnotationValueContext ctx) {
        return validateAnnotation(a, ctx.validationContext);
      }

      @Override
      public Boolean visitEnumConstant(VariableElement c, AnnotationValueContext ctx) {
        return validateType(c.asType(), ctx.validationContext);
      }

      @Override
      public Boolean visitArray(List<? extends AnnotationValue> vals, AnnotationValueContext ctx) {
        final TypeMirror componentType = ctx.expectedType instanceof ArrayType arrayType
          ? arrayType.getComponentType()
          : ctx.expectedType;
        final AnnotationValueContext componentCtx = new AnnotationValueContext(componentType, ctx.validationContext);
        for (AnnotationValue val : vals) {
          if (!val.accept(this, componentCtx)) {
            return false;
          }
        }
        return true;
      }

      @Override
      public Boolean visitUnknown(AnnotationValue av, AnnotationValueContext ctx) {
        return false;
      }
    };

  private ElementResolutionValidator() throws IllegalAccessError {
    throw new IllegalAccessError("This class cannot be instantiated.");
  }

  public static boolean isResolved(Element element) {
    return validateElement(element, new ValidationContext());
  }

  private static boolean validateElement(Element element, ValidationContext ctx) {
    if (!validateAnnotations(element, ctx)) {
      return false;
    }

    if (element instanceof TypeElement typeElement) {
      if (!hasValidPackageEnclosure(typeElement)) {
        return false;
      }
      if (!ctx.visitedElements.add(typeElement)) {
        return true;
      }

      if (!validateTypeParameters(typeElement.getTypeParameters(), ctx)) {
        return false;
      }

      final TypeMirror superclass = typeElement.getSuperclass();
      if (superclass.getKind() != TypeKind.NONE && !validateType(superclass, ctx)) {
        return false;
      }

      for (TypeMirror iface : typeElement.getInterfaces()) {
        if (!validateType(iface, ctx)) {
          return false;
        }
      }

      for (RecordComponentElement component : typeElement.getRecordComponents()) {
        if (!validateAnnotations(component, ctx) || !validateType(component.asType(), ctx)) {
          return false;
        }
      }

      for (Element enclosed : typeElement.getEnclosedElements()) {
        if (enclosed instanceof ExecutableElement
          || enclosed instanceof VariableElement
          || enclosed instanceof TypeElement) {
          if (!validateElement(enclosed, ctx)) {
            return false;
          }
        }
      }
      return true;
    }

    if (element instanceof ExecutableElement executable) {
      if (executable.getEnclosingElement() instanceof TypeElement enclosingType
        && !hasValidPackageEnclosure(enclosingType)) {
        return false;
      }
      if (!validateTypeParameters(executable.getTypeParameters(), ctx)) {
        return false;
      }
      if (!validateType(executable.getReturnType(), ctx)) {
        return false;
      }
      for (TypeMirror thrownType : executable.getThrownTypes()) {
        if (!validateType(thrownType, ctx)) {
          return false;
        }
      }
      for (VariableElement param : executable.getParameters()) {
        if (!validateAnnotations(param, ctx) || !validateType(param.asType(), ctx)) {
          return false;
        }
      }
      return true;
    }

    if (element instanceof VariableElement variable) {
      if (variable.getEnclosingElement() instanceof TypeElement enclosingType
        && !hasValidPackageEnclosure(enclosingType)) {
        return false;
      }
      final TypeMirror variableType = variable.asType();
      if (!validateType(variableType, ctx)) {
        return false;
      }
      if (hasSubcommandAnnotation(variable, 0)
        && variableType instanceof DeclaredType declared
        && declared.asElement() instanceof TypeElement fieldTypeElement) {
        return validateElement(fieldTypeElement, ctx);
      }
      return true;
    }

    if (element instanceof RecordComponentElement component) {
      return validateType(component.asType(), ctx);
    }

    return true;
  }

  private static boolean validateTypeParameters(List<? extends TypeParameterElement> typeParameters, ValidationContext ctx) {
    for (TypeParameterElement typeParam : typeParameters) {
      if (!validateAnnotations(typeParam, ctx)) {
        return false;
      }
      for (TypeMirror bound : typeParam.getBounds()) {
        if (!validateType(bound, ctx)) {
          return false;
        }
      }
    }
    return true;
  }

  private static boolean validateAnnotations(AnnotatedConstruct construct, ValidationContext ctx) {
    for (AnnotationMirror mirror : construct.getAnnotationMirrors()) {
      if (!validateAnnotation(mirror, ctx)) {
        return false;
      }
    }
    return true;
  }

  private static boolean validateAnnotation(AnnotationMirror mirror, ValidationContext ctx) {
    final DeclaredType annotationType = mirror.getAnnotationType();
    if (annotationType == null || annotationType.getKind() != TypeKind.DECLARED) {
      return false;
    }

    final Element annotationElement = annotationType.asElement();
    if (!(annotationElement instanceof TypeElement typeElement) || !hasValidPackageEnclosure(typeElement)) {
      return false;
    }

    if (ctx.visitedMetaAnnotations.add(typeElement) && !validateAnnotations(typeElement, ctx)) {
      return false;
    }

    for (Map.Entry<? extends ExecutableElement, ? extends AnnotationValue> entry : mirror.getElementValues().entrySet()) {
      final TypeMirror expectedType = entry.getKey().getReturnType();
      final AnnotationValue value = entry.getValue();
      if (!value.accept(VALUE_VALIDATOR, new AnnotationValueContext(expectedType, ctx))) {
        return false;
      }
    }

    return true;
  }

  private static boolean validateType(@Nullable TypeMirror type, ValidationContext ctx) {
    if (type == null || type.getKind() == TypeKind.ERROR) {
      return false;
    }
    if (!validateAnnotations(type, ctx)) {
      return false;
    }
    return type.accept(TYPE_VALIDATOR, ctx);
  }

  private static boolean hasValidPackageEnclosure(TypeElement element) {
    Element current = element;
    do {
      current = current.getEnclosingElement();
    } while (current instanceof TypeElement);
    return current instanceof PackageElement;
  }

  private static boolean isStringType(TypeMirror type) {
    if (type instanceof ArrayType arrayType) {
      return isStringType(arrayType.getComponentType());
    }
    return type.getKind() == TypeKind.DECLARED
      && type instanceof DeclaredType declared
      && declared.asElement() instanceof TypeElement typeElement
      && typeElement.getQualifiedName().contentEquals(STRING_FQN);
  }

  private static boolean hasSubcommandAnnotation(Element element, int depth) {
    if (depth > AnnotationsHolder.MAX_INHERITANCE_LAYER) {
      return false;
    }
    for (AnnotationMirror mirror : element.getAnnotationMirrors()) {
      final DeclaredType annotationType = mirror.getAnnotationType();
      if (annotationType != null
        && annotationType.getKind() == TypeKind.DECLARED
        && annotationType.asElement() instanceof TypeElement typeElement) {
        if (typeElement.getQualifiedName().contentEquals(SUBCOMMAND_FQN)
          || typeElement.getQualifiedName().contentEquals(MANY_SUBCOMMANDS_FQN)) {
          return true;
        }
        if (depth < AnnotationsHolder.MAX_INHERITANCE_LAYER
          && hasSubcommandAnnotation(typeElement, depth + 1)) {
          return true;
        }
      }
    }
    return false;
  }

  private record AnnotationValueContext(TypeMirror expectedType, ValidationContext validationContext) {}

  private static final class ValidationContext {
    private final Set<Element> visitedElements = new HashSet<>();
    private final Set<Element> visitedMetaAnnotations = new HashSet<>();
    private final Set<TypeVariable> visitedTypeVars = Collections.newSetFromMap(new IdentityHashMap<>());
  }
}
