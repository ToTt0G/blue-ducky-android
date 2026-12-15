package io.github.tott0g.blueducky

import android.Manifest
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import io.github.tott0g.blueducky.ui.BlueDuckyActions
import io.github.tott0g.blueducky.ui.BlueDuckyApp
import io.github.tott0g.blueducky.ui.BlueDuckyUiState
import io.github.tott0g.blueducky.ui.ConnectionStatus
import io.github.tott0g.blueducky.ui.DeviceItem
import io.github.tott0g.blueducky.ui.LayoutOption
import io.github.tott0g.blueducky.ui.PlaybackStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

private const val GITHUB_URL = "https://github.com/ToTt0G/blue-ducky-android"

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The Compose UI is always dark, so force light system-bar icons regardless
        // of the phone's system Light/Dark setting.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            BlueDuckyRoot(viewModel = viewModel)
        }
    }
}

@Composable
private fun BlueDuckyRoot(viewModel: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val connectionState by viewModel.connectionState.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val scriptText by viewModel.scriptText.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val scannedDevices by viewModel.scannedDevices.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val interKeyDelayMs by viewModel.interKeyDelayMs.collectAsState()
    val keyboardLayout by viewModel.keyboardLayout.collectAsState()
    val lastHostName by viewModel.lastHostName.collectAsState()
    val savedScripts by viewModel.savedScripts.collectAsState()

    fun registrationPermissions(): Array<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            arrayOf(Manifest.permission.BLUETOOTH, Manifest.permission.BLUETOOTH_ADMIN)
        }

    fun scanPermissions(): Array<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN
            )
        } else {
            arrayOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }

    var pendingPermissionAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val action = pendingPermissionAction
        pendingPermissionAction = null
        if (results.values.all { it }) {
            action?.invoke()
        } else {
            Toast.makeText(
                context,
                "Permission denied. Enable Bluetooth/Location permissions in Settings → Apps → BlueDucky → Permissions.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun missingPermissions(permissions: Array<String>): List<String> = permissions.filter {
        ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
    }

    fun runWithPermissions(permissions: Array<String>, action: () -> Unit) {
        val missing = missingPermissions(permissions)
        if (missing.isEmpty()) {
            action()
        } else {
            pendingPermissionAction = action
            permissionLauncher.launch(missing.toTypedArray())
        }
    }

    val latestScript by rememberUpdatedState(scriptText)
    val fileOpenLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val text = withContext(Dispatchers.IO) { readTextFile(context, uri) }
                    viewModel.onScriptTextChange(text)
                    Toast.makeText(context, "Script loaded.", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Failed to open file: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val fileSaveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        if (uri != null) {
            val textToSave = latestScript
            scope.launch {
                try {
                    withContext(Dispatchers.IO) { writeTextFile(context, uri, textToSave) }
                    Toast.makeText(context, "Script saved.", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Failed to save file: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // Register automatically on startup only when permissions are already granted.
    LaunchedEffect(Unit) {
        if (missingPermissions(registrationPermissions()).isEmpty() && connectionState == HidConnectionState.IDLE) {
            viewModel.registerHid()
        }
    }

    fun findDevice(item: DeviceItem): BluetoothDevice? {
        val candidates = buildList {
            addAll(viewModel.getPairedDevices())
            addAll(scannedDevices)
        }
        return candidates.firstOrNull { device ->
            try {
                device.address == item.address
            } catch (_: SecurityException) {
                false
            }
        }
    }

    // Refresh paired devices whenever the activity resumes (e.g. after changing
    // pairings in Android Bluetooth settings).
    val activity = context as? ComponentActivity
    var resumeTick by remember { mutableStateOf(0) }
    DisposableEffect(activity) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) resumeTick++
        }
        activity?.lifecycle?.addObserver(observer)
        onDispose { activity?.lifecycle?.removeObserver(observer) }
    }

    val pairedDevices = remember(connectionState, statusMessage, resumeTick) {
        viewModel.getPairedDevices()
    }
    val pairedItems = remember(pairedDevices, connectionState, statusMessage, resumeTick) {
        pairedDevices.map { it.toDeviceItem() }
            .filter { it.address.isNotBlank() }
            .distinctBy { it.address }
            .sortedBy { it.name.lowercase() }
    }
    val pairedAddresses = pairedItems.mapTo(HashSet()) { it.address }
    val nearbyItems = remember(scannedDevices, pairedAddresses) {
        scannedDevices.map { it.toDeviceItem() }
            .filter { it.address.isNotBlank() && it.address !in pairedAddresses }
            .distinctBy { it.address }
            .sortedBy { it.name.lowercase() }
    }

    val uiState = BlueDuckyUiState(
        connectionStatus = when (connectionState) {
            HidConnectionState.IDLE -> ConnectionStatus.IDLE
            HidConnectionState.REGISTERED -> ConnectionStatus.REGISTERED
            HidConnectionState.CONNECTING -> ConnectionStatus.CONNECTING
            HidConnectionState.CONNECTED -> ConnectionStatus.CONNECTED
            HidConnectionState.DISCONNECTED -> ConnectionStatus.DISCONNECTED
            HidConnectionState.ERROR -> ConnectionStatus.ERROR
        },
        statusMessage = statusMessage,
        scriptText = scriptText,
        playbackStatus = when (playbackState) {
            MainViewModel.PlaybackState.IDLE -> PlaybackStatus.IDLE
            MainViewModel.PlaybackState.RUNNING -> PlaybackStatus.RUNNING
            MainViewModel.PlaybackState.PAUSED -> PlaybackStatus.PAUSED
        },
        isScanning = isScanning,
        pairedDevices = pairedItems,
        scannedDevices = nearbyItems,
        interKeyDelayMs = interKeyDelayMs,
        layout = when (keyboardLayout) {
            KeyboardLayout.SWEDISH -> LayoutOption.SWEDISH
            KeyboardLayout.US -> LayoutOption.US
        },
        lastHostName = lastHostName,
        savedScripts = savedScripts
    )

    val actions = object : BlueDuckyActions {
        override fun onScriptTextChange(text: String) = viewModel.onScriptTextChange(text)

        override fun onRegisterClick() {
            runWithPermissions(registrationPermissions()) { viewModel.registerHid() }
        }

        override fun onDeviceSelected(device: DeviceItem) {
            val target = findDevice(device)
            if (target == null) {
                Toast.makeText(context, "Device not found. Scan again.", Toast.LENGTH_SHORT).show()
                return
            }
            runWithPermissions(registrationPermissions()) { viewModel.connectToDevice(target) }
        }

        override fun onPairDevice(device: DeviceItem) {
            val target = findDevice(device)
            if (target == null) {
                Toast.makeText(context, "Device not found. Scan again.", Toast.LENGTH_SHORT).show()
                return
            }
            runWithPermissions(registrationPermissions()) { viewModel.pairDevice(target) }
        }

        override fun onStartScan() {
            runWithPermissions(scanPermissions()) { viewModel.startDiscovery() }
        }

        override fun onStopScan() = viewModel.stopDiscovery()

        override fun onExecute() = viewModel.executePayload()

        override fun onPause() = viewModel.pauseExecution()

        override fun onStop() = viewModel.stopExecution()

        override fun onDisconnect() = viewModel.disconnect()

        override fun onReconnect() {
            runWithPermissions(registrationPermissions()) { viewModel.reconnect() }
        }

        override fun onInterKeyDelayChange(ms: Long) = viewModel.setInterKeyDelay(ms)

        override fun onLayoutChange(layout: LayoutOption) {
            viewModel.setKeyboardLayout(
                when (layout) {
                    LayoutOption.SWEDISH -> KeyboardLayout.SWEDISH
                    LayoutOption.US -> KeyboardLayout.US
                }
            )
        }

        override fun onLoadFile() {
            fileOpenLauncher.launch(arrayOf("text/*", "application/octet-stream"))
        }

        override fun onSaveFile() {
            fileSaveLauncher.launch("blueducky-script.txt")
        }

        override fun onSaveScript(name: String) = viewModel.saveScript(name)

        override fun onDeleteScript(id: String) = viewModel.deleteScript(id)

        override fun onOpenGitHub() {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL)))
            } catch (e: Exception) {
                Toast.makeText(context, "Could not open browser.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    BlueDuckyApp(state = uiState, actions = actions)
}

private fun BluetoothDevice.toDeviceItem(): DeviceItem {
    val address = try {
        address
    } catch (_: SecurityException) {
        ""
    }
    val name = try {
        name
    } catch (_: SecurityException) {
        null
    }
    val bonded = try {
        bondState == BluetoothDevice.BOND_BONDED
    } catch (_: SecurityException) {
        false
    }
    return DeviceItem(
        name = name?.takeIf { it.isNotBlank() } ?: address.ifBlank { "Unknown device" },
        address = address,
        bonded = bonded
    )
}

private const val MAX_SCRIPT_FILE_CHARS = 512 * 1024

private fun readTextFile(context: Context, uri: Uri): String {
    val input = context.contentResolver.openInputStream(uri) ?: throw IOException("Could not open file")
    return input.bufferedReader().use { reader ->
        val builder = StringBuilder()
        val buffer = CharArray(8192)
        var total = 0
        while (true) {
            val read = reader.read(buffer)
            if (read < 0) break
            total += read
            if (total > MAX_SCRIPT_FILE_CHARS) {
                throw IllegalArgumentException("File is too large (max 512 KB).")
            }
            builder.append(buffer, 0, read)
        }
        builder.toString()
    }
}

private fun writeTextFile(context: Context, uri: Uri, text: String) {
    val output = context.contentResolver.openOutputStream(uri) ?: throw IOException("Could not open file")
    output.bufferedWriter().use { writer -> writer.write(text) }
}
