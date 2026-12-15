package io.github.tott0g.blueducky.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

private val COMMANDS = setOf(
    "STRING", "STRINGLN", "STRING_DELAY", "DELAY", "DEFAULTDELAY", "DEFAULT_DELAY",
    "REM", "REM_BLOCK", "END_REM", "REPEAT", "KEYCODE", "INJECT",
    "ENTER", "RETURN", "TAB", "SPACE", "ESC", "ESCAPE", "BACKSPACE", "DELETE",
    "GUI", "WINDOWS", "WIN", "META", "COMMAND", "CMD", "CTRL", "CONTROL",
    "SHIFT", "ALT", "OPTION", "RCTRL", "RCONTROL", "RSHIFT", "RALT", "RGUI",
    "RWINDOWS", "RCOMMAND"
)

private val NUMERIC_COMMANDS = setOf(
    "DELAY", "DEFAULTDELAY", "DEFAULT_DELAY", "STRING_DELAY", "REPEAT", "KEYCODE", "INJECT"
)

private val MODIFIER_REGEX = Regex(
    "\\b(?:GUI|WINDOWS|WIN|META|COMMAND|CMD|CTRL|CONTROL|SHIFT|ALT|OPTION|" +
        "RCTRL|RCONTROL|RSHIFT|RALT|RGUI|RWINDOWS|RCOMMAND)\\b",
    RegexOption.IGNORE_CASE
)

private val NUMBER_REGEX = Regex("\\b(?:0[xX][0-9A-Fa-f]+|\\d+)\\b")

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
            var inRemBlock = false
            while (lineStart <= source.length) {
                val newline = source.indexOf('\n', lineStart)
                val lineEnd = if (newline == -1) source.length else newline
                val line = source.substring(lineStart, lineEnd)
                val trimmed = line.trimStart()
                val trimOffset = line.length - trimmed.length
                val trimmedEnd = trimmed.trimEnd()
                val upper = trimmedEnd.uppercase()

                if (inRemBlock) {
                    addStyle(SpanStyle(color = Duck.Faint), lineStart + trimOffset, lineEnd)
                    if (upper == "END_REM" || upper.startsWith("END_REM ")) inRemBlock = false
                } else if (upper == "REM_BLOCK" || upper.startsWith("REM_BLOCK ") ||
                    trimmedEnd.startsWith("//") || upper == "REM" || upper.startsWith("REM ") ||
                    upper.startsWith("REM\t")
                ) {
                    addStyle(SpanStyle(color = Duck.Faint), lineStart + trimOffset, lineEnd)
                    if (upper == "REM_BLOCK" || upper.startsWith("REM_BLOCK ")) inRemBlock = true
                } else if (trimmedEnd.isNotEmpty()) {
                    val tokenEnd = trimmedEnd.indexOfFirst { it.isWhitespace() }
                        .let { if (it == -1) trimmedEnd.length else it }
                    val first = trimmedEnd.substring(0, tokenEnd)
                    val firstUpper = first.uppercase()
                    if (firstUpper in COMMANDS) {
                        addStyle(
                            SpanStyle(color = Duck.Blue, fontWeight = FontWeight.SemiBold),
                            lineStart + trimOffset,
                            lineStart + trimOffset + tokenEnd
                        )
                    }
                    // Highlight modifiers in combos, including dashed forms.
                    MODIFIER_REGEX.findAll(line).forEach { match ->
                        addStyle(
                            SpanStyle(color = Duck.Blue, fontWeight = FontWeight.SemiBold),
                            lineStart + match.range.first,
                            lineStart + match.range.last + 1
                        )
                    }
                    // Highlight timing/hex arguments only on numeric commands (not inside STRING text).
                    if (firstUpper in NUMERIC_COMMANDS) {
                        NUMBER_REGEX.findAll(line, tokenEnd).forEach { match ->
                            addStyle(
                                SpanStyle(color = Duck.Amber),
                                lineStart + match.range.first,
                                lineStart + match.range.last + 1
                            )
                        }
                    }
                }

                if (newline == -1) break
                lineStart = newline + 1
            }
        }
        return TransformedText(styled, OffsetMapping.Identity)
    }
}
