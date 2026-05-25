package com.example.ui.editor

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.ui.theme.EditorTheme

class SyntaxHighlightingTransformation(
    private val extension: String,
    private val theme: EditorTheme
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val rawText = text.text
        val builder = AnnotatedString.Builder(rawText)

        try {
            when (extension.lowercase()) {
                "html", "xml" -> highlightHtml(rawText, builder)
                "css" -> highlightCss(rawText, builder)
                "js", "json" -> highlightJavaScript(rawText, builder)
                "py" -> highlightPython(rawText, builder)
                "kt" -> highlightKotlin(rawText, builder)
                else -> { /* No highlighting for raw text */ }
            }
        } catch (e: Exception) {
            // Fallback safely to plain text
        }

        return TransformedText(builder.toAnnotatedString(), OffsetMapping.Identity)
    }

    private fun highlightHtml(text: String, builder: AnnotatedString.Builder) {
        // Comments <!-- ... -->
        val commentRegex = Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL)
        commentRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.commentColor), match.range.first, match.range.last + 1)
        }

        // Tag brackets <... >
        val tagRegex = Regex("</?[a-zA-Z0-9:-]+([^>]*?)>")
        tagRegex.findAll(text).forEach { match ->
            val tagRange = match.range
            // Highlight name portion of tag
            val nameRegex = Regex("</?[a-zA-Z0-9:-]+")
            nameRegex.find(match.value)?.let { nameMatch ->
                val start = tagRange.first + nameMatch.range.first
                val end = tagRange.first + nameMatch.range.last + 1
                builder.addStyle(SpanStyle(color = theme.tagColor), start, end)
            }
        }

        // Strings
        val stringRegex = Regex("\"[^\"]*\"|'[^']*'")
        stringRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.stringColor), match.range.first, match.range.last + 1)
        }
    }

    private fun highlightCss(text: String, builder: AnnotatedString.Builder) {
        // Comments /* ... */
        val commentRegex = Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL)
        commentRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.commentColor), match.range.first, match.range.last + 1)
        }

        // Properties and attributes inside selectors
        val propertyRegex = Regex("[a-zA-Z0-9-]+(?=\\s*:)")
        propertyRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.keywordColor), match.range.first, match.range.last + 1)
        }

        // Color values
        val colorRegex = Regex("#[a-fA-F0-9]{3,8}")
        colorRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.stringColor), match.range.first, match.range.last + 1)
        }
    }

    private fun highlightJavaScript(text: String, builder: AnnotatedString.Builder) {
        // Comments // and /* */
        val slCommentRegex = Regex("//.*")
        slCommentRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.commentColor), match.range.first, match.range.last + 1)
        }

        val mlCommentRegex = Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL)
        mlCommentRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.commentColor), match.range.first, match.range.last + 1)
        }

        // JS keywords
        val keywords = listOf(
            "break", "case", "catch", "class", "const", "continue", "debugger", "default", "delete",
            "do", "else", "export", "extends", "finally", "for", "function", "if", "import", "in",
            "instanceof", "new", "return", "super", "switch", "this", "throw", "try", "typeof",
            "var", "void", "while", "with", "yield", "let", "static"
        )
        val keywordRegex = Regex("\\b(${keywords.joinToString("|")})\\b")
        keywordRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.keywordColor), match.range.first, match.range.last + 1)
        }

        // Strings
        val stringRegex = Regex("\"[^\"]*\"|'[^']*'|`[^`]*`")
        stringRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.stringColor), match.range.first, match.range.last + 1)
        }

        // Numbers
        val numberRegex = Regex("\\b\\d+(\\.\\d+)?\\b")
        numberRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.numberColor), match.range.first, match.range.last + 1)
        }

        // Functions
        val functionRegex = Regex("\\b[a-zA-Z_][a-zA-Z0-9_]*(?=\\s*\\()")
        functionRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.functionColor), match.range.first, match.range.last + 1)
        }
    }

    private fun highlightPython(text: String, builder: AnnotatedString.Builder) {
        // Line comments #
        val commentRegex = Regex("#.*")
        commentRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.commentColor), match.range.first, match.range.last + 1)
        }

        // Python keywords
        val keywords = listOf(
            "False", "None", "True", "and", "as", "assert", "async", "await", "break", "class",
            "continue", "def", "del", "elif", "else", "except", "finally", "for", "from", "global",
            "if", "import", "in", "is", "lambda", "nonlocal", "not", "or", "pass", "raise", "return",
            "try", "while", "with", "yield"
        )
        val keywordRegex = Regex("\\b(${keywords.joinToString("|")})\\b")
        keywordRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.keywordColor), match.range.first, match.range.last + 1)
        }

        // Strings
        val stringRegex = Regex("\"[^\"]*\"|'[^']*'")
        stringRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.stringColor), match.range.first, match.range.last + 1)
        }

        // Numbers
        val numberRegex = Regex("\\b\\d+(\\.\\d+)?\\b")
        numberRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.numberColor), match.range.first, match.range.last + 1)
        }

        // Functions/methods
        val functionRegex = Regex("\\b[a-zA-Z_][a-zA-Z0-9_]*(?=\\s*\\()")
        functionRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.functionColor), match.range.first, match.range.last + 1)
        }
    }

    private fun highlightKotlin(text: String, builder: AnnotatedString.Builder) {
        // Line and block comments
        val slCommentRegex = Regex("//.*")
        slCommentRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.commentColor), match.range.first, match.range.last + 1)
        }

        val mlCommentRegex = Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL)
        mlCommentRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.commentColor), match.range.first, match.range.last + 1)
        }

        // Keywords
        val keywords = listOf(
            "as", "as?", "break", "class", "continue", "do", "else", "false", "for", "fun", "if",
            "in", "is", "!is", "null", "object", "package", "return", "super", "this", "throw",
            "true", "try", "typealias", "val", "var", "when", "while", "import", "interface", "private",
            "public", "internal", "protected"
        )
        val keywordRegex = Regex("\\b(${keywords.joinToString("|")})\\b")
        keywordRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.keywordColor), match.range.first, match.range.last + 1)
        }

        // Strings
        val stringRegex = Regex("\"[^\"]*\"")
        stringRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.stringColor), match.range.first, match.range.last + 1)
        }

        // Numbers
        val numberRegex = Regex("\\b\\d+(\\.\\d+)?\\b")
        numberRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.numberColor), match.range.first, match.range.last + 1)
        }

        // Functions
        val functionRegex = Regex("\\b[a-zA-Z_][a-zA-Z0-9_]*(?=\\s*\\()")
        functionRegex.findAll(text).forEach { match ->
            builder.addStyle(SpanStyle(color = theme.functionColor), match.range.first, match.range.last + 1)
        }
    }
}
