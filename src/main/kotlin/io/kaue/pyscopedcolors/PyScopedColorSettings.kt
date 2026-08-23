package io.kaue.pyscopedcolors

import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory
import com.intellij.openapi.options.colors.AttributesDescriptor
import com.intellij.openapi.options.colors.ColorDescriptor
import com.intellij.openapi.options.colors.ColorSettingsPage
import com.jetbrains.python.PythonFileType
import com.jetbrains.python.PythonLanguage
import javax.swing.Icon

class PyScopedColorSettings : ColorSettingsPage {

    private val descriptors = arrayOf(
        AttributesDescriptor("Instance field (self.foo, obj.prop)", PyScopedColors.INSTANCE_FIELD),
        AttributesDescriptor("Static field (Class.attr, class var)", PyScopedColors.STATIC_FIELD),
        AttributesDescriptor("Module constant (ALL_UPPER)", PyScopedColors.CONSTANT),
        AttributesDescriptor("Global variable", PyScopedColors.GLOBAL_VARIABLE),
        AttributesDescriptor("Builtin class (dict, list, str, Exception)", PyScopedColors.BUILTIN_CLASS),
    )

    override fun getDisplayName(): String = "Python Scoped"

    override fun getIcon(): Icon? = PythonFileType.INSTANCE.icon

    override fun getHighlighter(): SyntaxHighlighter =
        SyntaxHighlighterFactory.getSyntaxHighlighter(PythonLanguage.getInstance(), null, null)

    override fun getDemoText(): String = """
        GLOBAL_CONST = 42
        config_dict = {"x": 1}
        counter = 0

        class Foo:
            static_attr = "hi"

            def __init__(self):
                self.instance_attr = 1

            def use(self):
                print(self.instance_attr + Foo.static_attr)
                print(GLOBAL_CONST + config_dict["x"] + counter)
    """.trimIndent()

    override fun getAdditionalHighlightingTagToDescriptorMap(): Map<String, TextAttributesKey> = emptyMap()

    override fun getAttributeDescriptors(): Array<AttributesDescriptor> = descriptors

    override fun getColorDescriptors(): Array<ColorDescriptor> = ColorDescriptor.EMPTY_ARRAY
}
