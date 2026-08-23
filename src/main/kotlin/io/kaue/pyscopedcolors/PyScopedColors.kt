package io.kaue.pyscopedcolors

import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey

object PyScopedColors {
    val INSTANCE_FIELD: TextAttributesKey = TextAttributesKey.createTextAttributesKey(
        "PY_SCOPED.INSTANCE_FIELD",
        DefaultLanguageHighlighterColors.INSTANCE_FIELD
    )
    val STATIC_FIELD: TextAttributesKey = TextAttributesKey.createTextAttributesKey(
        "PY_SCOPED.STATIC_FIELD",
        DefaultLanguageHighlighterColors.STATIC_FIELD
    )
    val CONSTANT: TextAttributesKey = TextAttributesKey.createTextAttributesKey(
        "PY_SCOPED.CONSTANT",
        DefaultLanguageHighlighterColors.CONSTANT
    )
    val GLOBAL_VARIABLE: TextAttributesKey = TextAttributesKey.createTextAttributesKey(
        "PY_SCOPED.GLOBAL_VARIABLE",
        DefaultLanguageHighlighterColors.GLOBAL_VARIABLE
    )
    val BUILTIN_CLASS: TextAttributesKey = TextAttributesKey.createTextAttributesKey(
        "PY_SCOPED.BUILTIN_CLASS",
        DefaultLanguageHighlighterColors.CLASS_NAME
    )
}
