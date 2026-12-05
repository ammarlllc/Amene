package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LanguageSpec
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun CodeEditorPanel(
    codeField: TextFieldValue,
    language: LanguageSpec,
    onCodeChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier
) {
    val verticalScroll = rememberScrollState()
    val horizontalScroll = rememberScrollState()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val visualTransformation = remember(language, isDark) {
        CodeSyntaxVisualTransformation(language, isDark)
    }

    val linesCount = remember(codeField.text) {
        maxOf(1, codeField.text.count { it == '\n' } + 1)
    }

    val activeLine = remember(codeField.text, codeField.selection) {
        val cursor = codeField.selection.start.coerceIn(0, codeField.text.length)
        codeField.text.substring(0, cursor).count { it == '\n' } + 1
    }

    val editorTextStyle = TextStyle(
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 13.5.sp,
        lineHeight = 21.sp,
        color = MaterialTheme.colorScheme.onSurface
    )

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .verticalScroll(verticalScroll)
    ) {
        // Line numbers gutter
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 12.dp)
                .widthIn(min = 34.dp),
            horizontalAlignment = Alignment.End
        ) {
            for (lineNum in 1..linesCount) {
                val isCurrent = lineNum == activeLine
                Text(
                    text = lineNum.toString(),
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 21.sp,
                        color = if (isCurrent) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        },
                        textAlign = TextAlign.End
                    )
                )
            }
        }

        VerticalDivider(
            modifier = Modifier.fillMaxHeight(),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )

        // Code input area with horizontal scroll so line numbers stay 1:1 aligned
        Box(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(horizontalScroll)
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            if (codeField.text.isEmpty()) {
                Text(
                    text = "// Write ${language.displayName} code here...",
                    style = editorTextStyle.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                )
            }
            BasicTextField(
                value = codeField,
                onValueChange = onCodeChange,
                textStyle = editorTextStyle,
                visualTransformation = visualTransformation,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(min = 320.dp)
                    .testTag("code_editor_input")
            )
        }
    }
}
