package io.github.tott0g.blueducky.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ----------------------------------------------------------------------------
 * Shared sheet chrome
 * -------------------------------------------------------------------------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DuckSheet(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Duck.Surface,
        contentColor = Duck.Text,
        dragHandle = { Box(Modifier.padding(top = 12.dp)) { Box(Modifier.size(width = 34.dp, height = 4.dp).clip(CircleShape).background(Duck.Line)) } },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 32.dp, top = 4.dp)
        ) { content() }
    }
}

@Composable
private fun SheetTitle(text: String, trailing: @Composable (() -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        Text(text, color = Duck.Text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.weight(1f))
        trailing?.invoke()
    }
}

/* ----------------------------------------------------------------------------
 * Device picker
 * -------------------------------------------------------------------------- */

@Composable
fun DevicePickerSheet(state: BlueDuckyUiState, actions: BlueDuckyActions, onDismiss: () -> Unit) {
    fun close() {
        actions.onStopScan()
        onDismiss()
    }
    DuckSheet(onDismiss = { close() }) {
        SheetTitle("Target device") {
            Box(
                Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, Duck.Line, RoundedCornerShape(10.dp))
                    .clickableTap {
                        if (state.isScanning) actions.onStopScan() else actions.onStartScan()
                    }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = null,
                        tint = if (state.isScanning) Duck.Blue else Duck.Muted,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (state.isScanning) "Stop scan" else "Scan",
                        color = if (state.isScanning) Duck.Blue else Duck.Muted,
                        fontSize = 12.sp,
                    )
                }
            }
        }

        if (state.pairedDevices.isNotEmpty()) {
            GroupLabel("PAIRED")
            state.pairedDevices.forEach { device ->
                DeviceRow(device, onClick = {
                    actions.onDeviceSelected(device)
                    close()
                })
            }
            Spacer(Modifier.size(16.dp))
        }

        GroupLabel("NEARBY")
        if (state.scannedDevices.isEmpty()) {
            Text(
                if (state.isScanning) "Looking for devices…" else "No devices found. Tap Scan to search.",
                color = Duck.Faint, fontSize = 13.sp, modifier = Modifier.padding(vertical = 10.dp),
            )
        } else {
            state.scannedDevices.forEach { device ->
                DeviceRow(device, onClick = {
                    if (device.bonded) actions.onDeviceSelected(device) else actions.onPairDevice(device)
                    close()
                })
            }
        }
    }
}

@Composable
private fun GroupLabel(text: String) {
    Text(text, color = Duck.Faint, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp, modifier = Modifier.padding(bottom = 6.dp))
}

@Composable
private fun DeviceRow(device: DeviceItem, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
            .clip(RoundedCornerShape(12.dp)).background(Duck.SurfaceHi).clickableTap(onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Box(Modifier.size(8.dp).background(if (device.bonded) Duck.Green else Duck.Faint, CircleShape))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(device.name.ifBlank { "Unknown device" }, color = Duck.Text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(device.address, color = Duck.Faint, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        }
        TextPill(if (device.bonded) "Connect" else "Pair", primary = device.bonded)
    }
}

@Composable
private fun TextPill(text: String, primary: Boolean) {
    Box(
        Modifier.clip(RoundedCornerShape(9.dp))
            .background(if (primary) Duck.BlueDim else Color.Transparent)
            .border(1.dp, if (primary) Duck.Blue else Duck.Line, RoundedCornerShape(9.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(text, color = if (primary) Duck.Blue else Duck.Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

/* ----------------------------------------------------------------------------
 * Options
 * -------------------------------------------------------------------------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionsSheet(state: BlueDuckyUiState, actions: BlueDuckyActions, onDismiss: () -> Unit) {
    DuckSheet(onDismiss = onDismiss) {
        SheetTitle("Options")

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Typing speed", color = Duck.Text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            Text("${state.interKeyDelayMs} ms / key", color = Duck.Muted, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
        }
        Slider(
            value = state.interKeyDelayMs.toFloat().coerceIn(0f, 250f),
            onValueChange = { actions.onInterKeyDelayChange(it.toLong()) },
            valueRange = 0f..250f,
            colors = SliderDefaults.colors(thumbColor = Duck.Blue, activeTrackColor = Duck.Blue, inactiveTrackColor = Duck.Line),
        )
        Row(modifier = Modifier.fillMaxWidth()) {
            Text("Fast", color = Duck.Faint, fontSize = 11.sp)
            Spacer(Modifier.weight(1f))
            Text("Reliable", color = Duck.Faint, fontSize = 11.sp)
        }

        Spacer(Modifier.size(22.dp))
        Text("Keyboard layout", color = Duck.Text, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 10.dp))
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            val opts = LayoutOption.entries
            opts.forEachIndexed { i, opt ->
                SegmentedButton(
                    selected = state.layout == opt,
                    onClick = { actions.onLayoutChange(opt) },
                    shape = SegmentedButtonDefaults.itemShape(i, opts.size),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = Duck.BlueDim,
                        activeContentColor = Duck.Blue,
                        inactiveContainerColor = Color.Transparent,
                        inactiveContentColor = Duck.Muted,
                        activeBorderColor = Duck.Blue,
                        inactiveBorderColor = Duck.Line,
                    ),
                ) { Text(layoutLabel(opt)) }
            }
        }
    }
}

private fun layoutLabel(opt: LayoutOption): String = when (opt) {
    LayoutOption.SWEDISH -> "Swedish"
    LayoutOption.US -> "US English"
}

/* ----------------------------------------------------------------------------
 * Library: saved scripts, starter templates, quick reference
 * -------------------------------------------------------------------------- */

private data class Snippet(val title: String, val hint: String, val script: String)

private val SNIPPETS = listOf(
    Snippet("Hello world", "Type a line and press enter", "STRING Hello from BlueDucky\nENTER"),
    Snippet("Open Notepad", "Windows: open Run and type a note", "GUI r\nDELAY 300\nSTRINGLN notepad\nDELAY 500\nSTRINGLN Hello from BlueDucky!"),
    Snippet("Spotlight", "macOS: open Spotlight and launch Safari", "GUI SPACE\nDELAY 400\nSTRINGLN Safari"),
    Snippet("Terminal greeting", "Open Run, start cmd, echo a message", "GUI r\nDELAY 300\nSTRINGLN cmd\nDELAY 600\nSTRINGLN echo hello from BlueDucky"),
)

@Composable
fun LibrarySheet(
    state: BlueDuckyUiState,
    actions: BlueDuckyActions,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var showSaveDialog by rememberSaveable { mutableStateOf(false) }
    var newName by rememberSaveable { mutableStateOf("") }

    DuckSheet(onDismiss = onDismiss) {
        SheetTitle("Library")

        GroupLabel("SAVED SCRIPTS")
        if (state.savedScripts.isEmpty()) {
            Text(
                "No saved scripts yet. Save the current editor script for quick reuse.",
                color = Duck.Faint,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        } else {
            state.savedScripts.forEach { saved ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Duck.SurfaceHi)
                        .clickableTap { onPick(saved.script) }
                        .padding(start = 14.dp, top = 4.dp, bottom = 4.dp, end = 2.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            saved.name,
                            color = Duck.Text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val lineCount = scriptLineCount(saved.script)
                        Text(
                            if (lineCount == 1) "1 line" else "$lineCount lines",
                            color = Duck.Faint,
                            fontSize = 11.sp,
                        )
                    }
                    GhostIcon(onClick = { actions.onDeleteScript(saved.id) }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete ${saved.name}",
                            tint = Duck.Muted,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }
            }
        }
        val canSave = state.scriptText.isNotBlank()
        Box(
            Modifier.fillMaxWidth().padding(top = 8.dp)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, Duck.Line, RoundedCornerShape(12.dp))
                .then(
                    if (canSave) {
                        Modifier.clickableTap { newName = ""; showSaveDialog = true }
                    } else {
                        Modifier
                    }
                )
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "Save current script",
                color = if (canSave) Duck.Blue else Duck.Faint,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        Spacer(Modifier.size(20.dp))
        GroupLabel("STARTER TEMPLATES")
        SNIPPETS.forEach { s ->
            Column(
                Modifier.fillMaxWidth().padding(vertical = 5.dp)
                    .clip(RoundedCornerShape(12.dp)).background(Duck.SurfaceHi)
                    .clickableTap { onPick(s.script) }.padding(14.dp),
            ) {
                Text(s.title, color = Duck.Text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(s.hint, color = Duck.Faint, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
            }
        }

        Spacer(Modifier.size(20.dp))
        GroupLabel("QUICK REFERENCE")
        Text(
            "STRING / STRINGLN — type text / text + Enter\n" +
                "DELAY / DEFAULTDELAY / STRING_DELAY — timing in ms\n" +
                "REPEAT 3 — repeat last line · REPEAT 5 ENTER — repeat command\n" +
                "KEYCODE 0x04 — explicit HID code (0x0204 = Shift+A)\n" +
                "PAGE_UP · DOWN_ARROW · NUMPAD0 · CTRL-ALT DELETE — aliases & combos",
            color = Duck.Faint,
            fontSize = 11.5.sp,
            lineHeight = 18.sp,
        )
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = Duck.Surface,
            title = { Text("Save script", color = Duck.Text, fontWeight = FontWeight.SemiBold) },
            text = {
                Column {
                    Text(
                        "Give this script a name to reuse it from your library.",
                        color = Duck.Faint,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it.take(60) },
                        singleLine = true,
                        placeholder = { Text("e.g. Open Notepad", color = Duck.Faint) },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Duck.Blue,
                            unfocusedBorderColor = Duck.Line,
                            focusedTextColor = Duck.Text,
                            unfocusedTextColor = Duck.Text,
                            cursorColor = Duck.Blue,
                            focusedContainerColor = Duck.SurfaceHi,
                            unfocusedContainerColor = Duck.SurfaceHi,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        actions.onSaveScript(newName)
                        showSaveDialog = false
                    },
                    enabled = state.scriptText.isNotBlank(),
                ) {
                    Text("Save", color = Duck.Blue, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel", color = Duck.Muted)
                }
            },
        )
    }
}
