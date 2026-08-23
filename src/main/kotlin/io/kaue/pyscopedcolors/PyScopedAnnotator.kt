package io.kaue.pyscopedcolors

import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.psi.PsiElement
import com.intellij.psi.util.PsiTreeUtil
import com.jetbrains.python.codeInsight.dataflow.scope.ScopeUtil
import com.jetbrains.python.psi.PyExpression
import com.jetbrains.python.psi.PyFile
import com.jetbrains.python.psi.PyFromImportStatement
import com.jetbrains.python.psi.PyFunction
import com.jetbrains.python.psi.PyImportStatement
import com.jetbrains.python.psi.PyClass
import com.jetbrains.python.psi.PyReferenceExpression
import com.jetbrains.python.psi.PyTargetExpression
import com.jetbrains.python.psi.impl.PyBuiltinCache
import com.jetbrains.python.psi.types.PyClassType
import com.jetbrains.python.psi.types.TypeEvalContext

class PyScopedAnnotator : Annotator {

    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        if (isInsideImport(element)) return
        when (element) {
            is PyTargetExpression -> handleTarget(element, holder)
            is PyReferenceExpression -> handleReference(element, holder)
        }
    }

    private fun isInsideImport(element: PsiElement): Boolean =
        PsiTreeUtil.getParentOfType(
            element,
            PyFromImportStatement::class.java,
            PyImportStatement::class.java
        ) != null

    private fun handleTarget(target: PyTargetExpression, holder: AnnotationHolder) {
        val name = target.name ?: return
        val nameNode = target.nameElement ?: return
        val qualifier = target.qualifier

        val key: TextAttributesKey = if (qualifier != null) {
            keyForQualified(target, qualifier) ?: return
        } else {
            when (ScopeUtil.getScopeOwner(target)) {
                is PyFile -> if (isConstantName(name)) PyScopedColors.CONSTANT else PyScopedColors.GLOBAL_VARIABLE
                is PyClass -> PyScopedColors.STATIC_FIELD
                else -> return
            }
        }
        apply(holder, nameNode.textRange, key)
    }

    private fun handleReference(ref: PyReferenceExpression, holder: AnnotationHolder) {
        val nameNode = ref.nameElement ?: return
        val name = ref.name ?: return
        val qualifier = ref.qualifier

        val key: TextAttributesKey = if (qualifier != null) {
            if (ref.reference.resolve() is PyFunction) return
            keyForQualified(ref, qualifier) ?: return
        } else {
            val resolved = ref.reference.resolve() ?: return
            if (resolved is PyClass && PyBuiltinCache.getInstance(ref).isBuiltin(resolved)) {
                PyScopedColors.BUILTIN_CLASS
            } else {
                if (resolved !is PyTargetExpression) return
                if (ScopeUtil.getScopeOwner(resolved) !is PyFile) return
                if (isConstantName(name)) PyScopedColors.CONSTANT else PyScopedColors.GLOBAL_VARIABLE
            }
        }
        apply(holder, nameNode.textRange, key)
    }

    private fun keyForQualified(element: PsiElement, qualifier: PyExpression): TextAttributesKey? {
        val context = TypeEvalContext.codeAnalysis(element.project, element.containingFile)
        val type = context.getType(qualifier) ?: return null
        return when {
            type is PyClassType && type.isDefinition -> PyScopedColors.STATIC_FIELD
            type is PyClassType -> PyScopedColors.INSTANCE_FIELD
            else -> null
        }
    }

    private fun apply(holder: AnnotationHolder, range: com.intellij.openapi.util.TextRange, key: TextAttributesKey) {
        holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
            .range(range)
            .textAttributes(key)
            .create()
    }

    private fun isConstantName(name: String): Boolean = CONSTANT_REGEX.matches(name)

    companion object {
        private val CONSTANT_REGEX = Regex("^[A-Z_][A-Z0-9_]*$")
    }
}
