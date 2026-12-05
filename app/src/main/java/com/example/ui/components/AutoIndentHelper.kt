package com.example.ui.components

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

object AutoIndentHelper {

    fun applyAutoIndentIfNewline(
        oldValue: TextFieldValue,
        newValue: TextFieldValue
    ): TextFieldValue {
        val oldText = oldValue.text
        val newText = newValue.text

        // Detect single newline insertion at cursor
        if (newText.length != oldText.length + 1) return newValue
        val cursor = newValue.selection.start
        if (cursor <= 0 || cursor > newText.length || newText[cursor - 1] != '\n') return newValue

        val beforeNewline = newText.substring(0, cursor - 1)
        val lastLineStart = beforeNewline.lastIndexOf('\n').let { if (it == -1) 0 else it + 1 }
        val prevLine = beforeNewline.substring(lastLineStart)

        val baseIndent = prevLine.takeWhile { it == ' ' || it == '\t' }
        val trimmed = prevLine.trimEnd()
        val needsExtraIndent = trimmed.endsWith("{") ||
            trimmed.endsWith(":") ||
            trimmed.endsWith("(") ||
            trimmed.endsWith("[")

        val extra = if (needsExtraIndent) "    " else ""
        val indent = baseIndent + extra
        if (indent.isEmpty()) return newValue

        val updatedText = buildString(newText.length + indent.length) {
            append(newText, 0, cursor)
            append(indent)
            append(newText, cursor, newText.length)
        }
        val nextCursor = cursor + indent.length
        return newValue.copy(
            text = updatedText,
            selection = TextRange(nextCursor, nextCursor)
        )
    }

    fun insertSymbol(current: TextFieldValue, symbol: String): TextFieldValue {
        val insertText = if (symbol == "TAB") "    " else symbol
        val text = current.text
        val start = minOf(current.selection.start, current.selection.end).coerceIn(0, text.length)
        val end = maxOf(current.selection.start, current.selection.end).coerceIn(0, text.length)

        val updated = buildString(text.length + insertText.length) {
            append(text, 0, start)
            append(insertText)
            append(text, end, text.length)
        }
        val nextPos = start + insertText.length
        return current.copy(
            text = updated,
            selection = TextRange(nextPos, nextPos)
        )
    }
}
