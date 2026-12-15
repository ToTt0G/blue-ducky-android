package com.example.blueducky.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

private val COMMANDS = setOf(
    "STRING", "STRINGLN", "DELAY", "DEFAULTDELAY", "DEFAULT_DELAY", "REM",
    "ENTER", "RETURN", "TAB", "SPACE", "ESC", "ESCAPE", "BACKSPACE", "DELETE",
    "GUI", "WINDOWS", "WIN", "META", "COMMAND", "CMD", "CTRL", "CONTROL",
    "SHIFT", "ALT", "OPTION", "RCTRL", "RSHIFT", "RALT", "RGUI"
)

private val NUMBER_REGEX = Regex("\\b\\d+\\b")

/**
 * Lightweight syntax colouring for the script editor. It preserves every character
 * and uses the identity offset mapping, so cursor and selection positions stay exact.
 */
class ScriptHighlightTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val source = text.text
        val styled = buildAnnotatedString {
            append(source)
            var lineStart = 0
            while (lineStart <= source.length) {
                val newline = source.indexOf('\n', lineStart)
                val lineEnd = if (newline == -1) source.length else newline
                val line = source.substring(lineStart, lineEnd)
                val trimmed = line.trimStart()
                val trimOffset = line.length - trimmed.length

                if (trimmed.startsWith("//") || trimmed.equals("REM", ignoreCase = true) ||
                    trimmed.startsWith("REM ", ignoreCase = true) || trimmed.startsWith("REM\t", ignoreCase = true)
                ) {
                    addStyle(
                        SpanStyle(color = Duck.Faint),
                        lineStart + trimOffset,
                        lineEnd
                    )
                } else if (trimmed.isNotEmpty()) {
                    val tokenEnd = trimmed.indexOfFirst { it.isWhitespace() }
                        .let { if (it == -1) trimmed.length else it }
                    val first = trimmed.substring(0, tokenEnd)
                    if (first.uppercase() in COMMANDS) {
                        addStyle(
                            SpanStyle(color = Duck.Blue, fontWeight = FontWeight.SemiBold),
                            lineStart + trimOffset,
                            lineStart + trimOffset + tokenEnd
                        )
                    }
                    // Highlight numeric delay values.
                    NUMBER_REGEX.findAll(line).forEach { match ->
                        addStyle(
                            SpanStyle(color = Duck.Amber),
                            lineStart + match.range.first,
                            lineStart + match.range.last + 1
                        )
                    }
                }

                if (newline == -1) break
                lineStart = newline + 1
            }
        }
        return TransformedText(styled, OffsetMapping.Identity)
    }
}
