package io.github.tott0g.blueducky

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "BtHidManager"

/** HID Report ID for the keyboard report. Must match the descriptor below. */
private const val KEYBOARD_REPORT_ID: Byte = 0x01

private const val PREFS_NAME = "blueducky_hid"
private const val KEY_LAST_HOST_ADDRESS = "last_host_address"
private const val KEY_LAST_HOST_NAME = "last_host_name"

private const val CONNECT_SWITCH_TIMEOUT_MS = 1500L

/**
 * Standard HID descriptor for a Boot-compatible Keyboard.
 * This is the minimal descriptor accepted by all major operating systems.
 */
private val HID_KEYBOARD_DESCRIPTOR = byteArrayOf(
    0x05.toByte(), 0x01.toByte(),  // Usage Page (Generic Desktop)
    0x09.toByte(), 0x06.toByte(),  // Usage (Keyboard)
    0xA1.toByte(), 0x01.toByte(),  // Collection (Application)
    0x85.toByte(), 0x01.toByte(),  //   Report ID (1)
    // --- Modifier Keys ---
    0x05.toByte(), 0x07.toByte(),  //   Usage Page (Key Codes)
    0x19.toByte(), 0xE0.toByte(),  //   Usage Minimum (224) = Left Control
    0x29.toByte(), 0xE7.toByte(),  //   Usage Maximum (231) = Right GUI
    0x15.toByte(), 0x00.toByte(),  //   Logical Minimum (0)
    0x25.toByte(), 0x01.toByte(),  //   Logical Maximum (1)
    0x75.toByte(), 0x01.toByte(),  //   Report Size (1)
    0x95.toByte(), 0x08.toByte(),  //   Report Count (8)
    0x81.toByte(), 0x02.toByte(),  //   Input (Data, Variable, Absolute) = 8 modifier bits
    // --- Reserved byte ---
    0x75.toByte(), 0x08.toByte(),  //   Report Size (8)
    0x95.toByte(), 0x01.toByte(),  //   Report Count (1)
    0x81.toByte(), 0x01.toByte(),  //   Input (Constant) = reserved byte
    // --- LEDs (Output Report) MUST HAVE THIS OR WINDOWS DROPS CONNECTION ---
    0x05.toByte(), 0x08.toByte(),  //   Usage Page (LEDs)
    0x19.toByte(), 0x01.toByte(),  //   Usage Minimum (1)
    0x29.toByte(), 0x05.toByte(),  //   Usage Maximum (5)
    0x75.toByte(), 0x01.toByte(),  //   Report Size (1)
    0x95.toByte(), 0x05.toByte(),  //   Report Count (5)
    0x91.toByte(), 0x02.toByte(),  //   Output (Data, Variable, Absolute)
    0x75.toByte(), 0x03.toByte(),  //   Report Size (3)
    0x95.toByte(), 0x01.toByte(),  //   Report Count (1)
    0x91.toByte(), 0x01.toByte(),  //   Output (Constant)
    // --- Key Array (6 simultaneous keys) ---
    0x05.toByte(), 0x07.toByte(),  //   Usage Page (Key Codes)
    0x19.toByte(), 0x00.toByte(),  //   Usage Minimum (0)
    0x29.toByte(), 0x73.toByte(),  //   Usage Maximum (115)
    0x15.toByte(), 0x00.toByte(),  //   Logical Minimum (0)
    0x25.toByte(), 0x73.toByte(),  //   Logical Maximum (115)
    0x75.toByte(), 0x08.toByte(),  //   Report Size (8)
    0x95.toByte(), 0x06.toByte(),  //   Report Count (6)
    0x81.toByte(), 0x00.toByte(),  //   Input (Data, Array, Absolute) = 6 key slots
    0xC0.toByte()                  // End Collection
)

/** Represents the connection state of the HID device profile. */
enum class HidConnectionState {
    IDLE,          // Profile not yet registered
    REGISTERED,    // Registered with the OS, waiting for a host to connect
    CONNECTING,    // A host connection is in progress
    CONNECTED,     // A host device is connected
    DISCONNECTED,  // Was connected, now disconnected
    ERROR
}

/**
 * Manages the lifecycle of the [BluetoothHidDevice] profile.
 *
 * Connection handling is deliberately guarded against the common Bluetooth HID
 * pitfalls: duplicate profile registration, stale callbacks from an old host,
 * switching hosts without waiting for the old connection to close, bonding
 * before connecting, and auto-connecting to unrelated bonded devices.
 */
@SuppressLint("MissingPermission")
class BluetoothHidManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val mainHandler = Handler(Looper.getMainLooper())

    private val bluetoothAdapter: BluetoothAdapter? =
        (appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter

    @Volatile private var hidDevice: BluetoothHidDevice? = null
    @Volatile private var connectedHost: BluetoothDevice? = null
    @Volatile private var connectingHost: BluetoothDevice? = null
    @Volatile private var pendingSwitchTarget: BluetoothDevice? = null
    @Volatile private var pendingConnectAfterBond: BluetoothDevice? = null
    @Volatile private var pendingPairAddress: String? = null
    @Volatile private var cancelledConnectAddress: String? = null
    @Volatile private var staleDisconnectAddress: String? = null
    @Volatile private var reportsSentSinceConnect = false
    @Volatile private var appRegistered = false
    @Volatile private var isRegistering = false
    @Volatile private var profileRequested = false
    @Volatile private var wantsHidRegistered = false
    @Volatile private var destroyed = false
    @Volatile private var ignoringServiceDisconnect = false
    @Volatile private var profileGeneration = 0
    @Volatile private var connectAttemptId = 0
    @Volatile private var autoReconnectEnabled = true
    @Volatile private var autoReconnectBlockedAddress: String? = null
    private var isReceiverRegistered = false

    private val _connectionState = MutableStateFlow(HidConnectionState.IDLE)
    val connectionState: StateFlow<HidConnectionState> = _connectionState.asStateFlow()

    private val _statusMessage = MutableStateFlow("Tap 'Enable keyboard' to begin.")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    private val _scannedDevices = MutableStateFlow<Set<BluetoothDevice>>(emptySet())
    val scannedDevices: StateFlow<Set<BluetoothDevice>> = _scannedDevices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _lastHostName = MutableStateFlow(prefs.getString(KEY_LAST_HOST_NAME, null))
    val lastHostName: StateFlow<String?> = _lastHostName.asStateFlow()

    // -------------------------------------------------------------------------
    // SDP settings — Presents this device to paired hosts as a standard keyboard
    // -------------------------------------------------------------------------
    private val sdpSettings = BluetoothHidDeviceAppSdpSettings(
        /* name */        "BlueDucky Keyboard",
        /* description */ "Bluetooth HID Keyboard",
        /* provider */    "BlueDucky",
        /* subclass */    BluetoothHidDevice.SUBCLASS1_KEYBOARD,
        /* descriptors */ HID_KEYBOARD_DESCRIPTOR
    )

    // -------------------------------------------------------------------------
    // Broadcast receiver: discovery, bonding, Bluetooth state and ACL auto-connect
    // -------------------------------------------------------------------------
    private val aclReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                BluetoothDevice.ACTION_ACL_CONNECTED -> {
                    @Suppress("DEPRECATION")
                    val device = intent.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE)
                        ?: return
                    // Only upgrade an ACL link to the last host the user actually
                    // selected, and never fight a deliberate disconnect or a host
                    // that removed the pairing. Wait briefly so a host-initiated HID
                    // connection can settle first.
                    if (destroyed || !wantsHidRegistered || !appRegistered || !autoReconnectEnabled) return
                    if (safeBondState(device) != BluetoothDevice.BOND_BONDED) return
                    val hid = hidDevice ?: return
                    val state = _connectionState.value
                    val lastAddress = prefs.getString(KEY_LAST_HOST_ADDRESS, null)
                    if ((state == HidConnectionState.REGISTERED || state == HidConnectionState.DISCONNECTED) &&
                        connectedHost == null && connectingHost == null &&
                        lastAddress != null && safeAddress(device) == lastAddress &&
                        safeAddress(device) != autoReconnectBlockedAddress
                    ) {
                        Log.i(TAG, "ACL connection detected to last host. Upgrading to HID…")
                        mainHandler.postDelayed({
                            val currentHid = hidDevice
                            if (currentHid != null && !destroyed && autoReconnectEnabled && appRegistered &&
                                connectedHost == null && connectingHost == null &&
                                _connectionState.value != HidConnectionState.CONNECTED &&
                                _connectionState.value != HidConnectionState.CONNECTING
                            ) {
                                startConnect(currentHid, device)
                            }
                        }, 1200L)
                    }
                }

                "android.bluetooth.device.action.KEY_MISSING" -> {
                    @Suppress("DEPRECATION")
                    val device = intent.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE)
                    if (device != null) handleHostForgotUs(device)
                }

                BluetoothDevice.ACTION_FOUND -> {
                    @Suppress("DEPRECATION")
                    val device = intent.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE)
                    if (device != null) {
                        _scannedDevices.value = _scannedDevices.value + device
                    }
                }

                BluetoothDevice.ACTION_BOND_STATE_CHANGED -> {
                    @Suppress("DEPRECATION")
                    val device = intent.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE) ?: return
                    val bondState = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.BOND_NONE)
                    val previousBondState = intent.getIntExtra(BluetoothDevice.EXTRA_PREVIOUS_BOND_STATE, BluetoothDevice.BOND_NONE)
                    handleBondStateChanged(device, bondState, previousBondState)
                }

                BluetoothAdapter.ACTION_DISCOVERY_STARTED -> {
                    _isScanning.value = true
                    _statusMessage.value = "Scanning for nearby devices…"
                }

                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    _isScanning.value = false
                    // Pairing/connecting cancels discovery; don't overwrite those messages.
                    if (_statusMessage.value.startsWith("Scanning")) {
                        _statusMessage.value = if (_scannedDevices.value.isEmpty()) {
                            "Scan finished. No devices found."
                        } else {
                            "Scan finished. Found ${_scannedDevices.value.size} device(s)."
                        }
                    }
                }

                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    when (intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)) {
                        BluetoothAdapter.STATE_OFF -> handleBluetoothOff()
                        BluetoothAdapter.STATE_ON -> handleBluetoothOn()
                    }
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // HID Device Callback
    // -------------------------------------------------------------------------
    private fun createHidCallback(generation: Int) = object : BluetoothHidDevice.Callback() {

        override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
            if (destroyed || generation != profileGeneration) return
            val wasRegistering = isRegistering
            isRegistering = false
            appRegistered = registered
            if (registered) {
                val existing = connectedHost ?: safeConnectedDevices(hidDevice).firstOrNull()
                if (existing != null) {
                    connectedHost = existing
                    connectingHost = null
                    persistLastHost(existing)
                    _connectionState.value = HidConnectionState.CONNECTED
                    _statusMessage.value = "Connected to: ${safeName(existing)}"
                } else {
                    _connectionState.value = HidConnectionState.REGISTERED
                    _statusMessage.value = "Keyboard ready. Select a host device."
                }
            } else {
                if (!isBluetoothEnabled()) return
                if (!wantsHidRegistered) return
                connectedHost = null
                connectingHost = null
                _connectionState.value = if (wasRegistering) HidConnectionState.ERROR else HidConnectionState.IDLE
                _statusMessage.value = if (wasRegistering) {
                    "Keyboard registration failed. Close any other HID app and try again."
                } else {
                    "Keyboard unregistered. Tap Enable keyboard to retry."
                }
            }
        }

        override fun onConnectionStateChanged(device: BluetoothDevice, state: Int) {
            if (destroyed || generation != profileGeneration) return
            val deviceAddress = safeAddress(device)
            when (state) {
                BluetoothProfile.STATE_CONNECTED -> {
                    if (cancelledConnectAddress != null && cancelledConnectAddress == deviceAddress) {
                        cancelledConnectAddress = null
                        try {
                            hidDevice?.disconnect(device)
                        } catch (_: Exception) {
                        }
                        connectingHost = null
                        _connectionState.value = HidConnectionState.DISCONNECTED
                        _statusMessage.value = "Connection cancelled."
                        return
                    }
                    val pending = pendingSwitchTarget
                    if (pending != null && safeAddress(pending) != deviceAddress) {
                        // We asked to switch hosts; ignore a late connect event from the old one.
                        return
                    }
                    connectedHost = device
                    val activeConnecting = connectingHost
                    if (activeConnecting == null || safeAddress(activeConnecting) == deviceAddress) {
                        connectingHost = null
                    }
                    pendingSwitchTarget = null
                    pendingPairAddress = null
                    connectAttemptId++
                    reportsSentSinceConnect = false
                    autoReconnectEnabled = true
                    autoReconnectBlockedAddress = null
                    safeCancelDiscovery()
                    persistLastHost(device)
                    Log.i(TAG, "Host connected.")
                    // Send a harmless zero report before exposing CONNECTED so the
                    // first real keystroke is never released by a delayed cleanup.
                    releaseAllKeys()
                    _connectionState.value = HidConnectionState.CONNECTED
                    _statusMessage.value = "Connected to: ${safeName(device)}"
                    // Some hosts (notably Windows) drop the first report after a
                    // fresh link; send one more zero report once settled only if no
                    // user keystrokes have started yet.
                    mainHandler.postDelayed({
                        val currentHost = connectedHost
                        if (!destroyed && currentHost != null &&
                            safeAddress(currentHost) == deviceAddress && !reportsSentSinceConnect
                        ) {
                            releaseAllKeys()
                        }
                    }, 500L)
                }

                BluetoothProfile.STATE_CONNECTING -> {
                    val activeHost = connectedHost
                    if (activeHost != null && safeAddress(activeHost) != deviceAddress) {
                        // Another host is already connected; ignore stray connecting events.
                        return
                    }
                    val activeConnecting = connectingHost
                    if (activeConnecting == null || safeAddress(activeConnecting) == deviceAddress) {
                        connectingHost = device
                        _connectionState.value = HidConnectionState.CONNECTING
                        _statusMessage.value = "Connecting to ${safeName(device)}…"
                    }
                }

                BluetoothProfile.STATE_DISCONNECTED -> {
                    val stale = staleDisconnectAddress
                    if (stale != null && stale == deviceAddress) {
                        val activeConnecting = connectingHost
                        if (activeConnecting != null && safeAddress(activeConnecting) == deviceAddress) {
                            // A new connect attempt to the same host started before the old
                            // disconnect callback arrived; keep the new attempt alive.
                            staleDisconnectAddress = null
                            return
                        }
                        staleDisconnectAddress = null
                    }
                    val currentHost = connectedHost
                    val currentConnecting = connectingHost
                    val wasConnected = currentHost != null && safeAddress(currentHost) == deviceAddress
                    val wasConnecting = currentConnecting != null && safeAddress(currentConnecting) == deviceAddress
                    if (wasConnected) connectedHost = null
                    if (wasConnecting) connectingHost = null
                    if (wasConnected || wasConnecting) connectAttemptId++

                    // If the user chose another host while this one was connected,
                    // continue the switch as soon as the old link is gone.
                    val pending = pendingSwitchTarget
                    if (!destroyed && pending != null && safeAddress(pending) != deviceAddress) {
                        pendingSwitchTarget = null
                        val hid = hidDevice
                        if (hid != null) {
                            startConnect(hid, pending)
                        } else {
                            _connectionState.value = HidConnectionState.DISCONNECTED
                            _statusMessage.value = "Keyboard profile is not ready. Tap Try again."
                        }
                        return
                    }

                    if (connectedHost != null || connectingHost != null) {
                        // Stale callback from a previous host; a new link is active.
                        return
                    }
                    if (!wasConnected && !wasConnecting && _connectionState.value == HidConnectionState.DISCONNECTED) {
                        return
                    }
                    if (appRegistered) {
                        _connectionState.value = HidConnectionState.DISCONNECTED
                        _statusMessage.value = if (wasConnected) {
                            "Disconnected from ${safeName(device)}."
                        } else {
                            "Host disconnected."
                        }
                    }
                }

                BluetoothProfile.STATE_DISCONNECTING -> {
                    val currentHost = connectedHost
                    if (currentHost != null && safeAddress(currentHost) == deviceAddress) {
                        _statusMessage.value = "Disconnecting from ${safeName(device)}…"
                    }
                }
            }
        }

        override fun onVirtualCableUnplug(device: BluetoothDevice) {
            if (destroyed || generation != profileGeneration) return
            handleHostForgotUs(device)
        }

        override fun onGetReport(device: BluetoothDevice, type: Byte, id: Byte, bufferSize: Int) {
            if (generation != profileGeneration) return
            val hid = hidDevice ?: return
            try {
                if (id != KEYBOARD_REPORT_ID) {
                    hid.reportError(device, BluetoothHidDevice.ERROR_RSP_INVALID_RPT_ID)
                    return
                }
                when (type) {
                    BluetoothHidDevice.REPORT_TYPE_INPUT ->
                        hid.replyReport(device, type, id, ByteArray(8))
                    BluetoothHidDevice.REPORT_TYPE_OUTPUT ->
                        hid.replyReport(device, type, id, ByteArray(1))
                    else ->
                        hid.reportError(device, BluetoothHidDevice.ERROR_RSP_UNSUPPORTED_REQ)
                }
            } catch (e: Exception) {
                Log.w(TAG, "replyReport failed", e)
            }
        }

        override fun onSetReport(device: BluetoothDevice, type: Byte, id: Byte, data: ByteArray) {
            if (generation != profileGeneration) return
            try {
                hidDevice?.reportError(device, BluetoothHidDevice.ERROR_RSP_SUCCESS)
            } catch (e: Exception) {
                Log.w(TAG, "reportError failed", e)
            }
        }
    }

    // -------------------------------------------------------------------------
    // Profile ServiceListener
    // -------------------------------------------------------------------------
    private fun createProfileListener(generation: Int) = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            if (profile != BluetoothProfile.HID_DEVICE) return
            if (generation != profileGeneration) {
                closeProxyQuietly(proxy as? BluetoothHidDevice)
                return
            }
            profileRequested = false
            ignoringServiceDisconnect = false
            if (destroyed || !wantsHidRegistered) {
                closeProxyQuietly(proxy as? BluetoothHidDevice)
                return
            }
            val hid = proxy as? BluetoothHidDevice
            if (hid == null) {
                isRegistering = false
                _connectionState.value = HidConnectionState.ERROR
                _statusMessage.value = "HID profile unavailable on this device."
                return
            }
            hidDevice = hid
            Log.i(TAG, "HID Device profile connected. Registering app…")

            val alreadyConnected = safeConnectedDevices(hid)
            if (alreadyConnected.isNotEmpty() && connectedHost == null) {
                connectedHost = alreadyConnected.first()
            }
            registerHidApp(hid)
        }

        override fun onServiceDisconnected(profile: Int) {
            if (profile != BluetoothProfile.HID_DEVICE) return
            if (generation != profileGeneration) return
            profileRequested = false
            if (ignoringServiceDisconnect) return
            Log.w(TAG, "HID Device profile service disconnected.")
            appRegistered = false
            isRegistering = false
            hidDevice = null
            connectedHost = null
            connectingHost = null
            pendingSwitchTarget = null
            pendingConnectAfterBond = null
            pendingPairAddress = null
            cancelledConnectAddress = null
            connectAttemptId++
            if (destroyed) return
            if (!isBluetoothEnabled()) {
                _connectionState.value = HidConnectionState.IDLE
                _statusMessage.value = "Bluetooth turned off. Turn it on and tap Enable keyboard."
            } else if (wantsHidRegistered) {
                _connectionState.value = HidConnectionState.ERROR
                _statusMessage.value = "Profile service disconnected. Tap Try again."
            } else {
                _connectionState.value = HidConnectionState.IDLE
                _statusMessage.value = "Tap 'Enable keyboard' to begin."
            }
        }
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Opens the HID Device profile proxy and registers this app as a keyboard.
     * Requires [android.Manifest.permission.BLUETOOTH_CONNECT].
     */
    fun register() {
        if (destroyed) return
        if (isRegistering || appRegistered ||
            _connectionState.value == HidConnectionState.CONNECTED ||
            _connectionState.value == HidConnectionState.CONNECTING
        ) {
            return
        }

        wantsHidRegistered = true
        ensureReceiverRegistered()

        val adapter = bluetoothAdapter
        if (adapter == null) {
            _statusMessage.value = "Bluetooth is not supported on this device."
            _connectionState.value = HidConnectionState.ERROR
            return
        }
        if (!isBluetoothEnabled()) {
            _statusMessage.value = "Bluetooth is turned off. Enable Bluetooth and try again."
            _connectionState.value = HidConnectionState.ERROR
            return
        }

        val existing = hidDevice
        if (existing != null) {
            registerHidApp(existing)
            return
        }
        if (profileRequested) return

        isRegistering = true
        profileRequested = true
        val generation = ++profileGeneration
        _statusMessage.value = "Registering keyboard…"
        val requested = try {
            adapter.getProfileProxy(appContext, createProfileListener(generation), BluetoothProfile.HID_DEVICE)
        } catch (e: SecurityException) {
            profileRequested = false
            isRegistering = false
            _connectionState.value = HidConnectionState.ERROR
            _statusMessage.value = "Bluetooth permission is required."
            return
        } catch (e: Exception) {
            profileRequested = false
            isRegistering = false
            _connectionState.value = HidConnectionState.ERROR
            _statusMessage.value = "Could not open the HID profile."
            Log.w(TAG, "getProfileProxy failed", e)
            return
        }
        if (!requested) {
            profileRequested = false
            isRegistering = false
            _connectionState.value = HidConnectionState.ERROR
            _statusMessage.value = "This device does not expose the Bluetooth HID profile."
            return
        }
        mainHandler.postDelayed({
            if (!destroyed && generation == profileGeneration && profileRequested) {
                profileRequested = false
                isRegistering = false
                _connectionState.value = HidConnectionState.ERROR
                _statusMessage.value = "Bluetooth HID profile did not respond. Tap Try again."
            }
        }, 8000L)
    }

    private fun registerHidApp(hid: BluetoothHidDevice) {
        isRegistering = true
        _statusMessage.value = "Registering keyboard…"
        val generation = profileGeneration
        val ok = try {
            hid.registerApp(
                sdpSettings,
                null,   // QoS settings (null = default)
                null,   // QoS settings (null = default)
                ContextCompat.getMainExecutor(appContext),
                createHidCallback(generation)
            )
        } catch (e: SecurityException) {
            Log.w(TAG, "registerApp permission denied", e)
            false
        } catch (e: Exception) {
            Log.w(TAG, "registerApp failed", e)
            false
        }
        if (!ok) {
            isRegistering = false
            appRegistered = false
            _connectionState.value = HidConnectionState.ERROR
            _statusMessage.value = "Could not register keyboard. Check Bluetooth permissions."
            return
        }
        mainHandler.postDelayed({
            if (!destroyed && generation == profileGeneration && isRegistering && !appRegistered) {
                isRegistering = false
                _connectionState.value = HidConnectionState.ERROR
                _statusMessage.value = "Keyboard registration timed out. Tap Try again."
                try {
                    hid.unregisterApp()
                } catch (_: Exception) {
                }
            }
        }, 8000L)
    }

    private fun ensureReceiverRegistered() {
        if (isReceiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction("android.bluetooth.device.action.KEY_MISSING")
        }
        try {
            // Bluetooth broadcasts are protected system broadcasts; RECEIVER_EXPORTED
            // is required so Bluetooth broadcasts reach this receiver on API 33+.
            // Requiring BLUETOOTH_CONNECT blocks spoofed broadcasts from other apps.
            val broadcastPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Manifest.permission.BLUETOOTH_CONNECT
            } else {
                Manifest.permission.BLUETOOTH
            }
            ContextCompat.registerReceiver(
                appContext,
                aclReceiver,
                filter,
                broadcastPermission,
                null,
                ContextCompat.RECEIVER_EXPORTED
            )
            isReceiverRegistered = true
        } catch (e: Exception) {
            Log.w(TAG, "Could not register broadcast receiver", e)
        }
    }

    /**
     * Unregisters the HID app and closes the profile proxy.
     * Call this from ViewModel.onCleared(); it is terminal for this instance.
     */
    fun unregister() {
        destroyed = true
        wantsHidRegistered = false
        pendingSwitchTarget = null
        pendingConnectAfterBond = null
        pendingPairAddress = null
        cancelledConnectAddress = null
        staleDisconnectAddress = null
        profileGeneration++
        connectAttemptId++
        mainHandler.removeCallbacksAndMessages(null)
        if (isReceiverRegistered) {
            try {
                appContext.unregisterReceiver(aclReceiver)
            } catch (_: IllegalArgumentException) {
            }
            isReceiverRegistered = false
        }
        if (_isScanning.value) safeCancelDiscovery()
        _isScanning.value = false

        val hid = hidDevice
        val host = connectedHost
        if (host != null) {
            releaseAllKeys()
            try {
                hid?.disconnect(host)
            } catch (_: Exception) {
            }
        }
        hidDevice = null
        connectedHost = null
        connectingHost = null
        appRegistered = false
        isRegistering = false
        profileRequested = false
        try {
            hid?.unregisterApp()
        } catch (e: Exception) {
            Log.w(TAG, "unregisterApp failed", e)
        }
        closeProxyQuietly(hid)
        _connectionState.value = HidConnectionState.IDLE
        _statusMessage.value = "Tap 'Enable keyboard' to begin."
    }

    /**
     * Connect to a known [device]. If the device is not bonded yet, pairing is
     * started automatically and the HID connection is completed once bonded.
     */
    fun connectToDevice(device: BluetoothDevice) {
        val hid = hidDevice
        if (hid == null || !appRegistered) {
            _statusMessage.value = "Not registered yet. Enable the keyboard first."
            return
        }
        autoReconnectEnabled = true
        autoReconnectBlockedAddress = null
        if (safeBondState(device) != BluetoothDevice.BOND_BONDED) {
            startPairing(device, connectAfterBond = true)
            return
        }
        val active = connectedHost
        if (active != null && safeAddress(active) == safeAddress(device)) {
            _statusMessage.value = "Already connected to ${safeName(device)}."
            _connectionState.value = HidConnectionState.CONNECTED
            return
        }
        val connecting = connectingHost
        if (connecting != null && safeAddress(connecting) == safeAddress(device)) return
        requestConnect(hid, device)
    }

    /**
     * Pair with [device] and connect once bonding completes. If already bonded,
     * connects immediately.
     */
    fun pairDevice(device: BluetoothDevice) {
        autoReconnectEnabled = true
        autoReconnectBlockedAddress = null
        if (safeBondState(device) == BluetoothDevice.BOND_BONDED) {
            connectToDevice(device)
        } else {
            startPairing(device, connectAfterBond = true)
        }
    }

    /** Disconnects the current host (and cancels any pending connect/pairing target). */
    fun disconnect() {
        autoReconnectEnabled = false
        connectAttemptId++
        pendingSwitchTarget = null
        pendingConnectAfterBond = null
        pendingPairAddress = null
        safeCancelDiscovery()
        val hid = hidDevice
        val host = connectedHost
        val connecting = connectingHost
        if (host != null) {
            cancelledConnectAddress = null
            staleDisconnectAddress = safeAddress(host)
            releaseAllKeys()
            connectedHost = null
            connectingHost = null
            try {
                hid?.disconnect(host)
            } catch (e: SecurityException) {
                Log.w(TAG, "disconnect permission denied", e)
            } catch (e: Exception) {
                Log.w(TAG, "disconnect failed", e)
            }
            _connectionState.value = HidConnectionState.DISCONNECTED
            _statusMessage.value = "Disconnected from ${safeName(host)}."
        } else if (connecting != null) {
            cancelledConnectAddress = safeAddress(connecting)
            staleDisconnectAddress = safeAddress(connecting)
            connectingHost = null
            try {
                hid?.disconnect(connecting)
            } catch (e: Exception) {
                Log.w(TAG, "disconnect connecting host failed", e)
            }
            _connectionState.value = HidConnectionState.DISCONNECTED
            _statusMessage.value = "Connection cancelled."
        } else if (appRegistered) {
            _connectionState.value = HidConnectionState.REGISTERED
            _statusMessage.value = "Keyboard ready. Select a host device."
        }
    }

    /** Reconnects to the last host that was successfully connected. */
    fun reconnect() {
        autoReconnectEnabled = true
        autoReconnectBlockedAddress = null
        val address = prefs.getString(KEY_LAST_HOST_ADDRESS, null)
        if (address.isNullOrBlank()) {
            _statusMessage.value = "No previous host. Select a host device."
            return
        }
        val adapter = bluetoothAdapter
        val device = try {
            adapter?.getRemoteDevice(address)
        } catch (e: IllegalArgumentException) {
            Log.w(TAG, "Invalid saved host address", e)
            null
        } catch (e: SecurityException) {
            _statusMessage.value = "Bluetooth permission is required."
            return
        }
        if (device == null) {
            _statusMessage.value = "Could not find the previous host. Select a host device."
            return
        }
        if (safeBondState(device) != BluetoothDevice.BOND_BONDED) {
            _connectionState.value = HidConnectionState.DISCONNECTED
            _statusMessage.value = "Previous host is no longer paired. Select a host device."
            return
        }
        connectToDevice(device)
    }

    private fun requestConnect(hid: BluetoothHidDevice, device: BluetoothDevice) {
        if (destroyed) return
        val active = connectedHost
        if (active != null && safeAddress(active) == safeAddress(device)) {
            connectingHost = null
            pendingSwitchTarget = null
            _connectionState.value = HidConnectionState.CONNECTED
            _statusMessage.value = "Connected to: ${safeName(device)}"
            return
        }
        if (active != null && safeAddress(active) != safeAddress(device)) {
            // Switching hosts: disconnect the old link first and continue as soon
            // as its callback arrives (with a timeout fallback).
            safeCancelDiscovery()
            pendingSwitchTarget = device
            _connectionState.value = HidConnectionState.CONNECTING
            _statusMessage.value = "Switching to ${safeName(device)}…"
            val oldAddress = safeAddress(active)
            val targetAddress = safeAddress(device)
            try {
                val disconnectRequested = hid.disconnect(active)
                if (!disconnectRequested) {
                    connectedHost = null
                    pendingSwitchTarget = null
                    startConnect(hid, device)
                    return
                }
            } catch (e: Exception) {
                Log.w(TAG, "disconnect old host failed", e)
                if (safeAddress(active) == oldAddress) {
                    connectedHost = null
                }
                pendingSwitchTarget = null
                startConnect(hid, device)
                return
            }
            mainHandler.postDelayed({
                val pending = pendingSwitchTarget
                if (!destroyed && pending != null && safeAddress(pending) == targetAddress &&
                    connectingHost == null
                ) {
                    pendingSwitchTarget = null
                    val currentHost = connectedHost
                    if (currentHost != null && safeAddress(currentHost) == oldAddress) {
                        connectedHost = null
                    }
                    startConnect(hid, pending)
                }
            }, CONNECT_SWITCH_TIMEOUT_MS)
            return
        }
        pendingSwitchTarget = null
        startConnect(hid, device)
    }

    private fun startConnect(hid: BluetoothHidDevice, device: BluetoothDevice) {
        if (destroyed) return
        val currentConnected = connectedHost
        if (currentConnected != null && safeAddress(currentConnected) == safeAddress(device)) {
            connectingHost = null
            _connectionState.value = HidConnectionState.CONNECTED
            _statusMessage.value = "Connected to: ${safeName(device)}"
            return
        }
        safeCancelDiscovery()
        cancelledConnectAddress = null
        connectingHost = device
        _connectionState.value = HidConnectionState.CONNECTING
        _statusMessage.value = "Connecting to ${safeName(device)}…"
        val attempt = ++connectAttemptId
        val targetAddress = safeAddress(device)
        mainHandler.postDelayed({
            val timedOutHost = connectingHost
            if (!destroyed && connectAttemptId == attempt &&
                timedOutHost != null && safeAddress(timedOutHost) == targetAddress
            ) {
                connectingHost = null
                val hostNow = connectedHost
                if (hostNow == null) {
                    _connectionState.value = HidConnectionState.DISCONNECTED
                    _statusMessage.value = "Connection to ${safeName(device)} timed out. Try again."
                } else {
                    _connectionState.value = HidConnectionState.CONNECTED
                    _statusMessage.value = "Connected to: ${safeName(hostNow)}"
                }
                try {
                    hid.disconnect(device)
                } catch (_: Exception) {
                }
            }
        }, 20000L)
        if (!safeConnect(hid, device)) {
            connectAttemptId++
            val activeConnecting = connectingHost
            if (activeConnecting != null && safeAddress(activeConnecting) == targetAddress) {
                connectingHost = null
            }
            if (connectedHost == null) {
                _connectionState.value = HidConnectionState.DISCONNECTED
            } else {
                _connectionState.value = HidConnectionState.CONNECTED
            }
        }
    }

    private fun startPairing(device: BluetoothDevice, connectAfterBond: Boolean) {
        safeCancelDiscovery()
        pendingPairAddress = safeAddress(device)
        pendingConnectAfterBond = if (connectAfterBond) device else null
        _statusMessage.value = "Pairing with ${safeName(device)}… Accept the prompt on both devices."
        val started = try {
            device.createBond()
        } catch (e: SecurityException) {
            _statusMessage.value = "Bluetooth permission is required to pair."
            false
        } catch (e: Exception) {
            Log.w(TAG, "createBond failed", e)
            false
        }
        if (!started) {
            if (safeBondState(device) == BluetoothDevice.BOND_BONDING) {
                _statusMessage.value = "Pairing with ${safeName(device)}… Accept the prompt on both devices."
            } else {
                pendingPairAddress = null
                pendingConnectAfterBond = null
                _statusMessage.value = "Could not start pairing with ${safeName(device)}."
            }
        }
    }

    private fun handleBondStateChanged(device: BluetoothDevice, bondState: Int, previousState: Int) {
        val address = safeAddress(device)
        if (address != pendingPairAddress) return

        when (bondState) {
            BluetoothDevice.BOND_BONDED -> {
                pendingPairAddress = null
                val target = pendingConnectAfterBond ?: device
                pendingConnectAfterBond = null
                _statusMessage.value = "Paired with ${safeName(device)}. Connecting…"
                val hid = hidDevice
                if (hid != null && appRegistered) {
                    // Give the host a moment to initiate its own HID connection
                    // after pairing before we connect from the phone side.
                    val attempt = connectAttemptId
                    mainHandler.postDelayed({
                        if (!destroyed && appRegistered && connectedHost == null &&
                            connectingHost == null && pendingPairAddress == null &&
                            autoReconnectEnabled && connectAttemptId == attempt
                        ) {
                            val currentHid = hidDevice
                            if (currentHid != null) connectToDevice(target)
                        }
                    }, 700L)
                } else {
                    _statusMessage.value = "Paired with ${safeName(device)}. Tap Enable keyboard, then select it."
                }
            }
            BluetoothDevice.BOND_BONDING -> {
                _statusMessage.value = "Pairing with ${safeName(device)}… Accept the prompt on both devices."
            }
            BluetoothDevice.BOND_NONE -> {
                pendingPairAddress = null
                pendingConnectAfterBond = null
                _statusMessage.value = "Pairing with ${safeName(device)} failed or was cancelled."
            }
        }
    }

    private fun handleHostForgotUs(device: BluetoothDevice) {
        if (destroyed) return
        val address = safeAddress(device)
        val host = connectedHost
        val connecting = connectingHost
        val switchTarget = pendingSwitchTarget
        val bondTarget = pendingConnectAfterBond
        val matchesHost = host != null && safeAddress(host) == address
        val matchesConnecting = connecting != null && safeAddress(connecting) == address
        val matchesSwitch = switchTarget != null && safeAddress(switchTarget) == address
        val matchesBond = bondTarget != null && safeAddress(bondTarget) == address
        val matchesPair = pendingPairAddress == address

        if (!matchesHost && !matchesConnecting && !matchesSwitch && !matchesBond && !matchesPair) {
            // Unrelated accessory reported missing keys; just avoid auto-connecting it.
            autoReconnectBlockedAddress = address
            return
        }
        if (matchesHost) connectedHost = null
        if (matchesConnecting) connectingHost = null
        if (matchesSwitch) pendingSwitchTarget = null
        if (matchesBond) pendingConnectAfterBond = null
        if (matchesPair) pendingPairAddress = null
        connectAttemptId++
        autoReconnectEnabled = false
        autoReconnectBlockedAddress = address
        if (matchesHost || matchesConnecting) {
            _connectionState.value = HidConnectionState.DISCONNECTED
            _statusMessage.value = "Host removed this keyboard. Remove it in the host's Bluetooth settings and pair again."
        }
    }

    private fun handleBluetoothOff() {
        _isScanning.value = false
        pendingSwitchTarget = null
        pendingConnectAfterBond = null
        pendingPairAddress = null
        cancelledConnectAddress = null
        staleDisconnectAddress = null
        connectedHost = null
        connectingHost = null
        appRegistered = false
        isRegistering = false
        profileRequested = false
        profileGeneration++
        connectAttemptId++
        mainHandler.removeCallbacksAndMessages(null)
        val hid = hidDevice
        hidDevice = null
        if (hid != null) {
            ignoringServiceDisconnect = true
            try {
                hid.unregisterApp()
            } catch (_: Exception) {
            }
            closeProxyQuietly(hid)
        }
        _connectionState.value = HidConnectionState.IDLE
        _statusMessage.value = "Bluetooth turned off. Turn it on and tap Enable keyboard."
    }

    private fun handleBluetoothOn() {
        ignoringServiceDisconnect = false
        if (destroyed || !wantsHidRegistered) return
        if (hidDevice == null && !profileRequested) {
            register()
        }
    }

    /** Starts scanning for nearby Bluetooth devices. */
    fun startDiscovery() {
        ensureReceiverRegistered()
        val adapter = bluetoothAdapter
        if (adapter == null) {
            _statusMessage.value = "Bluetooth is not supported on this device."
            return
        }
        try {
            if (!adapter.isEnabled) {
                _statusMessage.value = "Bluetooth is turned off."
                return
            }
            if (adapter.isDiscovering) {
                adapter.cancelDiscovery()
            }
            _scannedDevices.value = emptySet()
            _isScanning.value = true
            _statusMessage.value = "Scanning for nearby devices…"
            if (!adapter.startDiscovery()) {
                _isScanning.value = false
                _statusMessage.value = "Could not start scan. Check Bluetooth permissions."
            }
        } catch (e: SecurityException) {
            _isScanning.value = false
            _statusMessage.value = "Bluetooth permissions are required to scan."
        }
    }

    /** Stops an active Bluetooth discovery scan. */
    fun stopDiscovery() {
        safeCancelDiscovery()
        _isScanning.value = false
    }

    /**
     * Send a single 8-byte HID keyboard report to the connected host.
     */
    fun sendSingleReport(report: ByteArray): Boolean {
        val hid = hidDevice
        val host = connectedHost
        if (hid == null || host == null) return false
        if (report.any { it != 0.toByte() }) {
            reportsSentSinceConnect = true
        }
        return try {
            val success = hid.sendReport(host, KEYBOARD_REPORT_ID.toInt(), report)
            if (!success) {
                // Never log report bytes: they can contain passwords or typed text.
                Log.w(TAG, "sendReport failed")
            }
            success
        } catch (e: SecurityException) {
            Log.w(TAG, "sendReport permission denied", e)
            false
        } catch (e: Exception) {
            Log.w(TAG, "sendReport failed", e)
            false
        }
    }

    /** Sends an all-zero report so no key or modifier stays stuck on the host. */
    fun releaseAllKeys() {
        sendSingleReport(ByteArray(8))
    }

    /** Set a UI status message manually from ViewModel. */
    fun setStatusMessage(msg: String) {
        _statusMessage.value = msg
    }

    /** Convenience: is a host currently connected? */
    val isConnected: Boolean
        get() = _connectionState.value == HidConnectionState.CONNECTED && connectedHost != null

    /** Returns the list of currently paired (bonded) Bluetooth devices. */
    fun getPairedDevices(): Set<BluetoothDevice> = try {
        bluetoothAdapter?.bondedDevices ?: emptySet()
    } catch (e: SecurityException) {
        emptySet()
    }

    // -------------------------------------------------------------------------
    // Internals and permission-safe helpers
    // -------------------------------------------------------------------------
    private fun persistLastHost(device: BluetoothDevice) {
        val address = safeAddress(device)
        if (address.isBlank()) return
        val name = safeName(device)
        prefs.edit()
            .putString(KEY_LAST_HOST_ADDRESS, address)
            .putString(KEY_LAST_HOST_NAME, name)
            .apply()
        _lastHostName.value = name
    }

    private fun closeProxyQuietly(hid: BluetoothHidDevice?) {
        if (hid == null) return
        try {
            bluetoothAdapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, hid)
        } catch (e: Exception) {
            Log.w(TAG, "closeProfileProxy failed", e)
        }
    }

    private fun isBluetoothEnabled(): Boolean = try {
        bluetoothAdapter?.isEnabled == true
    } catch (e: SecurityException) {
        false
    }

    private fun safeConnect(hid: BluetoothHidDevice, device: BluetoothDevice): Boolean {
        return try {
            if (!hid.connect(device)) {
                _statusMessage.value = "Could not connect to ${safeName(device)}. Try pairing again."
                false
            } else {
                true
            }
        } catch (e: SecurityException) {
            _statusMessage.value = "Bluetooth permission is required to connect."
            false
        } catch (e: Exception) {
            Log.w(TAG, "connect failed", e)
            _statusMessage.value = "Could not connect to ${safeName(device)}."
            false
        }
    }

    private fun safeName(device: BluetoothDevice): String = try {
        device.name ?: device.address
    } catch (_: SecurityException) {
        try {
            device.address
        } catch (_: SecurityException) {
            "Unknown device"
        }
    }

    private fun safeAddress(device: BluetoothDevice): String = try {
        device.address
    } catch (_: SecurityException) {
        ""
    }

    private fun safeBondState(device: BluetoothDevice): Int = try {
        device.bondState
    } catch (_: SecurityException) {
        BluetoothDevice.BOND_NONE
    }

    private fun safeConnectedDevices(hid: BluetoothHidDevice?): List<BluetoothDevice> = try {
        hid?.connectedDevices ?: emptyList()
    } catch (_: SecurityException) {
        emptyList()
    }

    private fun safeCancelDiscovery() {
        try {
            bluetoothAdapter?.takeIf { it.isDiscovering }?.cancelDiscovery()
        } catch (_: SecurityException) {
        }
    }
}
