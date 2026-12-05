package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.model.LanguageSpec
import com.example.ui.theme.SyntaxCommentDark
import com.example.ui.theme.SyntaxCommentLight
import com.example.ui.theme.SyntaxKeywordDark
import com.example.ui.theme.SyntaxKeywordLight
import com.example.ui.theme.SyntaxNumberDark
import com.example.ui.theme.SyntaxNumberLight
import com.example.ui.theme.SyntaxStringDark
import com.example.ui.theme.SyntaxStringLight
import com.example.ui.theme.SyntaxTagDark
import com.example.ui.theme.SyntaxTagLight
import com.example.ui.theme.SyntaxTypeDark
import com.example.ui.theme.SyntaxTypeLight

class CodeSyntaxVisualTransformation(
    private val language: LanguageSpec,
    private val isDarkTheme: Boolean
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(
            text = highlightCode(text.text, language, isDarkTheme),
            offsetMapping = OffsetMapping.Identity
        )
    }

    companion object {
        private val pythonKeywords = setOf(
            "def", "class", "if", "elif", "else", "for", "while", "in", "not", "and", "or",
            "return", "import", "from", "as", "with", "try", "except", "finally", "raise",
            "pass", "break", "continue", "lambda", "yield", "async", "await", "True", "False", "None"
        )
        private val goKeywords = setOf(
            "package", "import", "func", "var", "const", "type", "struct", "interface", "map",
            "chan", "go", "defer", "return", "if", "else", "for", "range", "switch", "case",
            "default", "select", "break", "continue", "true", "false", "nil", "make", "len", "append"
        )
        private val cppKeywords = setOf(
            "int", "long", "double", "float", "char", "bool", "void", "auto", "const", "constexpr",
            "class", "struct", "public", "private", "protected", "virtual", "override", "template",
            "typename", "namespace", "using", "return", "if", "else", "for", "while", "switch",
            "case", "break", "continue", "new", "delete", "nullptr", "true", "false", "include", "std"
        )
        private val javaKeywords = setOf(
            "public", "private", "protected", "class", "interface", "extends", "implements", "static",
            "final", "void", "int", "long", "double", "boolean", "char", "var", "new", "return",
            "if", "else", "for", "while", "switch", "case", "try", "catch", "finally", "throw",
            "import", "package", "this", "super", "true", "false", "null"
        )
        private val jsKeywords = setOf(
            "const", "let", "var", "function", "return", "if", "else", "for", "while", "switch",
            "case", "break", "continue", "async", "await", "try", "catch", "throw", "new", "class",
            "import", "export", "from", "default", "true", "false", "null", "undefined", "typeof"
        )
        private val typeNames = setOf(
            "String", "List", "Map", "Set", "Int", "Integer", "System", "Math", "Promise",
            "Array", "Object", "JSON", "console", "document", "window", "fmt", "strings",
            "vector", "unordered_map", "string", "cout", "endl", "print", "len", "range", "enumerate"
        )

        private val numberRegex = Regex("\\b\\d+(\\.\\d+)?\\b")
        private val wordRegex = Regex("\\b[A-Za-z_][A-Za-z0-9_]*\\b")
        private val htmlTagRegex = Regex("</?[A-Za-z0-9\\-]+|/?\\s*>")
        private val stringRegex = Regex("\"([^\"\\\\]|\\\\.)*\"|'([^'\\\\]|\\\\.)*'|`([^`\\\\]|\\\\.)*`")
        private val hashCommentRegex = Regex("#[^\\n]*")
        private val slashCommentRegex = Regex("//[^\\n]*|/\\*[\\s\\S]*?\\*/")
        private val htmlCommentRegex = Regex("<!--[\\s\\S]*?-->")
        private val preprocessorRegex = Regex("^\\s*#include\\b[^\\n]*", RegexOption.MULTILINE)

        fun highlightCode(code: String, language: LanguageSpec, isDarkTheme: Boolean): AnnotatedString {
            val kwColor: Color = if (isDarkTheme) SyntaxKeywordDark else SyntaxKeywordLight
            val strColor: Color = if (isDarkTheme) SyntaxStringDark else SyntaxStringLight
            val cmtColor: Color = if (isDarkTheme) SyntaxCommentDark else SyntaxCommentLight
            val numColor: Color = if (isDarkTheme) SyntaxNumberDark else SyntaxNumberLight
            val typeColor: Color = if (isDarkTheme) SyntaxTypeDark else SyntaxTypeLight
            val tagColor: Color = if (isDarkTheme) SyntaxTagDark else SyntaxTagLight

            val keywords = when (language) {
                LanguageSpec.PYTHON -> pythonKeywords
                LanguageSpec.GO -> goKeywords
                LanguageSpec.CPP -> cppKeywords
                LanguageSpec.JAVA -> javaKeywords
                LanguageSpec.JAVASCRIPT -> jsKeywords
                LanguageSpec.HTML -> jsKeywords
            }

            return buildAnnotatedString {
                append(code)

                if (language == LanguageSpec.HTML) {
                    htmlTagRegex.findAll(code).forEach { match ->
                        addStyle(
                            SpanStyle(color = tagColor, fontWeight = FontWeight.SemiBold),
                            match.range.first,
                            match.range.last + 1
                        )
                    }
                }

                numberRegex.findAll(code).forEach { match ->
                    addStyle(
                        SpanStyle(color = numColor),
                        match.range.first,
                        match.range.last + 1
                    )
                }

                wordRegex.findAll(code).forEach { match ->
                    val word = match.value
                    when {
                        word in keywords -> addStyle(
                            SpanStyle(color = kwColor, fontWeight = FontWeight.SemiBold),
                            match.range.first,
                            match.range.last + 1
                        )
                        word in typeNames -> addStyle(
                            SpanStyle(color = typeColor),
                            match.range.first,
                            match.range.last + 1
                        )
                    }
                }

                if (language == LanguageSpec.CPP) {
                    preprocessorRegex.findAll(code).forEach { match ->
                        addStyle(
                            SpanStyle(color = kwColor),
                            match.range.first,
                            match.range.last + 1
                        )
                    }
                }

                // Strings override keywords/numbers inside quotes
                stringRegex.findAll(code).forEach { match ->
                    addStyle(
                        SpanStyle(color = strColor),
                        match.range.first,
                        match.range.last + 1
                    )
                }

                // Comments override everything inside comments
                val commentPattern = when (language) {
                    LanguageSpec.PYTHON -> hashCommentRegex
                    LanguageSpec.HTML -> htmlCommentRegex
                    else -> slashCommentRegex
                }
                commentPattern.findAll(code).forEach { match ->
                    addStyle(
                        SpanStyle(color = cmtColor, fontStyle = FontStyle.Italic),
                        match.range.first,
                        match.range.last + 1
                    )
                }
                if (language == LanguageSpec.HTML) {
                    slashCommentRegex.findAll(code).forEach { match ->
                        addStyle(
                            SpanStyle(color = cmtColor, fontStyle = FontStyle.Italic),
                            match.range.first,
                            match.range.last + 1
                        )
                    }
                }
            }
        }
    }
}
