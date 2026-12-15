package io.github.tott0g.blueducky.ui

import androidx.compose.runtime.Composable

data class DeviceItem(val name: String, val address: String, val bonded: Boolean)

data class SavedScript(val id: String, val name: String, val script: String)

enum class ConnectionStatus { IDLE, REGISTERED, CONNECTING, CONNECTED, DISCONNECTED, ERROR }

enum class PlaybackStatus { IDLE, RUNNING, PAUSED }

enum class LayoutOption { SWEDISH, US }

data class BlueDuckyUiState(
    val connectionStatus: ConnectionStatus,
    val statusMessage: String,
    val scriptText: String,
    val playbackStatus: PlaybackStatus,
    val isScanning: Boolean,
    val pairedDevices: List<DeviceItem>,
    val scannedDevices: List<DeviceItem>,
    val interKeyDelayMs: Long = 15L,
    val layout: LayoutOption = LayoutOption.SWEDISH,
    val lastHostName: String? = null,
    val savedScripts: List<SavedScript> = emptyList()
)

interface BlueDuckyActions {
    fun onScriptTextChange(text: String)
    fun onRegisterClick()
    fun onDeviceSelected(device: DeviceItem)
    fun onPairDevice(device: DeviceItem)
    fun onStartScan()
    fun onStopScan()
    fun onExecute()
    fun onPause()
    fun onStop()
    fun onDisconnect()
    fun onReconnect()
    fun onInterKeyDelayChange(ms: Long)
    fun onLayoutChange(layout: LayoutOption)
    fun onLoadFile()
    fun onSaveFile()
    fun onSaveScript(name: String)
    fun onDeleteScript(id: String)
    fun onOpenGitHub()
}

@Composable
fun BlueDuckyApp(state: BlueDuckyUiState, actions: BlueDuckyActions) {
    BlueDuckyTheme {
        BlueDuckyHome(state = state, actions = actions)
    }
}
