package io.github.batmancpu.watchcompanion

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.BluetoothStatusCodes
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import java.util.ArrayDeque
import java.util.UUID
import java.time.Instant
import java.time.ZoneId

data class WatchTarget(
    val device: BluetoothDevice,
    val name: String,
    val rssi: Int,
    val sightings: Int
)

data class WatchEvent(val timestampMs: Long, val channel: String, val bytes: ByteArray)

internal data class WatchState(
    val connection: String = "Disconnected",
    val battery: Int? = null,
    val info: Map<String, String> = emptyMap(),
    val serviceCount: Int = 0,
    val listening: Boolean = false,
    val packetCounts: Map<String, Int> = emptyMap(),
    val totalEvents: Int = 0,
    val uartListening: Boolean = false,
    val autoTimeSyncEnabled: Boolean = false,
    val timePending: Boolean = false,
    val timeCommandSent: Boolean = false,
    val timeResult: String = "Not attempted",
    val dialPending: Boolean = false,
    val dialResult: String = "Not requested",
    val dialWidth: Int? = null,
    val dialHeight: Int? = null,
    val dialInfo: FitProDialInfo.DisplayInfo? = null,
    val dailySummary: FitProDailySummaryCodec.Summary? = null,
    val activityReadPending: Boolean = false,
    val activityReadAttempted: Boolean = false,
    val activityReadResult: String = "Not requested",
    val alarmReadPending: Boolean = false,
    val alarmReadAttempted: Boolean = false,
    val alarmReadResult: String = "Not requested",
    val alarmRecords: List<FitProAlarmCodec.AlarmRecord>? = null,
    val wakeReadPending: Boolean = false,
    val wakeReadAttempted: Boolean = false,
    val wakeReadResult: String = "Not requested",
    val wakeSchedule: FitProScheduleSettingCodec.Schedule? = null,
    val disturbReadPending: Boolean = false,
    val disturbReadAttempted: Boolean = false,
    val disturbReadResult: String = "Not requested",
    val disturbSchedule: FitProScheduleSettingCodec.Schedule? = null,
    val sedentaryReadPending: Boolean = false,
    val sedentaryReadAttempted: Boolean = false,
    val sedentaryReadResult: String = "Not requested",
    val sedentaryReminder: FitProSedentaryReminderCodec.Reminder? = null,
    val heartAutoReadPending: Boolean = false,
    val heartAutoReadAttempted: Boolean = false,
    val heartAutoReadResult: String = "Not requested",
    val heartAutoSettings: FitProHeartAutoSettingCodec.Settings? = null
)

/**
 * Single-device, foreground-only BLE controller.
 * Every watch command has a typed feature path and is gated on the selected watch connection.
 */
@SuppressLint("MissingPermission")
internal class WatchBleClient(
    private val context: Context,
    private val onTargets: (List<WatchTarget>) -> Unit,
    private val onState: (WatchState) -> Unit,
    private val onLog: (String) -> Unit
) {
    private val preferences = context.getSharedPreferences("companion_preferences", Context.MODE_PRIVATE)
    private var autoTimeSyncEnabled = preferences.getBoolean("auto_time_sync", true)
    private val handler = Handler(Looper.getMainLooper())
    private val adapter: BluetoothAdapter?
        get() = (context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter
    private var scanner: BluetoothLeScanner? = null
    private var scanCallback: ScanCallback? = null
    private var scanGeneration = 0
    private var autoConnectScan = false
    // Stored only in private app preferences after exact identity verification; never exported.
    private var recognizedAddress = preferences.getString("recognized_watch_address", null)
    private var currentTargetAddress: String? = null
    private val targets = linkedMapOf<String, WatchTarget>()
    private var gatt: BluetoothGatt? = null
    private var serial = 0
    private var state = WatchState(autoTimeSyncEnabled = autoTimeSyncEnabled)

    private data class ReadOp(val label: String, val ch: BluetoothGattCharacteristic)
    private data class SubscribeOp(
        val ch: BluetoothGattCharacteristic,
        val descriptor: BluetoothGattDescriptor,
        val captureEvents: Boolean
    )
    private val reads = ArrayDeque<ReadOp>()
    private var activeRead: ReadOp? = null
    private val subscriptions = ArrayDeque<SubscribeOp>()
    private var activeSubscription: SubscribeOp? = null
    private var operationTimeout: Runnable? = null
    private val observed = mutableListOf<WatchEvent>()
    private val counts = linkedMapOf<String, Int>()
    private data class TimeAttempt(val characteristic: BluetoothGattCharacteristic,
        var writeConfirmed: Boolean = false, var ack: FitProTimeCodec.Ack? = null)
    private var timeAttempt: TimeAttempt? = null
    private var autoTimeSyncAttempted = false
    private var autoTimeSubscriptionQueued = false
    private data class DialAttempt(val characteristic: BluetoothGattCharacteristic,
        val reply: FitProDialInfo.Reply = FitProDialInfo.Reply(),
        var writeConfirmed: Boolean = false, var info: FitProDialInfo.DisplayInfo? = null)
    private var dialAttempt: DialAttempt? = null
    private data class ActivitySummaryAttempt(
        val characteristic: BluetoothGattCharacteristic,
        var writeConfirmed: Boolean = false,
        var summary: FitProDailySummaryCodec.Summary? = null
    )
    private var activitySummaryAttempt: ActivitySummaryAttempt? = null
    private data class AlarmReadAttempt(
        val characteristic: BluetoothGattCharacteristic,
        var responseBytes: ByteArray = byteArrayOf(),
        var writeConfirmed: Boolean = false,
        var records: List<FitProAlarmCodec.AlarmRecord>? = null
    )
    private var alarmReadAttempt: AlarmReadAttempt? = null
    private data class ScheduleReadAttempt(
        val characteristic: BluetoothGattCharacteristic,
        val kind: FitProScheduleSettingCodec.Kind,
        var responseBytes: ByteArray = byteArrayOf(),
        var writeConfirmed: Boolean = false,
        var schedule: FitProScheduleSettingCodec.Schedule? = null
    )
    private var scheduleReadAttempt: ScheduleReadAttempt? = null
    private data class SedentaryReadAttempt(
        val characteristic: BluetoothGattCharacteristic,
        var responseBytes: ByteArray = byteArrayOf(),
        var writeConfirmed: Boolean = false,
        var reminder: FitProSedentaryReminderCodec.Reminder? = null
    )
    private var sedentaryReadAttempt: SedentaryReadAttempt? = null
    private data class HeartAutoReadAttempt(
        val characteristic: BluetoothGattCharacteristic,
        var responseBytes: ByteArray = byteArrayOf(),
        var writeConfirmed: Boolean = false,
        var settings: FitProHeartAutoSettingCodec.Settings? = null
    )
    private var heartAutoReadAttempt: HeartAutoReadAttempt? = null

    fun snapshot(): WatchState = state
    fun events(): List<WatchEvent> = observed.toList()

    private fun publish(newState: WatchState) {
        state = newState
        onState(newState)
    }

    private fun log(text: String) = onLog(text)

    private fun makeScanCallback(generation: Int) = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            handler.post {
                if (!WatchConnectionSafety.currentScan(scanner != null, scanGeneration, generation)) return@post
                val name = result.scanRecord?.deviceName ?: return@post
                // Never collect or act on earbuds and other non-watch advertisements.
                if (!WatchIdentity.matchesAdvertisedName(name)) return@post
                val address = result.device.address
                val previous = targets[address]
                targets[address] = WatchTarget(
                    result.device, name, result.rssi, (previous?.sightings ?: 0) + 1
                )
                onTargets(targets.values.sortedByDescending { it.rssi })
                if (autoConnectScan && recognizedAddress == address && gatt == null) {
                    targets[address]?.let { connect(it) }
                }
            }
        }
        override fun onScanFailed(errorCode: Int) {
            handler.post {
                if (!WatchConnectionSafety.currentScan(scanner != null, scanGeneration, generation)) return@post
                stopScan()
                log("Bluetooth scan failed: code " + errorCode)
            }
        }
    }

    fun scan(autoConnect: Boolean = false) {
        if (gatt != null) {
            log("A watch connection already exists. Disconnect before scanning again.")
            return
        }
        if (scanner != null) {
            log("A scan is already in progress; wait for results.")
            return
        }
        targets.clear()
        onTargets(emptyList())
        if (adapter?.isEnabled != true) {
            log("Enable phone Bluetooth and scan again.")
            return
        }
        try {
            val s = adapter?.bluetoothLeScanner ?: error("No Bluetooth LE scanner")
            scanner = s
            autoConnectScan = autoConnect
            val generation = ++scanGeneration
            val cb = makeScanCallback(generation)
            scanCallback = cb
            val watchFilters = WatchIdentity.allowedNames.map {
                ScanFilter.Builder().setDeviceName(it).build()
            }
            s.startScan(watchFilters,
                ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(),
                cb
            )
            log("Scanning for T700 nearby (12 seconds).")
            handler.postDelayed({
                if (!WatchConnectionSafety.currentScan(scanner === s, scanGeneration, generation)) return@postDelayed
                val selected = if (autoConnectScan && gatt == null)
                    WatchConnectionSafety.autoTarget(recognizedAddress, targets.keys) else null
                val target = selected?.let { targets[it] }
                val automatic = autoConnectScan
                stopScan()
                if (target != null) connect(target)
                else if (automatic && targets.isNotEmpty()) log("Automatic connection paused: select your watch manually.")
                else if (automatic) log("No recognized watch found. Scan again when it is nearby.")
            }, 12_000)
        } catch (e: Exception) {
            stopScan()
            log("Scan error: " + e.javaClass.simpleName)
        }
    }

    fun stopScan() {
        ++scanGeneration
        autoConnectScan = false
        val oldScanner = scanner
        val oldCallback = scanCallback
        scanner = null
        scanCallback = null
        if (oldScanner != null && oldCallback != null) {
            try { oldScanner.stopScan(oldCallback) } catch (_: Exception) {}
        }
    }

    fun connect(target: WatchTarget) {
        if (!WatchIdentity.matchesAdvertisedName(target.name) ||
            targets[target.device.address]?.name != target.name
        ) {
            log("Connection denied: this is not a discovered T700 Pro Max.")
            return
        }
        if (gatt != null) {
            log("A watch connection already exists; disconnect before selecting another.")
            return
        }
        stopScan()
        disconnect()
        currentTargetAddress = target.device.address
        val thisSerial = serial
        autoTimeSyncAttempted = false
        autoTimeSubscriptionQueued = false
        observed.clear()
        counts.clear()
        publish(WatchState(connection = "Connecting to " + target.name,
            autoTimeSyncEnabled = autoTimeSyncEnabled))
        try {
            val connection = target.device.connectGatt(context, false, callback, BluetoothDevice.TRANSPORT_LE)
            if (connection == null) {
                disconnect()
                publish(WatchState(connection = "Connection failed to start",
                    autoTimeSyncEnabled = autoTimeSyncEnabled))
                return
            }
            gatt = connection
            handler.postDelayed({
                if (WatchConnectionSafety.connectionTimedOut(serial, thisSerial, state.connection)) {
                    log("Connection timed out. Disconnecting.")
                    disconnect()
                }
            }, 20_000)
        } catch (e: Exception) {
            log("Connect error: " + e.javaClass.simpleName)
            disconnect()
        }
    }

    private val callback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
            handler.post {
                if (gatt !== g) {
                    try { g.close() } catch (_: Exception) {}
                    return@post
                }
                if (status == BluetoothGatt.GATT_SUCCESS && newState == BluetoothProfile.STATE_CONNECTED) {
                    publish(state.copy(connection = "Discovering services"))
                    log("Connected to the selected watch.")
                    try {
                        if (!g.discoverServices()) {
                            log("Service discovery failed to start.")
                            disconnect()
                        }
                    } catch (e: Exception) {
                        log("Service discovery error: " + e.javaClass.simpleName)
                        disconnect()
                    }
                } else if (status != BluetoothGatt.GATT_SUCCESS || newState == BluetoothProfile.STATE_DISCONNECTED) {
                    log("Watch disconnected (GATT status " + status + ").")
                    disconnect()
                }
            }
        }

        override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
            handler.post {
                if (gatt !== g) return@post
                if (status == BluetoothGatt.GATT_SUCCESS) {
                    if (!WatchIdentity.matchesObservedGattProfile(
                            g.services.map { it.uuid.toString() }
                        )) {
                        log("Rejected: device does not expose this watch's verified BLE service profile.")
                        disconnect()
                        return@post
                    }
                    publish(state.copy(connection = "Connected", serviceCount = g.services.size))
                    log("Discovered " + g.services.size + " services. Reading battery and device information.")
                    refresh()
                } else {
                    log("Service discovery failed: GATT " + status)
                    disconnect()
                }
            }
        }

        override fun onCharacteristicRead(
            g: BluetoothGatt, ch: BluetoothGattCharacteristic, value: ByteArray, status: Int
        ) {
            handler.post { handleRead(g, ch, value, status) }
        }

        @Suppress("DEPRECATION")
        override fun onCharacteristicRead(g: BluetoothGatt, ch: BluetoothGattCharacteristic, status: Int) {
            if (Build.VERSION.SDK_INT < 33) {
                handler.post { handleRead(g, ch, ch.value ?: byteArrayOf(), status) }
            }
        }

        override fun onDescriptorWrite(g: BluetoothGatt, descriptor: BluetoothGattDescriptor, status: Int) {
            handler.post {
                val subscription = activeSubscription ?: return@post
                if (gatt !== g || subscription.descriptor !== descriptor) return@post
                clearTimeout()
                val channel = descriptor.characteristic.uuid.toString()
                if (status == BluetoothGatt.GATT_SUCCESS) {
                    publish(state.copy(
                        listening = state.listening || subscription.captureEvents,
                        uartListening = state.uartListening || channel == ProtocolSafety.VENDOR_UART_NOTIFY
                    ))
                    log("Observation enabled: " + channel)
                    if (!subscription.captureEvents) {
                        autoTimeSubscriptionQueued = false
                        log("Temporary UART acknowledgement subscription enabled for automatic time sync.")
                    }
                } else {
                    try { g.setCharacteristicNotification(descriptor.characteristic, false) } catch (_: Exception) {}
                    log("Observation refused: " + channel + " (GATT " + status + ")")
                    if (!subscription.captureEvents) {
                        autoTimeSubscriptionQueued = false
                        autoTimeSyncAttempted = true
                        log("Automatic time sync skipped; no clock command was sent.")
                    }
                }
                activeSubscription = null
                subscribeNext()
            }
        }

        override fun onCharacteristicWrite(g: BluetoothGatt, ch: BluetoothGattCharacteristic, status: Int) {
            handler.post {
                val dial = dialAttempt
                if (dial != null) {
                    if (gatt !== g || dial.characteristic !== ch) return@post
                    if (status != BluetoothGatt.GATT_SUCCESS) finishDial("Display request rejected by GATT")
                    else { dial.writeConfirmed = true; completeDial(dial) }
                    return@post
                }
                val activity = activitySummaryAttempt
                if (activity != null) {
                    if (gatt !== g || activity.characteristic !== ch) return@post
                    if (status != BluetoothGatt.GATT_SUCCESS) {
                        finishActivityRead("GATT write failed; watch data was not confirmed.")
                    } else {
                        activity.writeConfirmed = true
                        completeActivityRead(activity)
                    }
                    return@post
                }
                val alarms = alarmReadAttempt
                if (alarms != null) {
                    if (gatt !== g || alarms.characteristic !== ch) return@post
                    if (status != BluetoothGatt.GATT_SUCCESS) {
                        finishAlarmRead("GATT write failed; alarm data was not confirmed.")
                    } else {
                        alarms.writeConfirmed = true
                        completeAlarmRead(alarms)
                    }
                    return@post
                }
                val schedule = scheduleReadAttempt
                if (schedule != null) {
                    if (gatt !== g || schedule.characteristic !== ch) return@post
                    if (status != BluetoothGatt.GATT_SUCCESS) {
                        finishScheduleRead("GATT write failed; ${schedule.kind.label} state was not confirmed.")
                    } else {
                        schedule.writeConfirmed = true
                        completeScheduleRead(schedule)
                    }
                    return@post
                }
                val sedentary = sedentaryReadAttempt
                if (sedentary != null) {
                    if (gatt !== g || sedentary.characteristic !== ch) return@post
                    if (status != BluetoothGatt.GATT_SUCCESS) {
                        finishSedentaryRead("GATT write failed; reminder state was not confirmed.")
                    } else {
                        sedentary.writeConfirmed = true
                        completeSedentaryRead(sedentary)
                    }
                    return@post
                }
                val heartAuto = heartAutoReadAttempt
                if (heartAuto != null) {
                    if (gatt !== g || heartAuto.characteristic !== ch) return@post
                    if (status != BluetoothGatt.GATT_SUCCESS) {
                        finishHeartAutoRead("GATT write failed; monitoring state was not confirmed.")
                    } else {
                        heartAuto.writeConfirmed = true
                        completeHeartAutoRead(heartAuto)
                    }
                    return@post
                }
                val attempt = timeAttempt ?: return@post
                if (gatt !== g || attempt.characteristic !== ch) return@post
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    finishTime("GATT write failed (status $status); watch acceptance unknown.")
                    return@post
                }
                attempt.writeConfirmed = true
                completeTimeIfReady(attempt)
            }
        }

        override fun onCharacteristicChanged(
            g: BluetoothGatt, ch: BluetoothGattCharacteristic, value: ByteArray
        ) {
            handler.post { record(g, ch, value) }
        }

        @Suppress("DEPRECATION")
        override fun onCharacteristicChanged(g: BluetoothGatt, ch: BluetoothGattCharacteristic) {
            if (Build.VERSION.SDK_INT < 33) {
                handler.post { record(g, ch, ch.value ?: byteArrayOf()) }
            }
        }
    }

    private fun characteristic(serviceUuid: String, charUuid: String): BluetoothGattCharacteristic? {
        val service = gatt?.getService(UUID.fromString(serviceUuid)) ?: return null
        return service.getCharacteristic(UUID.fromString(charUuid))
    }

    fun refresh() {
        val g = gatt ?: run { log("Connect to the watch first."); return }
        if (state.connection != "Connected") {
            log("Wait for service discovery.")
            return
        }
        if (dialAttempt != null || timeAttempt != null || activitySummaryAttempt != null || alarmReadAttempt != null || scheduleReadAttempt != null || sedentaryReadAttempt != null || heartAutoReadAttempt != null || activeRead != null || reads.isNotEmpty() || activeSubscription != null || subscriptions.isNotEmpty()) {
            log("Bluetooth operation in progress; retry shortly.")
            return
        }
        // READ-only standard Bluetooth SIG characteristics observed on this watch.
        val targetsToRead = listOf(
            Triple(ProtocolSafety.BATTERY_SERVICE, ProtocolSafety.BATTERY_LEVEL, "Battery"),
            Triple(ProtocolSafety.INFO_SERVICE, "00002a29-0000-1000-8000-00805f9b34fb", "Manufacturer"),
            Triple(ProtocolSafety.INFO_SERVICE, "00002a26-0000-1000-8000-00805f9b34fb", "Firmware"),
            Triple(ProtocolSafety.INFO_SERVICE, "00002a27-0000-1000-8000-00805f9b34fb", "Hardware"),
            Triple(ProtocolSafety.INFO_SERVICE, "00002a24-0000-1000-8000-00805f9b34fb", "Model")
        )
        for ((service, char, label) in targetsToRead) {
            val candidate = characteristic(service, char) ?: continue
            if (candidate.properties and BluetoothGattCharacteristic.PROPERTY_READ == 0) continue
            val prohibited = BluetoothGattCharacteristic.PERMISSION_READ_ENCRYPTED or
                BluetoothGattCharacteristic.PERMISSION_READ_ENCRYPTED_MITM
            if (candidate.permissions and prohibited != 0) continue
            reads.addLast(ReadOp(label, candidate))
        }
        if (reads.isEmpty()) {
            log("No standard readable attributes found.")
            maybeAutoTimeSync()
        }
        else readNext(g)
    }

    private fun readNext(g: BluetoothGatt) {
        if (gatt !== g || activeRead != null) return
        val op = if (reads.isEmpty()) null else reads.removeFirst()
        if (op == null) {
            log("Standard watch information refreshed.")
            if (hasExactWatchIdentity()) {
                currentTargetAddress?.let { address ->
                    recognizedAddress = address
                    preferences.edit().putString("recognized_watch_address", address).apply()
                }
            }
            maybeAutoTimeSync()
            return
        }
        activeRead = op
        try {
            if (!g.readCharacteristic(op.ch)) {
                log("Read not started: " + op.label)
                activeRead = null
                handler.post { readNext(g) }
            } else {
                scheduleTimeout {
                    if (activeRead === op) {
                        log("Read timed out: " + op.label)
                        // A timed-out ATT operation may still be in flight: retire this GATT.
                        disconnect()
                    }
                }
            }
        } catch (e: Exception) {
            log("Read exception (" + op.label + "): " + e.javaClass.simpleName)
            activeRead = null
            handler.post { readNext(g) }
        }
    }

    private fun handleRead(g: BluetoothGatt, ch: BluetoothGattCharacteristic, bytes: ByteArray, status: Int) {
        val op = activeRead ?: return
        if (gatt !== g || op.ch !== ch) return
        clearTimeout()
        if (status == BluetoothGatt.GATT_SUCCESS) {
            if (op.label == "Battery") {
                val percent = ProtocolSafety.batteryPercent(bytes)
                if (percent != null) publish(state.copy(battery = percent))
                else log("Invalid battery value; not displayed.")
            } else {
                val value = bytes.toString(Charsets.UTF_8).trimEnd('\u0000').take(100)
                // Serial number is intentionally never read or exported.
                publish(state.copy(info = state.info + (op.label to value)))
            }
        } else {
            log("Read failed: " + op.label + " (GATT " + status + ")")
        }
        activeRead = null
        readNext(g)
    }

    /**
     * Requires an explicit UI tap after connection. Bluetooth CCCD descriptor is
     * standardized for temporary notification configuration (01 00); this does not
     * write watch settings, launch firmware modes, or transmit application commands.
     */
    fun observeWatchEvents() {
        val g = gatt ?: run { log("Connect to the watch first."); return }
        if (state.connection != "Connected") {
            log("Wait for service discovery.")
            return
        }
        if (state.listening) {
            log("Watch event observation is already active. Disconnect to stop.")
            return
        }
        if (dialAttempt != null || timeAttempt != null || activitySummaryAttempt != null || alarmReadAttempt != null || scheduleReadAttempt != null || sedentaryReadAttempt != null || heartAutoReadAttempt != null || activeRead != null || reads.isNotEmpty() || activeSubscription != null || subscriptions.isNotEmpty()) {
            log("Bluetooth operation in progress; retry shortly.")
            return
        }
        // Clock sync may already have configured the same UART notify CCCD.
        // The explicit observation action can reuse it without another descriptor write.
        if (state.uartListening) {
            publish(state.copy(listening = true))
            log("Watch event observation enabled using the existing UART subscription.")
        }
        val candidates = listOf(
            ProtocolSafety.BATTERY_SERVICE to ProtocolSafety.BATTERY_LEVEL,
            ProtocolSafety.VENDOR_UART_SERVICE to ProtocolSafety.VENDOR_UART_NOTIFY
        )
        for ((serviceId, charId) in candidates) {
            if (!ProtocolSafety.canObserve(serviceId, charId)) continue
            if (charId == ProtocolSafety.VENDOR_UART_NOTIFY && state.uartListening) continue
            val ch = characteristic(serviceId, charId) ?: continue
            if (ch.properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY == 0) continue
            val descriptor = ch.getDescriptor(UUID.fromString(ProtocolSafety.CCCD)) ?: continue
            subscriptions.addLast(SubscribeOp(ch, descriptor, captureEvents = true))
        }
        if (subscriptions.isEmpty()) {
            if (!state.listening) log("This connection exposes no approved watch notification channels.")
        }
        else {
            log("Enabling temporary CCCD subscriptions on " + subscriptions.size + " known watch channels.")
            subscribeNext()
        }
    }

    fun setAutoTimeSyncEnabled(enabled: Boolean) {
        autoTimeSyncEnabled = enabled
        preferences.edit().putBoolean("auto_time_sync", enabled).apply()
        publish(state.copy(autoTimeSyncEnabled = enabled))
        log(if (enabled) {
            "Automatic time sync enabled. It runs once after the exact watch identity is read."
        } else {
            "Automatic time sync disabled for future connections."
        })
        if (enabled) maybeAutoTimeSync()
    }

    private fun hasExactWatchIdentity(): Boolean =
        AutoTimeSyncPolicy.matchesExactWatchIdentity(state.info)

    private fun maybeAutoTimeSync() {
        val ready = AutoTimeSyncPolicy.shouldStart(
            enabled = autoTimeSyncEnabled,
            alreadyAttempted = autoTimeSyncAttempted,
            connected = state.connection == "Connected",
            exactWatchIdentity = hasExactWatchIdentity(),
            operationIdle = dialAttempt == null && timeAttempt == null && activitySummaryAttempt == null && alarmReadAttempt == null && scheduleReadAttempt == null && sedentaryReadAttempt == null && heartAutoReadAttempt == null && activeRead == null &&
                reads.isEmpty() && activeSubscription == null && subscriptions.isEmpty()
        )
        if (!ready) return

        if (!state.uartListening) {
            if (autoTimeSubscriptionQueued) return
            val ch = characteristic(ProtocolSafety.VENDOR_UART_SERVICE, ProtocolSafety.VENDOR_UART_NOTIFY)
            val descriptor = ch?.getDescriptor(UUID.fromString(ProtocolSafety.CCCD))
            if (ch == null || descriptor == null ||
                ch.properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY == 0) {
                autoTimeSyncAttempted = true
                log("Automatic time sync skipped; the verified UART acknowledgement channel is unavailable.")
                return
            }
            autoTimeSubscriptionQueued = true
            subscriptions.addLast(SubscribeOp(ch, descriptor, captureEvents = false))
            log("Preparing the T700 acknowledgement channel for one automatic time sync.")
            subscribeNext()
            return
        }

        autoTimeSyncAttempted = true
        sendWatchTime(automatic = true)
    }

    private fun subscribeNext() {
        val g = gatt ?: return
        if (activeSubscription != null) return
        val op = if (subscriptions.isEmpty()) null else subscriptions.removeFirst()
        if (op == null) {
            log("Notification setup complete.")
            maybeAutoTimeSync()
            return
        }
        activeSubscription = op
        try {
            val enabled = g.setCharacteristicNotification(op.ch, true)
            if (!enabled) {
                log("Android could not register local notification listener: " + op.ch.uuid)
                if (!op.captureEvents) {
                    autoTimeSubscriptionQueued = false
                    autoTimeSyncAttempted = true
                    log("Automatic time sync skipped; no clock command was sent.")
                }
                activeSubscription = null
                handler.post { if (gatt === g) subscribeNext() }
                return
            }
            val started = if (Build.VERSION.SDK_INT >= 33) {
                g.writeDescriptor(op.descriptor, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE) ==
                    BluetoothStatusCodes.SUCCESS
            } else {
                @Suppress("DEPRECATION")
                op.descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                @Suppress("DEPRECATION")
                g.writeDescriptor(op.descriptor)
            }
            if (!started) {
                try { g.setCharacteristicNotification(op.ch, false) } catch (_: Exception) {}
                log("CCCD subscription could not start: " + op.ch.uuid)
                if (!op.captureEvents) {
                    autoTimeSubscriptionQueued = false
                    autoTimeSyncAttempted = true
                    log("Automatic time sync skipped; no clock command was sent.")
                }
                activeSubscription = null
                handler.post { if (gatt === g) subscribeNext() }
            } else {
                scheduleTimeout {
                    if (activeSubscription === op) {
                        log("CCCD subscription timed out: " + op.ch.uuid)
                        // Do not overlap a potentially in-flight descriptor write.
                        disconnect()
                    }
                }
            }
        } catch (e: Exception) {
            try { g.setCharacteristicNotification(op.ch, false) } catch (_: Exception) {}
            log("CCCD subscription exception: " + e.javaClass.simpleName)
            if (!op.captureEvents) {
                autoTimeSubscriptionQueued = false
                autoTimeSyncAttempted = true
                log("Automatic time sync skipped; no clock command was sent.")
            }
            activeSubscription = null
            handler.post { if (gatt === g) subscribeNext() }
        }
    }

    /** One explicit normal time-setting action; no retries or implicit pairing. */
    fun testSetWatchTime() {
        if (state.connection != "Connected" || !state.uartListening || state.timeCommandSent ||
            state.timePending || !hasExactWatchIdentity() || dialAttempt != null || timeAttempt != null || activitySummaryAttempt != null || alarmReadAttempt != null || scheduleReadAttempt != null || sedentaryReadAttempt != null || heartAutoReadAttempt != null ||
            activeRead != null || reads.isNotEmpty() || activeSubscription != null || subscriptions.isNotEmpty()) {
            log("Time sync blocked: exact device identity, UART acknowledgement channel and idle connection required.")
            return
        }
        autoTimeSyncAttempted = true
        sendWatchTime(automatic = false)
    }

    private fun sendWatchTime(automatic: Boolean) {
        val g = gatt ?: return
        if (state.connection != "Connected" || !state.uartListening || state.timeCommandSent || state.timePending ||
            !hasExactWatchIdentity() || dialAttempt != null || timeAttempt != null || activitySummaryAttempt != null || alarmReadAttempt != null || scheduleReadAttempt != null || sedentaryReadAttempt != null || heartAutoReadAttempt != null || activeRead != null ||
            reads.isNotEmpty() || activeSubscription != null || subscriptions.isNotEmpty()) {
            log("Time sync blocked because the verified watch is busy or its ACK channel is unavailable.")
            return
        }
        val ch = characteristic(ProtocolSafety.VENDOR_UART_SERVICE,
            ProtocolSafety.VENDOR_UART_WRITE)
        if (ch == null || ch.properties and BluetoothGattCharacteristic.PROPERTY_WRITE == 0) {
            log("Time sync blocked: confirmed write-with-response endpoint required.")
            return
        }
        val bytes = try { FitProTimeCodec.encode(Instant.now(), ZoneId.systemDefault()) }
            catch (_: Exception) { log("Phone time outside supported range."); return }
        val attempt = TimeAttempt(ch)
        timeAttempt = attempt
        publish(state.copy(
            timePending = true,
            timeResult = if (automatic) "Automatic sync sent; awaiting watch ACK" else "Awaiting GATT result and watch ACK"
        ))
        log(if (automatic) "Sending one automatic local-time update to the verified T700."
            else "Sending one user-requested local-time update.")
        try {
            val started = if (Build.VERSION.SDK_INT >= 33) {
                g.writeCharacteristic(ch, bytes, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT) ==
                    BluetoothStatusCodes.SUCCESS
            } else {
                @Suppress("DEPRECATION")
                ch.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                @Suppress("DEPRECATION")
                ch.value = bytes
                @Suppress("DEPRECATION")
                g.writeCharacteristic(ch)
            }
            if (!started) {
                finishTime("Write not started; no acceptance confirmed.")
                return
            }
            publish(state.copy(timeCommandSent = true))
            scheduleTimeout {
                if (timeAttempt === attempt) {
                    finishTime("Timed out; watch acceptance unknown. Reconnect before retrying.")
                    disconnect()
                }
            }
        } catch (_: Exception) {
            finishTime("Write error; watch acceptance unknown.")
            disconnect()
        }
    }

    /** One opt-in read-only metadata request; no upload, acknowledgement write or retries. */
    fun requestDisplayInfo() {
        val g = gatt ?: return
        if (state.connection != "Connected" || !state.uartListening || state.dialResult != "Not requested" ||
            state.info["Manufacturer"] != "LY716" || state.info["Firmware"] != "V09708" ||
            state.info["Hardware"] != "01" || state.info["Model"] != "MI RC" ||
            timeAttempt != null || dialAttempt != null || activitySummaryAttempt != null || alarmReadAttempt != null || scheduleReadAttempt != null || sedentaryReadAttempt != null || heartAutoReadAttempt != null || activeRead != null || reads.isNotEmpty() ||
            activeSubscription != null || subscriptions.isNotEmpty()) {
            log("Display query blocked: exact identity, UART observation and idle connection required.")
            return
        }
        val ch = characteristic(ProtocolSafety.VENDOR_UART_SERVICE, ProtocolSafety.VENDOR_UART_WRITE)
        if (ch == null || ch.properties and BluetoothGattCharacteristic.PROPERTY_WRITE == 0) return
        val attempt = DialAttempt(ch)
        dialAttempt = attempt
        publish(state.copy(dialPending = true, dialResult = "Waiting for display metadata"))
        val data = FitProDialInfo.request()
        try {
            val started = if (Build.VERSION.SDK_INT >= 33) {
                g.writeCharacteristic(ch, data, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT) == BluetoothStatusCodes.SUCCESS
            } else {
                @Suppress("DEPRECATION")
                ch.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                @Suppress("DEPRECATION")
                ch.value = data
                @Suppress("DEPRECATION")
                g.writeCharacteristic(ch)
            }
            if (!started) { finishDial("Display query not started"); return }
            scheduleTimeout {
                if (dialAttempt === attempt) {
                    finishDial("No valid display reply; reconnect before any retry")
                    disconnect()
                }
            }
        } catch (_: Exception) { finishDial("Display query failed"); disconnect() }
    }

    /** One manual, read-only daily summary request per verified connection. */
    fun requestDailyActivitySummary() {
        val g = gatt ?: run { log("Connect to the watch first."); return }
        val idle = dialAttempt == null && timeAttempt == null && activitySummaryAttempt == null &&
            alarmReadAttempt == null && scheduleReadAttempt == null && sedentaryReadAttempt == null && heartAutoReadAttempt == null &&
            activeRead == null && reads.isEmpty() && activeSubscription == null && subscriptions.isEmpty()
        if (!FitProDailySummaryRequestPolicy.shouldStart(
                connected = state.connection == "Connected",
                exactWatchIdentity = hasExactWatchIdentity(),
                eventCaptureEnabled = state.listening,
                uartSubscribed = state.uartListening,
                alreadySent = state.activityReadAttempted,
                operationIdle = idle
            )) {
            log("Activity read blocked: verify this watch, enable temporary observation and wait for the connection to be idle.")
            return
        }
        val ch = characteristic(ProtocolSafety.VENDOR_UART_SERVICE, ProtocolSafety.VENDOR_UART_WRITE)
        if (ch == null || !ProtocolSafety.isKnownWriteEndpoint(ch.service.uuid.toString(), ch.uuid.toString()) ||
            ch.properties and BluetoothGattCharacteristic.PROPERTY_WRITE == 0) {
            log("Activity read blocked: verified normal UART write-with-response endpoint unavailable.")
            return
        }

        val attempt = ActivitySummaryAttempt(ch)
        activitySummaryAttempt = attempt
        publish(state.copy(
            activityReadPending = true,
            activityReadAttempted = true,
            activityReadResult = "Waiting for watch activity summary",
            dailySummary = null
        ))
        log("Sending one user-requested, read-only daily activity query.")
        val request = FitProDailySummaryCodec.request()
        try {
            val started = if (Build.VERSION.SDK_INT >= 33) {
                g.writeCharacteristic(ch, request, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT) ==
                    BluetoothStatusCodes.SUCCESS
            } else {
                @Suppress("DEPRECATION")
                ch.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                @Suppress("DEPRECATION")
                ch.value = request
                @Suppress("DEPRECATION")
                g.writeCharacteristic(ch)
            }
            if (!started) {
                finishActivityRead("GATT did not start the read. Reconnect before another attempt.")
                return
            }
            scheduleTimeout {
                if (activitySummaryAttempt === attempt) {
                    if (attempt.writeConfirmed) {
                        finishActivityRead("No valid watch response within 5 seconds; no retry was sent.")
                    } else {
                        finishActivityRead("GATT write timed out; reconnect before retrying.")
                        disconnect()
                    }
                }
            }
        } catch (_: Exception) {
            finishActivityRead("GATT read request failed; reconnect before another attempt.")
            disconnect()
        }
    }

    private fun completeActivityRead(attempt: ActivitySummaryAttempt) {
        val summary = attempt.summary ?: return
        if (!attempt.writeConfirmed) return
        publish(state.copy(dailySummary = summary))
        finishActivityRead("Watch response received. Compare the candidate values with its fitness screen.")
    }

    private fun finishActivityRead(result: String) {
        clearTimeout()
        activitySummaryAttempt = null
        publish(state.copy(activityReadPending = false, activityReadResult = result))
        log(result)
    }

    /** One manual read of the existing alarm list; create/edit/delete commands are not implemented. */
    fun requestAlarmList() {
        val g = gatt ?: run { log("Connect to the watch first."); return }
        val idle = dialAttempt == null && timeAttempt == null && activitySummaryAttempt == null &&
            alarmReadAttempt == null && scheduleReadAttempt == null && sedentaryReadAttempt == null && heartAutoReadAttempt == null && activeRead == null && reads.isEmpty() &&
            activeSubscription == null && subscriptions.isEmpty()
        if (!FitProAlarmRequestPolicy.shouldStart(
                connected = state.connection == "Connected",
                exactWatchIdentity = hasExactWatchIdentity(),
                eventCaptureEnabled = state.listening,
                uartSubscribed = state.uartListening,
                alreadySent = state.alarmReadAttempted,
                operationIdle = idle
            )) {
            log("Alarm read blocked: verify the watch, enable temporary observation, and wait for the connection to be idle.")
            return
        }
        val ch = characteristic(ProtocolSafety.VENDOR_UART_SERVICE, ProtocolSafety.VENDOR_UART_WRITE)
        if (ch == null || !ProtocolSafety.isKnownWriteEndpoint(ch.service.uuid.toString(), ch.uuid.toString()) ||
            ch.properties and BluetoothGattCharacteristic.PROPERTY_WRITE == 0) {
            log("Alarm read blocked: verified normal UART write-with-response endpoint unavailable.")
            return
        }

        val attempt = AlarmReadAttempt(ch)
        alarmReadAttempt = attempt
        publish(state.copy(
            alarmReadPending = true,
            alarmReadAttempted = true,
            alarmReadResult = "Waiting for the watch alarm-list response",
            alarmRecords = null
        ))
        log("Sending one user-requested alarm-list read. No alarm settings will be changed.")
        val request = FitProAlarmCodec.request()
        try {
            val started = if (Build.VERSION.SDK_INT >= 33) {
                g.writeCharacteristic(ch, request, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT) ==
                    BluetoothStatusCodes.SUCCESS
            } else {
                @Suppress("DEPRECATION")
                ch.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                @Suppress("DEPRECATION")
                ch.value = request
                @Suppress("DEPRECATION")
                g.writeCharacteristic(ch)
            }
            if (!started) {
                finishAlarmRead("GATT did not start the alarm-list read. Reconnect before another attempt.")
                return
            }
            scheduleTimeout {
                if (alarmReadAttempt === attempt) {
                    if (attempt.writeConfirmed) {
                        finishAlarmRead("No valid alarm-list response within 5 seconds; no retry was sent.")
                    } else {
                        finishAlarmRead("GATT write timed out; reconnect before retrying.")
                        disconnect()
                    }
                }
            }
        } catch (_: Exception) {
            finishAlarmRead("Alarm-list request failed; reconnect before another attempt.")
            disconnect()
        }
    }

    private fun completeAlarmRead(attempt: AlarmReadAttempt) {
        val records = attempt.records ?: return
        if (!attempt.writeConfirmed) return
        publish(state.copy(alarmRecords = records))
        val result = if (records.isEmpty()) {
            "Watch returned an empty alarm list. Compare with the watch before treating it as confirmed."
        } else {
            "Watch returned ${records.size} alarm record(s). Compare them with the watch; repeat-day mask semantics are unverified."
        }
        finishAlarmRead(result)
    }

    private fun finishAlarmRead(result: String) {
        clearTimeout()
        alarmReadAttempt = null
        publish(state.copy(alarmReadPending = false, alarmReadResult = result))
        log(result)
    }

    /** One explicit read-only schedule query; setting writes are never exposed. */
    fun requestWakeSchedule() = requestScheduleSetting(FitProScheduleSettingCodec.Kind.RAISE_TO_WAKE)

    fun requestDoNotDisturbSchedule() = requestScheduleSetting(FitProScheduleSettingCodec.Kind.DO_NOT_DISTURB)

    private fun requestScheduleSetting(kind: FitProScheduleSettingCodec.Kind) {
        val g = gatt ?: run { log("Connect to the watch first."); return }
        val idle = dialAttempt == null && timeAttempt == null && activitySummaryAttempt == null &&
            alarmReadAttempt == null && scheduleReadAttempt == null && sedentaryReadAttempt == null && heartAutoReadAttempt == null && activeRead == null && reads.isEmpty() &&
            activeSubscription == null && subscriptions.isEmpty()
        val alreadySent = when (kind) {
            FitProScheduleSettingCodec.Kind.RAISE_TO_WAKE -> state.wakeReadAttempted
            FitProScheduleSettingCodec.Kind.DO_NOT_DISTURB -> state.disturbReadAttempted
        }
        if (!FitProScheduleSettingRequestPolicy.shouldStart(
                connected = state.connection == "Connected",
                exactWatchIdentity = hasExactWatchIdentity(),
                eventCaptureEnabled = state.listening,
                uartSubscribed = state.uartListening,
                alreadySent = alreadySent,
                operationIdle = idle
            )) {
            log("${kind.label} read blocked: verify the watch, enable temporary observation, and wait for the connection to be idle.")
            return
        }
        val ch = characteristic(ProtocolSafety.VENDOR_UART_SERVICE, ProtocolSafety.VENDOR_UART_WRITE)
        if (ch == null || !ProtocolSafety.isKnownWriteEndpoint(ch.service.uuid.toString(), ch.uuid.toString()) ||
            ch.properties and BluetoothGattCharacteristic.PROPERTY_WRITE == 0) {
            log("${kind.label} read blocked: verified normal UART write-with-response endpoint unavailable.")
            return
        }
        val attempt = ScheduleReadAttempt(ch, kind)
        scheduleReadAttempt = attempt
        publish(if (kind == FitProScheduleSettingCodec.Kind.RAISE_TO_WAKE) state.copy(
            wakeReadPending = true,
            wakeReadAttempted = true,
            wakeReadResult = "Waiting for the read-only raise-to-wake response",
            wakeSchedule = null
        ) else state.copy(
            disturbReadPending = true,
            disturbReadAttempted = true,
            disturbReadResult = "Waiting for the read-only Do Not Disturb response",
            disturbSchedule = null
        ))
        log("Sending one user-requested read of ${kind.label} state. No setting will be changed.")
        try {
            val request = FitProScheduleSettingCodec.request(kind)
            val started = if (Build.VERSION.SDK_INT >= 33) {
                g.writeCharacteristic(ch, request, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT) ==
                    BluetoothStatusCodes.SUCCESS
            } else {
                @Suppress("DEPRECATION")
                ch.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                @Suppress("DEPRECATION")
                ch.value = request
                @Suppress("DEPRECATION")
                g.writeCharacteristic(ch)
            }
            if (!started) {
                finishScheduleRead("GATT did not start the ${kind.label} read. Reconnect before another attempt.")
                return
            }
            scheduleTimeout {
                if (scheduleReadAttempt === attempt) {
                    if (attempt.writeConfirmed) {
                        finishScheduleRead("No valid ${kind.label} response within 5 seconds; no retry was sent.")
                    } else {
                        finishScheduleRead("GATT write timed out; reconnect before retrying.")
                        disconnect()
                    }
                }
            }
        } catch (_: Exception) {
            finishScheduleRead("${kind.label} read failed; reconnect before another attempt.")
            disconnect()
        }
    }

    private fun completeScheduleRead(attempt: ScheduleReadAttempt) {
        val schedule = attempt.schedule ?: return
        if (!attempt.writeConfirmed) return
        if (attempt.kind == FitProScheduleSettingCodec.Kind.RAISE_TO_WAKE) {
            publish(state.copy(wakeSchedule = schedule))
        } else {
            publish(state.copy(disturbSchedule = schedule))
        }
        finishScheduleRead("Watch returned a ${attempt.kind.label} schedule. Compare it with the setting on the watch.")
    }

    private fun finishScheduleRead(result: String) {
        clearTimeout()
        scheduleReadAttempt = null
        if (state.wakeReadPending) publish(state.copy(wakeReadPending = false, wakeReadResult = result))
        else publish(state.copy(disturbReadPending = false, disturbReadResult = result))
        log(result)
    }

    /** One manual, read-only sedentary reminder query per exact verified connection. */
    fun requestSedentaryReminder() {
        val g = gatt ?: run { log("Connect to the watch first."); return }
        val idle = dialAttempt == null && timeAttempt == null && activitySummaryAttempt == null &&
            alarmReadAttempt == null && scheduleReadAttempt == null && sedentaryReadAttempt == null && heartAutoReadAttempt == null &&
            activeRead == null && reads.isEmpty() && activeSubscription == null && subscriptions.isEmpty()
        if (!FitProSedentaryReminderRequestPolicy.shouldStart(
                connected = state.connection == "Connected",
                exactWatchIdentity = hasExactWatchIdentity(),
                eventCaptureEnabled = state.listening,
                uartSubscribed = state.uartListening,
                alreadySent = state.sedentaryReadAttempted,
                operationIdle = idle
            )) {
            log("Sedentary reminder read blocked: verify the watch, enable temporary observation, and wait for the connection to be idle.")
            return
        }
        val ch = characteristic(ProtocolSafety.VENDOR_UART_SERVICE, ProtocolSafety.VENDOR_UART_WRITE)
        if (ch == null || !ProtocolSafety.isKnownWriteEndpoint(ch.service.uuid.toString(), ch.uuid.toString()) ||
            ch.properties and BluetoothGattCharacteristic.PROPERTY_WRITE == 0) {
            log("Sedentary reminder read blocked: verified normal UART write-with-response endpoint unavailable.")
            return
        }
        val attempt = SedentaryReadAttempt(ch)
        sedentaryReadAttempt = attempt
        publish(state.copy(
            sedentaryReadPending = true,
            sedentaryReadAttempted = true,
            sedentaryReadResult = "Waiting for the read-only sedentary reminder response",
            sedentaryReminder = null
        ))
        log("Sending one user-requested sedentary reminder settings read. No setting will be changed.")
        try {
            val request = FitProSedentaryReminderCodec.request()
            val started = if (Build.VERSION.SDK_INT >= 33) {
                g.writeCharacteristic(ch, request, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT) ==
                    BluetoothStatusCodes.SUCCESS
            } else {
                @Suppress("DEPRECATION")
                ch.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                @Suppress("DEPRECATION")
                ch.value = request
                @Suppress("DEPRECATION")
                g.writeCharacteristic(ch)
            }
            if (!started) {
                finishSedentaryRead("GATT did not start the read. Reconnect before another attempt.")
                return
            }
            scheduleTimeout {
                if (sedentaryReadAttempt === attempt) {
                    if (attempt.writeConfirmed) {
                        finishSedentaryRead("No valid sedentary reminder response within 5 seconds; no retry was sent.")
                    } else {
                        finishSedentaryRead("GATT write timed out; reconnect before retrying.")
                        disconnect()
                    }
                }
            }
        } catch (_: Exception) {
            finishSedentaryRead("Sedentary reminder read failed; reconnect before another attempt.")
            disconnect()
        }
    }

    private fun completeSedentaryRead(attempt: SedentaryReadAttempt) {
        val reminder = attempt.reminder ?: return
        if (!attempt.writeConfirmed) return
        publish(state.copy(sedentaryReminder = reminder))
        finishSedentaryRead("Watch returned sedentary reminder settings. Compare each value with the watch before treating them as confirmed.")
    }

    private fun finishSedentaryRead(result: String) {
        clearTimeout()
        sedentaryReadAttempt = null
        publish(state.copy(sedentaryReadPending = false, sedentaryReadResult = result))
        log(result)
    }

    /** One explicit configuration read; this does not start a heart-rate measurement. */
    fun requestHeartAutoSettings() {
        val g = gatt ?: run { log("Connect to the watch first."); return }
        val idle = dialAttempt == null && timeAttempt == null && activitySummaryAttempt == null &&
            alarmReadAttempt == null && scheduleReadAttempt == null && sedentaryReadAttempt == null &&
            heartAutoReadAttempt == null && activeRead == null && reads.isEmpty() &&
            activeSubscription == null && subscriptions.isEmpty()
        if (!FitProHeartAutoSettingRequestPolicy.shouldStart(
                connected = state.connection == "Connected",
                exactWatchIdentity = hasExactWatchIdentity(),
                eventCaptureEnabled = state.listening,
                uartSubscribed = state.uartListening,
                alreadySent = state.heartAutoReadAttempted,
                operationIdle = idle
            )) {
            log("Heart-rate monitoring settings read blocked: verify the watch, enable temporary observation and wait for the connection to be idle.")
            return
        }
        val ch = characteristic(ProtocolSafety.VENDOR_UART_SERVICE, ProtocolSafety.VENDOR_UART_WRITE)
        if (ch == null || !ProtocolSafety.isKnownWriteEndpoint(ch.service.uuid.toString(), ch.uuid.toString()) ||
            ch.properties and BluetoothGattCharacteristic.PROPERTY_WRITE == 0) {
            log("Heart-rate settings read blocked: verified normal UART write-with-response endpoint unavailable.")
            return
        }
        val attempt = HeartAutoReadAttempt(ch)
        heartAutoReadAttempt = attempt
        publish(state.copy(
            heartAutoReadPending = true,
            heartAutoReadAttempted = true,
            heartAutoReadResult = "Waiting for the read-only monitoring settings response",
            heartAutoSettings = null
        ))
        log("Sending one user-requested read of automatic heart-rate monitoring settings. No measurement or setting change is started.")
        try {
            val request = FitProHeartAutoSettingCodec.request()
            val started = if (Build.VERSION.SDK_INT >= 33) {
                g.writeCharacteristic(ch, request, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT) ==
                    BluetoothStatusCodes.SUCCESS
            } else {
                @Suppress("DEPRECATION")
                ch.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                @Suppress("DEPRECATION")
                ch.value = request
                @Suppress("DEPRECATION")
                g.writeCharacteristic(ch)
            }
            if (!started) {
                finishHeartAutoRead("GATT did not start the settings read. Reconnect before another attempt.")
                return
            }
            scheduleTimeout {
                if (heartAutoReadAttempt === attempt) {
                    if (attempt.writeConfirmed) {
                        finishHeartAutoRead("No valid monitoring settings response within 5 seconds; no retry was sent.")
                    } else {
                        finishHeartAutoRead("GATT write timed out; reconnect before retrying.")
                        disconnect()
                    }
                }
            }
        } catch (_: Exception) {
            finishHeartAutoRead("Monitoring settings read failed; reconnect before another attempt.")
            disconnect()
        }
    }

    private fun completeHeartAutoRead(attempt: HeartAutoReadAttempt) {
        val settings = attempt.settings ?: return
        if (!attempt.writeConfirmed) return
        publish(state.copy(heartAutoSettings = settings))
        finishHeartAutoRead("Watch returned automatic heart-rate monitoring settings. Compare with its setting screen before treating them as confirmed.")
    }

    private fun finishHeartAutoRead(result: String) {
        clearTimeout()
        heartAutoReadAttempt = null
        publish(state.copy(heartAutoReadPending = false, heartAutoReadResult = result))
        log(result)
    }

    private fun completeDial(attempt: DialAttempt) {
        val info = attempt.info ?: return
        if (!attempt.writeConfirmed) return
        publish(state.copy(dialWidth = info.width, dialHeight = info.height, dialInfo = info))
        finishDial("Watch reported ${info.width} × ${info.height} pixels; ${info.mainModel}/${info.watchModel}, algorithm ${info.algorithm}")
    }

    private fun finishDial(result: String) {
        clearTimeout()
        dialAttempt = null
        publish(state.copy(dialPending = false, dialResult = result))
        log(result)
        maybeAutoTimeSync()
    }

    private fun completeTimeIfReady(attempt: TimeAttempt) {
        if (!attempt.writeConfirmed) return
        when (attempt.ack) {
            FitProTimeCodec.Ack.ACCEPTED -> finishTime("Watch ACK received. Check the displayed time to confirm.")
            FitProTimeCodec.Ack.REJECTED -> finishTime("Watch reported rejection.")
            null -> Unit
        }
    }

    private fun finishTime(result: String) {
        clearTimeout()
        timeAttempt = null
        publish(state.copy(timePending = false, timeResult = result))
        log(result)
    }

    private fun record(g: BluetoothGatt, ch: BluetoothGattCharacteristic, value: ByteArray) {
        if (gatt !== g) return
        val serviceUuid = ch.service?.uuid?.toString() ?: return
        val uuid = ch.uuid.toString()
        if (!ProtocolSafety.canObserve(serviceUuid, uuid)) return
        if (serviceUuid == ProtocolSafety.VENDOR_UART_SERVICE && uuid == ProtocolSafety.VENDOR_UART_NOTIFY) {
            val dial = dialAttempt
            if (dial != null && dial.info == null) {
                dial.info = dial.reply.accept(value)
                completeDial(dial)
            }
            val attempt = timeAttempt
            if (attempt != null && attempt.ack == null) {
                attempt.ack = FitProTimeCodec.parseAck(value)
                completeTimeIfReady(attempt)
            }
            val summaryAttempt = activitySummaryAttempt
            val summary = FitProDailySummaryCodec.parse(value)
            if (summaryAttempt != null && summary != null && summaryAttempt.summary == null) {
                summaryAttempt.summary = summary
                completeActivityRead(summaryAttempt)
            }
            val alarmAttempt = alarmReadAttempt
            if (alarmAttempt != null && alarmAttempt.records == null) {
                val frame = FitProAlarmCodec.append(alarmAttempt.responseBytes, value)
                if (frame != null) {
                    alarmAttempt.responseBytes = frame
                    alarmAttempt.records = FitProAlarmCodec.parse(frame)
                    completeAlarmRead(alarmAttempt)
                } else if (value.isNotEmpty() && value[0] == 0xcd.toByte()) {
                    alarmAttempt.responseBytes = value.copyOf()
                } else if (alarmAttempt.responseBytes.isNotEmpty()) {
                    val combined = FitProAlarmCodec.append(alarmAttempt.responseBytes, value)
                    if (combined != null) {
                        alarmAttempt.responseBytes = combined
                        alarmAttempt.records = FitProAlarmCodec.parse(combined)
                        completeAlarmRead(alarmAttempt)
                    } else {
                        alarmAttempt.responseBytes = byteArrayOf()
                    }
                }
            }
            val wakeAttempt = scheduleReadAttempt
            if (wakeAttempt != null && wakeAttempt.schedule == null) {
                val frame = FitProScheduleSettingCodec.append(wakeAttempt.responseBytes, value, wakeAttempt.kind)
                if (frame != null) {
                    wakeAttempt.responseBytes = frame
                    wakeAttempt.schedule = FitProScheduleSettingCodec.parse(frame, wakeAttempt.kind)
                    completeScheduleRead(wakeAttempt)
                } else if (value.isNotEmpty() && value[0] == 0xcd.toByte()) {
                    wakeAttempt.responseBytes = value.copyOf()
                } else if (wakeAttempt.responseBytes.isNotEmpty()) {
                    val combined = FitProScheduleSettingCodec.append(wakeAttempt.responseBytes, value, wakeAttempt.kind)
                    if (combined != null) {
                        wakeAttempt.responseBytes = combined
                        wakeAttempt.schedule = FitProScheduleSettingCodec.parse(combined, wakeAttempt.kind)
                        completeScheduleRead(wakeAttempt)
                    } else {
                        wakeAttempt.responseBytes = byteArrayOf()
                    }
                }
            }
            val sedentaryAttempt = sedentaryReadAttempt
            if (sedentaryAttempt != null && sedentaryAttempt.reminder == null) {
                val frame = FitProSedentaryReminderCodec.append(sedentaryAttempt.responseBytes, value)
                if (frame != null) {
                    sedentaryAttempt.responseBytes = frame
                    sedentaryAttempt.reminder = FitProSedentaryReminderCodec.parse(frame)
                    completeSedentaryRead(sedentaryAttempt)
                } else if (value.isNotEmpty() && value[0] == 0xcd.toByte()) {
                    sedentaryAttempt.responseBytes = value.copyOf()
                } else if (sedentaryAttempt.responseBytes.isNotEmpty()) {
                    val combined = FitProSedentaryReminderCodec.append(sedentaryAttempt.responseBytes, value)
                    if (combined != null) {
                        sedentaryAttempt.responseBytes = combined
                        sedentaryAttempt.reminder = FitProSedentaryReminderCodec.parse(combined)
                        completeSedentaryRead(sedentaryAttempt)
                    } else {
                        sedentaryAttempt.responseBytes = byteArrayOf()
                    }
                }
            }
            val heartAutoAttempt = heartAutoReadAttempt
            if (heartAutoAttempt != null && heartAutoAttempt.settings == null) {
                val frame = FitProHeartAutoSettingCodec.append(heartAutoAttempt.responseBytes, value)
                if (frame != null) {
                    heartAutoAttempt.responseBytes = frame
                    heartAutoAttempt.settings = FitProHeartAutoSettingCodec.parse(frame)
                    completeHeartAutoRead(heartAutoAttempt)
                } else if (value.isNotEmpty() && value[0] == 0xcd.toByte()) {
                    heartAutoAttempt.responseBytes = value.copyOf()
                } else if (heartAutoAttempt.responseBytes.isNotEmpty()) {
                    val combined = FitProHeartAutoSettingCodec.append(heartAutoAttempt.responseBytes, value)
                    if (combined != null) {
                        heartAutoAttempt.responseBytes = combined
                        heartAutoAttempt.settings = FitProHeartAutoSettingCodec.parse(combined)
                        completeHeartAutoRead(heartAutoAttempt)
                    } else {
                        heartAutoAttempt.responseBytes = byteArrayOf()
                    }
                }
            }
        }
        // Auto sync subscribes only for its response. It never adds raw events to
        // diagnostics unless the user separately enabled event capture.
        if (!state.listening) return
        counts[uuid] = (counts[uuid] ?: 0) + 1
        if (observed.size >= 256) observed.removeAt(0)
        // Exact watch-origin bytes remain local in RAM. Raw export requires a separate UI toggle.
        observed.add(WatchEvent(System.currentTimeMillis(), uuid, value.copyOf(minOf(value.size, 512))))
        val count = state.totalEvents + 1
        var battery = state.battery
        if (serviceUuid.equals(ProtocolSafety.BATTERY_SERVICE, ignoreCase = true)) {
            battery = ProtocolSafety.batteryPercent(value) ?: battery
        }
        val dailySummary = if (serviceUuid == ProtocolSafety.VENDOR_UART_SERVICE &&
            uuid == ProtocolSafety.VENDOR_UART_NOTIFY
        ) FitProDailySummaryCodec.parse(value) ?: state.dailySummary else state.dailySummary
        publish(state.copy(
            totalEvents = count,
            packetCounts = counts.toMap(),
            battery = battery,
            dailySummary = dailySummary
        ))
    }

    private fun scheduleTimeout(action: () -> Unit) {
        clearTimeout()
        val r = Runnable { operationTimeout = null; action() }
        operationTimeout = r
        handler.postDelayed(r, 5_000)
    }

    private fun clearTimeout() {
        operationTimeout?.let(handler::removeCallbacks)
        operationTimeout = null
    }

    fun disconnect() {
        stopScan()
        if (dialAttempt != null) finishDial("Disconnected; display information unavailable")
        if (activitySummaryAttempt != null) finishActivityRead("Disconnected before activity response was received.")
        if (alarmReadAttempt != null) finishAlarmRead("Disconnected before alarm-list response was received.")
        if (scheduleReadAttempt != null) finishScheduleRead("Disconnected before ${scheduleReadAttempt?.kind?.label} response was received.")
        if (sedentaryReadAttempt != null) finishSedentaryRead("Disconnected before sedentary reminder response was received.")
        if (heartAutoReadAttempt != null) finishHeartAutoRead("Disconnected before monitoring settings response was received.")
        if (timeAttempt != null) finishTime("Disconnected; watch acceptance unknown.")
        serial++
        clearTimeout()
        reads.clear()
        subscriptions.clear()
        activeRead = null
        activeSubscription = null
        val old = gatt
        gatt = null
        currentTargetAddress = null
        if (old != null) {
            try { old.disconnect() } catch (_: Exception) {}
            try { old.close() } catch (_: Exception) {}
        }
        publish(state.copy(
            connection = "Disconnected",
            listening = false,
            uartListening = false,
            timePending = false,
            dialPending = false,
            dailySummary = null,
            alarmRecords = null,
            wakeSchedule = null,
            disturbSchedule = null,
            sedentaryReminder = null,
            heartAutoSettings = null
        ))
    }

    fun close() = disconnect()
}
