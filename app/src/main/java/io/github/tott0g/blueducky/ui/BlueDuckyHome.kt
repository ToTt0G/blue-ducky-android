package io.github.tott0g.blueducky.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.tott0g.blueducky.KeyboardLayout
import io.github.tott0g.blueducky.PayloadParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/* ----------------------------------------------------------------------------
 * Entry — the contract's BlueDuckyApp delegates here, wrapped in the dark theme.
 * -------------------------------------------------------------------------- */

private enum class Sheet { NONE, DEVICES, OPTIONS, TEMPLATES }

@Composable
fun BlueDuckyHome(state: BlueDuckyUiState, actions: BlueDuckyActions) {
    var sheet by rememberSaveable { mutableStateOf(Sheet.NONE) }
    val view = LocalView.current
    DisposableEffect(state.playbackStatus) {
        view.keepScreenOn = state.playbackStatus == PlaybackStatus.RUNNING
        onDispose { view.keepScreenOn = false }
    }

    Surface(Modifier.fillMaxSize(), color = Duck.Ink) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                .padding(horizontal = 18.dp)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(Modifier.size(6.dp))
            Header(onStar = actions::onOpenGitHub, onOptions = { sheet = Sheet.OPTIONS })
            ConnectionCard(state = state, actions = actions, onDevices = { sheet = Sheet.DEVICES })
            EditorCard(
                state = state,
                actions = actions,
                onTemplates = { sheet = Sheet.TEMPLATES },
            )
            TransportBar(state = state, actions = actions)
        }
    }

    when (sheet) {
        Sheet.DEVICES -> DevicePickerSheet(state, actions) { sheet = Sheet.NONE }
        Sheet.OPTIONS -> OptionsSheet(state, actions) { sheet = Sheet.NONE }
        Sheet.TEMPLATES -> LibrarySheet(state, actions, onPick = { actions.onScriptTextChange(it); sheet = Sheet.NONE }) { sheet = Sheet.NONE }
        Sheet.NONE -> Unit
    }
}

/* ----------------------------------------------------------------------------
 * Header
 * -------------------------------------------------------------------------- */

@Composable
private fun Header(onStar: () -> Unit, onOptions: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .size(38.dp)
                .background(Duck.Surface, RoundedCornerShape(11.dp))
                .border(1.dp, Duck.Line, RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
        ) { DuckMark(Modifier.size(30.dp)) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("BlueDucky", color = Duck.Text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.2.sp)
            Text("Wireless keyboard", color = Duck.Faint, fontSize = 12.sp)
        }
        GhostIcon(onClick = onOptions) {
            Icon(Icons.Default.Settings, contentDescription = "Options", tint = Duck.Muted, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(8.dp))
        StarButton(onStar)
    }
}

@Composable
private fun StarButton(onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, Duck.Line, RoundedCornerShape(10.dp))
            .clickableTap(onClick)
            .semantics { contentDescription = "Star BlueDucky on GitHub" }
            .padding(horizontal = 10.dp, vertical = 7.dp),
    ) {
        Icon(Icons.Default.Star, contentDescription = null, tint = Duck.Amber, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text("Star", color = Duck.Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

/* ----------------------------------------------------------------------------
 * Connection
 * -------------------------------------------------------------------------- */

private data class StatusLook(val label: String, val dot: Color, val step: Int, val action: String)

private fun look(s: ConnectionStatus): StatusLook = when (s) {
    ConnectionStatus.IDLE -> StatusLook("Idle", Duck.Faint, 0, "Enable keyboard")
    ConnectionStatus.REGISTERED -> StatusLook("Keyboard ready", Duck.Blue, 1, "Select host device")
    ConnectionStatus.CONNECTING -> StatusLook("Connecting", Duck.Blue, 1, "Cancel")
    ConnectionStatus.CONNECTED -> StatusLook("Connected", Duck.Green, 2, "Change device")
    ConnectionStatus.DISCONNECTED -> StatusLook("Disconnected", Duck.Amber, 1, "Select host device")
    ConnectionStatus.ERROR -> StatusLook("Error", Duck.Red, 0, "Try again")
}

@Composable
private fun ConnectionCard(state: BlueDuckyUiState, actions: BlueDuckyActions, onDevices: () -> Unit) {
    val l = look(state.connectionStatus)
    val lastHost = state.lastHostName
    val label = if (state.connectionStatus == ConnectionStatus.DISCONNECTED && lastHost != null) {
        "Reconnect"
    } else {
        l.action
    }
    val primaryAction: () -> Unit = when (state.connectionStatus) {
        ConnectionStatus.IDLE, ConnectionStatus.ERROR -> actions::onRegisterClick
        ConnectionStatus.CONNECTING -> actions::onDisconnect
        ConnectionStatus.DISCONNECTED -> if (lastHost != null) actions::onReconnect else onDevices
        ConnectionStatus.REGISTERED, ConnectionStatus.CONNECTED -> onDevices
    }
    DuckCard {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(Modifier.size(9.dp).background(l.dot, CircleShape))
            Spacer(Modifier.width(9.dp))
            Text(l.label, color = Duck.Text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            StepCue(active = l.step)
        }
        Spacer(Modifier.size(6.dp))
        Text(
            state.statusMessage.ifBlank { "Register the keyboard, pick a host, then run your script." },
            color = Duck.Muted,
            fontSize = 12.5.sp,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        Spacer(Modifier.size(14.dp))
        PrimaryButton(text = label, onClick = primaryAction)
        when {
            state.connectionStatus == ConnectionStatus.CONNECTED -> QuietLink("Disconnect", actions::onDisconnect)
            state.connectionStatus == ConnectionStatus.DISCONNECTED && lastHost != null ->
                QuietLink("Choose another device", onDevices)
        }
    }
}

@Composable
private fun QuietLink(text: String, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
        Text(
            text,
            color = Duck.Muted,
            fontSize = 12.sp,
            modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickableTap(onClick).padding(horizontal = 12.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun StepCue(active: Int) {
    val steps = listOf("Register", "Connect", "Run")
    val activeIndex = active.coerceIn(0, steps.lastIndex)
    val description = "Setup progress: " + steps.mapIndexed { index, name ->
        if (index <= activeIndex) "$name done" else name
    }.joinToString(", ")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clearAndSetSemantics { contentDescription = description },
    ) {
        steps.forEachIndexed { i, _ ->
            val on = i <= active
            Box(
                Modifier.size(18.dp).background(if (on) Duck.BlueDim else Color.Transparent, CircleShape)
                    .border(1.dp, if (on) Duck.Blue else Duck.Line, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("${i + 1}", color = if (on) Duck.Blue else Duck.Faint, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            }
            if (i < steps.lastIndex) Box(Modifier.width(10.dp).padding(horizontal = 2.dp).background(Duck.Line).heightIn(1.dp, 1.dp))
        }
    }
}

/* ----------------------------------------------------------------------------
 * Editor
 * -------------------------------------------------------------------------- */

@Composable
private fun EditorCard(state: BlueDuckyUiState, actions: BlueDuckyActions, onTemplates: () -> Unit) {
    DuckCard(pad = 0.dp) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 10.dp, top = 12.dp, bottom = 6.dp),
        ) {
            Text("SCRIPT", color = Duck.Faint, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
            Spacer(Modifier.weight(1f))
            ToolIcon(DuckIcons.FolderOpen, "Load file") { actions.onLoadFile() }
            ToolIcon(DuckIcons.Save, "Save file") { actions.onSaveFile() }
            ToolIcon(Icons.Default.Edit, "Convert plain text") { actions.onScriptTextChange(PayloadParser.rawTextToDuckyScript(state.scriptText)) }
            ToolIcon(Icons.Default.Delete, "Clear script") { actions.onScriptTextChange("") }
            ToolIcon(DuckIcons.List, "Library", tint = Duck.Blue) { onTemplates() }
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
            Box(
                Modifier.fillMaxWidth()
                    .background(Duck.Ink, RoundedCornerShape(10.dp))
                    .border(1.dp, Duck.Line, RoundedCornerShape(10.dp))
                    .padding(14.dp),
            ) {
                if (state.scriptText.isEmpty()) {
                    Text("STRING Hello, world\nENTER", color = Duck.Faint, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                }
                BasicTextField(
                    value = state.scriptText,
                    onValueChange = actions::onScriptTextChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 148.dp)
                        .semantics { contentDescription = "Script editor" },
                    textStyle = TextStyle(color = Duck.Text, fontSize = 13.sp, fontFamily = FontFamily.Monospace, lineHeight = 20.sp),
                    cursorBrush = SolidColor(Duck.Blue),
                    visualTransformation = remember { ScriptHighlightTransformation() },
                )
            }
        }
        val lines = scriptLineCount(state.scriptText)
        val layout = if (state.layout == LayoutOption.SWEDISH) KeyboardLayout.SWEDISH else KeyboardLayout.US
        val issues by produceState<List<PayloadParser.ScriptIssue>>(
            initialValue = emptyList(),
            key1 = state.scriptText,
            key2 = state.layout,
        ) {
            delay(120)
            value = withContext(Dispatchers.Default) {
                PayloadParser.validate(state.scriptText, layout)
            }
        }
        val lineLabel = if (lines == 1) "1 line" else "$lines lines"
        val charLabel = if (state.scriptText.length == 1) "1 char" else "${state.scriptText.length} chars"
        Text(
            "$lineLabel · $charLabel",
            color = Duck.Faint,
            fontSize = 11.sp,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = if (issues.isEmpty()) 12.dp else 4.dp),
        )
        if (issues.isNotEmpty()) {
            val first = issues.first()
            val suffix = if (issues.size > 1) " · +${issues.size - 1} more" else ""
            Text(
                "Line ${first.line}: ${first.message}$suffix",
                color = Duck.Red,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            )
        }
    }
}

/** Wrap each plain line as a script command; prose is preserved as STRING text. */
/* Conversion lives in PayloadParser.rawTextToDuckyScript so the UI and tests share one implementation. */

/* ----------------------------------------------------------------------------
 * Transport (execute / pause / stop)
 * -------------------------------------------------------------------------- */

@Composable
private fun TransportBar(state: BlueDuckyUiState, actions: BlueDuckyActions) {
    when (state.playbackStatus) {
        PlaybackStatus.IDLE -> {
            val canRun = state.connectionStatus == ConnectionStatus.CONNECTED && state.scriptText.isNotBlank()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExecuteButton(
                    label = "Run script",
                    glyph = { m, c -> PlayGlyph(c, m) },
                    onClick = actions::onExecute,
                    enabled = canRun,
                )
                if (!canRun) {
                    Text(
                        if (state.connectionStatus != ConnectionStatus.CONNECTED) {
                            "Connect a host device to run your script."
                        } else {
                            "Add a command to run."
                        },
                        color = Duck.Faint,
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        PlaybackStatus.RUNNING -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().heightIn(min = 2.dp, max = 2.dp),
                color = Duck.Amber,
                trackColor = Duck.Line,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Box(Modifier.weight(1f)) {
                    ExecuteButton(
                        label = "Pause",
                        glyph = { m, c -> PauseGlyph(c, m) },
                        onClick = actions::onPause,
                    )
                }
                StopButton(actions::onStop)
            }
        }
        PlaybackStatus.PAUSED -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Box(Modifier.weight(1f)) {
                ExecuteButton(
                    label = "Resume",
                    glyph = { m, c -> PlayGlyph(c, m) },
                    onClick = actions::onExecute,
                )
            }
            StopButton(actions::onStop)
        }
    }
}

@Composable
private fun ExecuteButton(
    label: String,
    glyph: @Composable (Modifier, Color) -> Unit,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val bg = if (enabled) Duck.Amber else Duck.SurfaceHi
    val fg = if (enabled) Duck.Ink else Duck.Faint
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .then(
                if (enabled) {
                    Modifier.clickableTap(onClick)
                } else {
                    Modifier.semantics { disabled() }
                }
            )
            .padding(vertical = 15.dp),
    ) {
        glyph(Modifier.size(16.dp), fg)
        Spacer(Modifier.width(10.dp))
        Text(label, color = fg, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StopButton(onClick: () -> Unit) {
    Box(
        Modifier
            .size(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, Duck.Line, RoundedCornerShape(14.dp))
            .clickableTap(onClick)
            .semantics { contentDescription = "Stop script" },
        contentAlignment = Alignment.Center,
    ) { StopGlyph(Duck.Red, Modifier.size(16.dp)) }
}

/* ----------------------------------------------------------------------------
 * Shared building blocks (also used by the sheets)
 * -------------------------------------------------------------------------- */

@Composable
fun DuckCard(pad: androidx.compose.ui.unit.Dp = 16.dp, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Duck.Surface)
            .border(1.dp, Duck.Line, RoundedCornerShape(16.dp))
            .padding(pad),
        content = content,
    )
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    val bg = if (enabled) Duck.Blue else Duck.SurfaceHi
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .then(
                if (enabled) {
                    Modifier.clickableTap(onClick)
                } else {
                    Modifier.semantics { disabled() }
                }
            )
            .padding(vertical = 13.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = if (enabled) Duck.Ink else Duck.Faint, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ToolIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, tint: Color = Duck.Muted, onClick: () -> Unit) {
    GhostIcon(onClick) { Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp)) }
}

@Composable
fun GhostIcon(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).clickableTap(onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}
