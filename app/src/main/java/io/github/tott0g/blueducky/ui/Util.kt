package io.github.tott0g.blueducky.ui

import androidx.compose.foundation.clickable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role

/** Clickable button with proper role semantics for screen readers. */
fun Modifier.clickableTap(onClick: () -> Unit): Modifier =
    this.clickable(role = Role.Button, onClick = onClick)

/** User-facing line count that ignores a single trailing newline. */
fun scriptLineCount(text: String): Int {
    if (text.isEmpty()) return 0
    val trimmed = text.trimEnd('\n')
    return if (trimmed.isEmpty()) 1 else trimmed.count { it == '\n' } + 1
}
