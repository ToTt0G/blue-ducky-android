package io.github.tott0g.blueducky

import android.app.Application
import android.bluetooth.BluetoothDevice
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.tott0g.blueducky.ui.SavedScript
import java.io.File
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicInteger

/**
 * ViewModel that owns the [BluetoothHidManager] instance and all UI state,
 * surviving configuration changes (screen rotation, etc.).
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {

    val hidManager = BluetoothHidManager(application)

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val libraryFile = File(application.filesDir, "scripts_library.json")

    // Script text in the editor (persisted with a short debounce)
    private val _scriptText = MutableStateFlow(
        prefs.getString(KEY_SCRIPT, DEFAULT_SCRIPT) ?: DEFAULT_SCRIPT
    )
    val scriptText: StateFlow<String> = _scriptText.asStateFlow()

    enum class PlaybackState { IDLE, RUNNING, PAUSED }
    private val _playbackState = MutableStateFlow(PlaybackState.IDLE)
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _interKeyDelayMs = MutableStateFlow(
        prefs.getLong(KEY_DELAY, DEFAULT_DELAY_MS).coerceIn(MIN_DELAY_MS, MAX_DELAY_MS)
    )
    val interKeyDelayMs: StateFlow<Long> = _interKeyDelayMs.asStateFlow()

    private val _keyboardLayout = MutableStateFlow(
        KeyboardLayout.fromName(prefs.getString(KEY_LAYOUT, KeyboardLayout.SWEDISH.name))
    )
    val keyboardLayout: StateFlow<KeyboardLayout> = _keyboardLayout.asStateFlow()

    private val _savedScripts = MutableStateFlow(loadSavedScripts())
    val savedScripts: StateFlow<List<SavedScript>> = _savedScripts.asStateFlow()

    private var executionJob: Job? = null
    private var saveScriptJob: Job? = null
    private val runGeneration = AtomicInteger(0)
    private val stateLock = Any()
    private val reportLock = Any()
    private var resumeGate: CompletableDeferred<Unit>? = null

    // Delegate status/connection state from the manager
    val connectionState = hidManager.connectionState
    val statusMessage   = hidManager.statusMessage
    val scannedDevices: StateFlow<Set<BluetoothDevice>> = hidManager.scannedDevices
    val isScanning: StateFlow<Boolean> = hidManager.isScanning
    val lastHostName: StateFlow<String?> = hidManager.lastHostName

    init {
        // If the host link drops while a script is paused or running, leave the
        // playback controls instead of staying stuck on "Paused".
        viewModelScope.launch {
            hidManager.connectionState.collect { state ->
                if (state != HidConnectionState.CONNECTED && _playbackState.value != PlaybackState.IDLE) {
                    cancelExecutionInternal()
                    synchronized(reportLock) { hidManager.releaseAllKeys() }
                    val currentStatus = hidManager.statusMessage.value
                    if (currentStatus.startsWith("Executing") || currentStatus.startsWith("Resuming") ||
                        currentStatus.startsWith("Execution paused")
                    ) {
                        hidManager.setStatusMessage("Connection lost — execution stopped.")
                    }
                }
            }
        }
    }

    fun onScriptTextChange(text: String) {
        _scriptText.value = text
        saveScriptJob?.cancel()
        saveScriptJob = viewModelScope.launch {
            delay(SAVE_DEBOUNCE_MS)
            prefs.edit().putString(KEY_SCRIPT, text).apply()
        }
    }

    fun setInterKeyDelay(ms: Long) {
        val clamped = ms.coerceIn(MIN_DELAY_MS, MAX_DELAY_MS)
        _interKeyDelayMs.value = clamped
        prefs.edit().putLong(KEY_DELAY, clamped).apply()
    }

    fun setKeyboardLayout(layout: KeyboardLayout) {
        _keyboardLayout.value = layout
        prefs.edit().putString(KEY_LAYOUT, layout.name).apply()
    }

    fun saveScript(name: String) {
        val script = _scriptText.value
        if (script.isBlank()) return
        val trimmed = name.trim().ifBlank { "Untitled" }
        val entry = SavedScript(
            id = UUID.randomUUID().toString(),
            name = trimmed.take(60),
            script = script
        )
        _savedScripts.value = (listOf(entry) + _savedScripts.value).take(MAX_SAVED_SCRIPTS)
        persistSavedScripts()
    }

    fun deleteScript(id: String) {
        val updated = _savedScripts.value.filterNot { it.id == id }
        if (updated.size != _savedScripts.value.size) {
            _savedScripts.value = updated
            persistSavedScripts()
        }
    }

    private fun loadSavedScripts(): List<SavedScript> {
        val raw = try {
            if (libraryFile.exists()) libraryFile.readText() else prefs.getString(KEY_SAVED_SCRIPTS, null)
        } catch (_: Exception) {
            null
        } ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    if (size >= MAX_SAVED_SCRIPTS) break
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val name = obj.optString("name")
                    val script = obj.optString("script")
                    if (id.isNotBlank() && script.isNotBlank()) {
                        add(SavedScript(id, name.ifBlank { "Untitled" }, script))
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun persistSavedScripts() {
        val snapshot = _savedScripts.value
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val array = JSONArray()
                for (item in snapshot) {
                    array.put(
                        JSONObject()
                            .put("id", item.id)
                            .put("name", item.name)
                            .put("script", item.script)
                    )
                }
                libraryFile.writeText(array.toString())
            } catch (_: Exception) {
                // Library persistence is best-effort; the in-memory list stays usable.
            }
        }
    }

    fun registerHid() {
        hidManager.register()
    }

    fun connectToDevice(device: BluetoothDevice) {
        hidManager.connectToDevice(device)
    }

    fun pairDevice(device: BluetoothDevice) {
        hidManager.pairDevice(device)
    }

    fun disconnect() {
        if (_playbackState.value != PlaybackState.IDLE) {
            cancelExecutionInternal()
        }
        synchronized(reportLock) { hidManager.disconnect() }
    }

    fun reconnect() {
        if (_playbackState.value != PlaybackState.IDLE) {
            cancelExecutionInternal()
        }
        synchronized(reportLock) { hidManager.reconnect() }
    }

    fun getPairedDevices(): List<BluetoothDevice> =
        hidManager.getPairedDevices().toList()

    fun startDiscovery() {
        hidManager.startDiscovery()
    }

    fun stopDiscovery() {
        hidManager.stopDiscovery()
    }

    /**
     * Starts executing the current script, or resumes a paused execution.
     */
    fun executePayload() {
        val state = _playbackState.value
        if (state == PlaybackState.RUNNING) return
        if (state == PlaybackState.PAUSED) {
            synchronized(stateLock) {
                if (_playbackState.value == PlaybackState.PAUSED) {
                    _playbackState.value = PlaybackState.RUNNING
                    resumeGate?.complete(Unit)
                    resumeGate = null
                }
            }
            hidManager.setStatusMessage("Resuming payload…")
            return
        }

        if (!hidManager.isConnected) {
            hidManager.setStatusMessage("Connect to a host device before executing.")
            return
        }

        val script = _scriptText.value
        if (script.isBlank()) {
            hidManager.setStatusMessage("Script is empty. Add some commands first.")
            return
        }
        val layout = _keyboardLayout.value

        // Invalidate any previous job before creating the new one. Actions, index
        // and generation stay local so a canceled job can never type into a new run.
        val jobGen = runGeneration.incrementAndGet()
        synchronized(stateLock) {
            _playbackState.value = PlaybackState.RUNNING
            resumeGate = null
        }
        hidManager.setStatusMessage("Executing payload…")

        executionJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                // Parsing large scripts off the main thread keeps the UI responsive.
                val actions = PayloadParser.parse(script, layout)
                if (actions.isEmpty()) {
                    finishWithMessage("Nothing to execute — no supported commands found.", jobGen)
                    return@launch
                }
                var index = 0
                while (index < actions.size) {
                    if (runGeneration.get() != jobGen) return@launch
                    awaitResume()
                    if (runGeneration.get() != jobGen) return@launch
                    if (!hidManager.isConnected) {
                        finishWithMessage("Host disconnected — execution cancelled.", jobGen)
                        return@launch
                    }

                    val action = actions[index]
                    when (action) {
                        is PayloadParser.Action.KeyPress -> {
                            if (runGeneration.get() != jobGen) return@launch
                            val delayMs = _interKeyDelayMs.value
                            val reports = PayloadParser.toHidReports(action)
                            val keyDownSent = sendReportWithRetry(reports[0], jobGen)
                            if (!keyDownSent) {
                                if (runGeneration.get() != jobGen) return@launch
                                finishWithMessage(
                                    if (hidManager.isConnected) {
                                        "Could not send keystroke — try again."
                                    } else {
                                        "Host disconnected — execution cancelled."
                                    },
                                    jobGen
                                )
                                return@launch
                            }
                            // Hold the key long enough for the host to register it, capped
                            // well below host auto-repeat thresholds. interKeyDelayMs is
                            // applied only to the gap after key-up.
                            val holdMs = if (action.modifier != 0.toByte()) MODIFIER_HOLD_MS else KEY_HOLD_MS
                            delay(holdMs)
                            if (runGeneration.get() != jobGen) return@launch
                            val keyUpSent = sendReportWithRetry(reports[1], jobGen)
                            if (!keyUpSent) {
                                if (runGeneration.get() != jobGen) return@launch
                                finishWithMessage(
                                    if (hidManager.isConnected) {
                                        "Could not release key — try again."
                                    } else {
                                        "Connection lost while typing."
                                    },
                                    jobGen
                                )
                                return@launch
                            }
                            if (delayMs > 0) pauseAwareDelay(delayMs)
                        }

                        is PayloadParser.Action.Delay -> {
                            pauseAwareDelay(action.milliseconds)
                        }

                        is PayloadParser.Action.DefaultDelay -> {
                            // Default delays are already expanded by PayloadParser.
                        }
                    }
                    index++
                }

                if (runGeneration.get() == jobGen) {
                    synchronized(stateLock) {
                        if (runGeneration.get() == jobGen) {
                            _playbackState.value = PlaybackState.IDLE
                            resumeGate?.complete(Unit)
                            resumeGate = null
                        }
                    }
                    hidManager.setStatusMessage("Payload executed successfully.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (runGeneration.get() == jobGen) {
                    finishWithMessage("Execution error: ${e.message ?: "unknown error"}", jobGen)
                }
            } finally {
                // Never leave a modifier or key held on the host. Only the current
                // run may release keys, so an old canceled job cannot disturb a new run.
                withContext(NonCancellable) {
                    if (runGeneration.get() == jobGen) {
                        synchronized(reportLock) { hidManager.releaseAllKeys() }
                    }
                }
            }
        }
    }

    private suspend fun sendReportWithRetry(report: ByteArray, jobGen: Int, attempts: Int = 3): Boolean {
        repeat(attempts) { attempt ->
            val sent = synchronized(reportLock) {
                if (runGeneration.get() != jobGen) return false
                hidManager.sendSingleReport(report)
            }
            if (sent) return true
            if (!hidManager.isConnected) return false
            if (attempt < attempts - 1) delay(12L)
        }
        return false
    }

    private fun finishWithMessage(message: String, jobGen: Int) {
        if (runGeneration.get() != jobGen) return
        synchronized(stateLock) {
            if (runGeneration.get() == jobGen) {
                _playbackState.value = PlaybackState.IDLE
                resumeGate?.complete(Unit)
                resumeGate = null
            }
        }
        synchronized(reportLock) { hidManager.releaseAllKeys() }
        hidManager.setStatusMessage(message)
    }

    private suspend fun awaitResume() {
        while (true) {
            val gate = synchronized(stateLock) {
                if (_playbackState.value == PlaybackState.PAUSED) {
                    resumeGate ?: CompletableDeferred<Unit>().also { resumeGate = it }
                } else {
                    null
                }
            }
            if (gate == null) return
            gate.await()
        }
    }

    private suspend fun pauseAwareDelay(totalMs: Long) {
        var remaining = totalMs
        while (remaining > 0) {
            awaitResume()
            if (_playbackState.value == PlaybackState.IDLE) return
            val chunk = minOf(remaining, 25L)
            delay(chunk)
            remaining -= chunk
        }
    }

    fun pauseExecution() {
        synchronized(stateLock) {
            if (_playbackState.value != PlaybackState.RUNNING) return
            _playbackState.value = PlaybackState.PAUSED
            if (resumeGate == null) {
                resumeGate = CompletableDeferred()
            }
        }
        hidManager.setStatusMessage("Execution paused.")
    }

    fun stopExecution() {
        cancelExecutionInternal()
        synchronized(reportLock) { hidManager.releaseAllKeys() }
        hidManager.setStatusMessage("Execution stopped.")
    }

    private fun cancelExecutionInternal() {
        runGeneration.incrementAndGet()
        synchronized(stateLock) {
            _playbackState.value = PlaybackState.IDLE
            resumeGate?.complete(Unit)
            resumeGate = null
        }
        executionJob?.cancel()
        executionJob = null
    }

    override fun onCleared() {
        super.onCleared()
        cancelExecutionInternal()
        saveScriptJob?.cancel()
        prefs.edit().putString(KEY_SCRIPT, _scriptText.value).apply()
        hidManager.unregister()
    }

    companion object {
        private const val PREFS_NAME = "blueducky_prefs"
        private const val KEY_SCRIPT = "script"
        private const val KEY_DELAY = "inter_key_delay_ms"
        private const val KEY_LAYOUT = "keyboard_layout"
        private const val KEY_SAVED_SCRIPTS = "saved_scripts"
        private const val SAVE_DEBOUNCE_MS = 400L
        private const val MAX_SAVED_SCRIPTS = 50
        const val DEFAULT_DELAY_MS = 15L
        const val MIN_DELAY_MS = 0L
        const val MAX_DELAY_MS = 250L
        private const val KEY_HOLD_MS = 10L
        private const val MODIFIER_HOLD_MS = 20L
        private const val DEFAULT_SCRIPT =
            "REM Welcome to BlueDucky\n" +
            "DELAY 400\n" +
            "STRING Hello from BlueDucky!\n" +
            "ENTER\n"
    }
}
