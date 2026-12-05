package io.github.batmancpu.watchcompanion

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.content.ClipData
import android.content.ClipboardManager
import android.graphics.Bitmap
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class ActiveExperiment(
    val label: String, val startedMs: Long, val watchBefore: Int
)
data class ExperimentResult(
    val label: String, val startedMs: Long, val endedMs: Long,
    val watchEvents: Int
)

private enum class CompanionDestination(val title: String) {
    WATCH("Watch"),
    HEALTH("Health"),
    CUSTOMIZE("Customize"),
    SETTINGS("Settings")
}

/** Physical watch test suite; no unverified vendor transmit commands. */
class CompanionActivity : ComponentActivity() {
    private lateinit var client: WatchBleClient
    private var targets by mutableStateOf<List<WatchTarget>>(emptyList())
    private var watch by mutableStateOf(WatchState())
    private var includeWatchPayloads by mutableStateOf(false)
    private var status by mutableStateOf("Ready. Watch operations require verified, deliberate actions.")
    private val messages = mutableStateListOf<String>()
    private var deferredAction: (() -> Unit)? = null
    private var activeExperiment by mutableStateOf<ActiveExperiment?>(null)
    private val results = mutableStateListOf<ExperimentResult>()
    private var faceBitmap by mutableStateOf<Bitmap?>(null)
    private var faceCrop by mutableStateOf(FaceCrop())
    private var imageLoading by mutableStateOf(false)
    private var imageGeneration = 0
    private var faceSource by mutableStateOf<FaceSource?>(null)
    private var localWallpaperName by mutableStateOf<String?>(null)
    private val faceWidth get() = (watch.dialWidth ?: FaceLab.PREVIEW_WIDTH).toString()
    private val faceHeight get() = (watch.dialHeight ?: FaceLab.PREVIEW_HEIGHT).toString()
    private val appVersion by lazy { packageManager.getPackageInfo(packageName, 0).versionName ?: "unknown" }
    private var phoneClock by mutableStateOf("Not checked yet")
    private var appearance by mutableStateOf(PhoneAppearance.SYSTEM)
    private var reducedMotion by mutableStateOf(false)
    private var opticalGlass by mutableStateOf(true)
    private var autoConnectOnLaunch by mutableStateOf(true)
    private val appearancePrefs by lazy { getSharedPreferences("brrwatch_phone_appearance", MODE_PRIVATE) }

    private fun setPhoneAppearance(value: PhoneAppearance) {
        appearance = value
        appearancePrefs.edit().putString("theme", value.name).apply()
    }

    private fun setPhoneReducedMotion(value: Boolean) {
        reducedMotion = value
        appearancePrefs.edit().putBoolean("reduced_motion", value).apply()
    }

    private fun setPhoneOpticalGlass(value: Boolean) {
        opticalGlass = value
        appearancePrefs.edit().putBoolean("optical_glass", value).apply()
    }

    private val permissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        val action = deferredAction
        deferredAction = null
        if (hasPermissions()) action?.invoke()
        else note("Grant Nearby Devices permission to communicate with the watch.")
    }
    private val enableBluetooth = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (bluetoothOn()) withPermissions { client.scan() }
        else note("Phone Bluetooth remains OFF. Enable it and scan again.")
    }
    private val save = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri -> if (uri != null) export(uri) }
    private val chooseFace = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val generation = ++imageGeneration
            imageLoading = true
            Thread {
                try {
                    val decoded = FaceLab.decode(contentResolver, uri)
                    runOnUiThread {
                        if (generation != imageGeneration || isDestroyed) { decoded.recycle(); return@runOnUiThread }
                        faceBitmap = decoded
                        localWallpaperName = "Imported photo"
                        faceSource = FaceSource(decoded.width, decoded.height)
                        faceCrop = FaceCrop()
                        imageLoading = false
                        note("Image selected. Nothing sent to watch.")
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        if (generation == imageGeneration && !isDestroyed) {
                            imageLoading = false
                            note("Image load failed: " + e.javaClass.simpleName)
                        }
                    }
                }
            }.start()
        }
    }
    private val saveFace = registerForActivityResult(
        ActivityResultContracts.CreateDocument("image/png")
    ) { uri -> if (uri != null) exportFace(uri) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        client = WatchBleClient(this, { targets = it }, { watch = it }, ::note)
        watch = client.snapshot()
        appearance = PhoneAppearance.values().firstOrNull {
            it.name == appearancePrefs.getString("theme", null)
        } ?: PhoneAppearance.SYSTEM
        reducedMotion = appearancePrefs.getBoolean("reduced_motion", false)
        opticalGlass = appearancePrefs.getBoolean("optical_glass", true)
        autoConnectOnLaunch = appearancePrefs.getBoolean("auto_connect_on_launch", true)
        setContent { BRLiquidTheme(appearance, reducedMotion) { CompanionScreen() } }
        if (autoConnectOnLaunch && savedInstanceState == null) withPermissions {
            if (!autoConnectOnLaunch || isDestroyed) return@withPermissions
            if (bluetoothOn()) client.scan(autoConnect = true)
            else note("Bluetooth is off. Enable it and scan for your watch.")
        }
    }
    private fun permissionList(): Array<String> =
        if (Build.VERSION.SDK_INT >= 31) arrayOf(
            Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT
        ) else arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
    private fun hasPermissions() =
        permissionList().all { checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }
    private fun withPermissions(action: () -> Unit) {
        if (hasPermissions()) action()
        else { deferredAction = action; permissions.launch(permissionList()) }
    }
    private fun bluetoothOn(): Boolean = try {
        (getSystemService(BLUETOOTH_SERVICE) as BluetoothManager).adapter?.isEnabled == true
    } catch (_: Exception) { false }
    private fun startScan() = withPermissions {
        if (bluetoothOn()) client.scan()
        else enableBluetooth.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
    }
    private fun note(line: String) {
        status = line
        messages.add(SimpleDateFormat("HH:mm:ss", Locale.US).format(Date()) + " " + line)
        if (messages.size > 180) messages.removeAt(0)
    }

    private fun startTest(label: String) {
        if (activeExperiment != null) { note("Finish the existing test first."); return }
        activeExperiment = ActiveExperiment(
            label, System.currentTimeMillis(),
            client.snapshot().totalEvents
        )
        note("Test started: " + label + ". Perform normal action then finish.")
    }
    private fun finishTest() {
        val active = activeExperiment ?: return
        val w = (client.snapshot().totalEvents - active.watchBefore).coerceAtLeast(0)
        results.add(ExperimentResult(active.label, active.startedMs, System.currentTimeMillis(), w))
        activeExperiment = null
        note("Recorded: " + active.label + " / watch-origin packets " + w)
    }

    private fun selectLocalWallpaper(preset: LocalWallpaper) {
        if (imageLoading) return
        val bitmap = LocalWallpaperArt.create(preset)
        faceBitmap = bitmap
        faceSource = FaceSource(bitmap.width, bitmap.height)
        faceCrop = FaceCrop()
        localWallpaperName = preset.title
        note("Local wallpaper selected. Nothing sent to watch.")
    }

    private fun exportFace(uri: Uri) {
        val source = faceBitmap ?: run { note("Choose an image."); return }
        val crop = faceCrop
        val w = faceWidth.toIntOrNull() ?: 0
        val h = faceHeight.toIntOrNull() ?: 0
        if (!FaceLab.supportedSize(w, h)) {
            note("Image dimensions must be 64–640 pixels.")
            return
        }
        Thread {
            try {
                contentResolver.openOutputStream(uri, "w")?.use {
                    FaceLab.renderPng(source, it, w, h, crop)
                } ?: error("Cannot open output")
                runOnUiThread { note("Offline PNG generated; no watch upload was attempted.") }
            } catch (e: Exception) {
                runOnUiThread { note("PNG export failed: " + (e.message ?: e.javaClass.simpleName)) }
            }
        }.start()
    }
    private fun export(uri: Uri) {
        val state = client.snapshot()
        val packets = client.events()
        val raw = includeWatchPayloads
        val tests = results.toList()
        val logs = messages.toList()
        val image = faceSource
        val w = faceWidth
        val h = faceHeight
        val crop = faceCrop
        Thread {
            try {
                contentResolver.openOutputStream(uri, "w")?.use {
                    writeExport(it, state, packets, raw, tests, logs, image, w, h, crop)
                } ?: error("Cannot open output")
                runOnUiThread { note("Feature test ZIP exported. Review before sharing.") }
            } catch (e: Exception) {
                runOnUiThread { note("ZIP export failed: " + (e.message ?: e.javaClass.simpleName)) }
            }
        }.start()
    }
    private fun copyDiagnostics() {
        val buffer = java.io.ByteArrayOutputStream()
        writeExport(buffer, client.snapshot(), client.events(), includeWatchPayloads,
            results.toList(), messages.toList(), faceSource, faceWidth, faceHeight, faceCrop)
        val report = JSONObject()
        java.util.zip.ZipInputStream(java.io.ByteArrayInputStream(buffer.toByteArray())).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                if (entry.name.endsWith(".json")) {
                    val content = zip.readBytes().toString(Charsets.UTF_8)
                    report.put(entry.name.removeSuffix(".json"), org.json.JSONTokener(content).nextValue())
                }
                zip.closeEntry()
            }
        }
        val clip = ClipData.newPlainText("T700 diagnostics", report.toString(2))
        if (Build.VERSION.SDK_INT >= 24) {
            clip.description.extras = android.os.PersistableBundle().apply {
                putBoolean("android.content.extra.IS_SENSITIVE", true)
            }
        }
        (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(clip)
        note("Diagnostics copied. Paste into chat; review before sharing.")
    }

    private fun writeExport(
        output: OutputStream,
        state: WatchState,
        packets: List<WatchEvent>,
        includeRaw: Boolean,
        tests: List<ExperimentResult>,
        log: List<String>,
        source: FaceSource?,
        width: String, height: String, crop: FaceCrop
    ) {
        val info = JSONObject()
            .put("app", "T700 Companion " + appVersion)
            .put("connection", state.connection)
            .put("battery_percent", state.battery ?: JSONObject.NULL)
            .put("services", state.serviceCount)
            .put("device_info", JSONObject(state.info))
            .put("watch_notification_count", state.totalEvents)
            .put("watch_notification_channels", JSONObject(state.packetCounts))
            .put("watch_notifications_enabled", state.listening)
            .put("automatic_time_sync_enabled", state.autoTimeSyncEnabled)
            .put("raw_watch_payload_included", includeRaw)
            .put("time_sync_result", state.timeResult)
            .put("time_sync_pending", state.timePending)
            .put("time_sync_command_sent", state.timeCommandSent)
            .put("activity_summary_request_attempted", state.activityReadAttempted)
            .put("activity_summary_request_pending", state.activityReadPending)
            .put("activity_summary_request_result", state.activityReadResult)
            .put("activity_summary_values_included", false)
            .put("alarm_list_request_attempted", state.alarmReadAttempted)
            .put("alarm_list_request_pending", state.alarmReadPending)
            .put("alarm_list_request_result", state.alarmReadResult)
            .put("alarm_records_included", false)
            .put("raise_to_wake_read_attempted", state.wakeReadAttempted)
            .put("raise_to_wake_read_pending", state.wakeReadPending)
            .put("raise_to_wake_read_result", state.wakeReadResult)
            .put("raise_to_wake_values_included", false)
            .put("do_not_disturb_read_attempted", state.disturbReadAttempted)
            .put("do_not_disturb_read_pending", state.disturbReadPending)
            .put("do_not_disturb_read_result", state.disturbReadResult)
            .put("do_not_disturb_values_included", false)
            .put("sedentary_reminder_read_attempted", state.sedentaryReadAttempted)
            .put("sedentary_reminder_read_pending", state.sedentaryReadPending)
            .put("sedentary_reminder_read_result", state.sedentaryReadResult)
            .put("sedentary_reminder_values_included", false)
            .put("heart_auto_settings_read_attempted", state.heartAutoReadAttempted)
            .put("heart_auto_settings_read_pending", state.heartAutoReadPending)
            .put("heart_auto_settings_read_result", state.heartAutoReadResult)
            .put("heart_auto_settings_values_included", false)
            .put("bluetooth_address_included", false)
        val received = JSONArray()
        packets.forEach { p ->
            val entry = JSONObject()
                .put("timestamp_ms", p.timestampMs)
                .put("channel_uuid", p.channel)
                .put("byte_count", p.bytes.size)
            if (includeRaw) entry.put("watch_payload_hex", ProtocolSafety.toHex(p.bytes))
            received.put(entry)
        }
        val experiments = JSONArray()
        tests.forEach {
            experiments.put(JSONObject()
                .put("name", it.label)
                .put("started_ms", it.startedMs)
                .put("ended_ms", it.endedMs)
                .put("watch_packets", it.watchEvents)
                .put("phone_notifications_collected", false)
                .put("interpretation", "Temporal correlation only; no decoded command proof"))
        }
        val face = JSONObject()
            .put("input_width", source?.width ?: JSONObject.NULL)
            .put("input_height", source?.height ?: JSONObject.NULL)
            .put("preview_width", width)
            .put("preview_height", height)
            .put("crop_zoom", crop.zoom.toDouble())
            .put("crop_x", crop.x.toDouble())
            .put("crop_y", crop.y.toDouble())
            .put("resolution_verified", state.dialWidth != null && state.dialHeight != null)
            .put("display_query_result", state.dialResult)
            .put("display_profile", state.dialInfo?.let {
                JSONObject()
                    .put("screen_type", it.screenType)
                    .put("grade", it.grade)
                    .put("width", it.width)
                    .put("height", it.height)
                    .put("watch_model", it.watchModel)
                    .put("main_model", it.mainModel)
                    .put("config", it.config)
                    .put("algorithm", it.algorithm)
            } ?: JSONObject.NULL)
            .put("watch_face_upload_attempted", false)
            .put("watch_face_protocol_verified", false)
        ZipOutputStream(output).use { zip ->
            fun put(name: String, data: String) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(data.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            put("README.txt", """
                T700 Companion feature-test report.
                Only selected-watch Bluetooth notifications are recorded; raw payloads OFF
                by default. Raw watch payloads may contain sensitive information.
                No Android Notification Listener or sensitive phone permissions are included.
                No SMS/call/message content or metadata is accessed.
                Temporal packet correlation does not prove proprietary command semantics.
                Only an explicit time sync, separately opted-in one-shot automatic time sync, and read-only display query can send typed vendor commands. No watch-face upload, OTA, firmware or reset.
            """.trimIndent())
            put("companion-state.json", info.toString(2))
            put("watch-notification-events.json", received.toString(2))
            put("guided-tests.json", experiments.toString(2))
            put("watch-face-preview.json", face.toString(2))
            put("session-log.json", JSONArray(log).toString(2))
        }
    }
    override fun onDestroy() {
        imageGeneration++
        if (::client.isInitialized) client.close()
        super.onDestroy()
    }

    @Composable private fun CompanionScreen() {
        var destination by rememberSaveable { mutableStateOf(CompanionDestination.WATCH) }
        var settingsPage by rememberSaveable { mutableStateOf("root") }
        val tabStates = rememberSaveableStateHolder()
        BackHandler(enabled = destination == CompanionDestination.SETTINGS && settingsPage != "root") { settingsPage = "root" }
        val backdrop = rememberPhoneBackdrop(opticalGlass)
        val colors = MaterialTheme.colorScheme
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            bottomBar = {
                GlassTabBar(
                    items = CompanionDestination.values().map { it.title },
                    selectedIndex = destination.ordinal,
                    backdrop = backdrop,
                    onSelect = { destination = CompanionDestination.values()[it] }
                )
            }
        ) { padding ->
            val layoutDirection = androidx.compose.ui.platform.LocalLayoutDirection.current
            val pagePadding = if (backdrop == null) padding else PaddingValues(
                start = padding.calculateStartPadding(layoutDirection),
                top = padding.calculateTopPadding(),
                end = padding.calculateEndPadding(layoutDirection)
            )
            Column(Modifier.fillMaxSize()
                .capturePhoneBackdrop(backdrop, colors.background, colors.primaryContainer)
                .padding(pagePadding)) {
                val pageKey = if (destination == CompanionDestination.SETTINGS) "settings:$settingsPage" else destination.name
                tabStates.SaveableStateProvider(pageKey) {
                    val scroll = rememberScrollState()
                    val title = if (destination == CompanionDestination.SETTINGS) when (settingsPage) {
                        "device" -> "Watch settings"
                        "appearance" -> "Appearance"
                        "diagnostics" -> "Diagnostics"
                        "media" -> "Media playback"
                        "about" -> "About brrWatch"
                        else -> "Settings"
                    } else if (destination == CompanionDestination.WATCH) "brrWatch" else destination.title
                    PhoneFrostedHeader(title = title,
                        subtitle = if (destination == CompanionDestination.WATCH) "${watch.connection} · v$appVersion" else null,
                        scroll = scroll,
                        onBack = if (destination == CompanionDestination.SETTINGS && settingsPage != "root") ({ settingsPage = "root" }) else null,
                        onCopyReport = { copyDiagnostics() })
                    Column(
                        Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        when (destination) {
                            CompanionDestination.WATCH -> WatchTab { destination = it }
                            CompanionDestination.HEALTH -> HealthTab()
                            CompanionDestination.CUSTOMIZE -> WallpaperTab()
                            CompanionDestination.SETTINGS -> SettingsTab(settingsPage) { settingsPage = it }
                        }
                        Spacer(Modifier.height(12.dp + if (backdrop != null) padding.calculateBottomPadding() else 0.dp))
                    }
                }
            }
        }
    }

    @Composable private fun WatchTab(onNavigate: (CompanionDestination) -> Unit) {
        val connected = watch.connection == "Connected"
        Section("My watch · T700 Pro Max") {
            Box(Modifier.fillMaxWidth(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                WatchDeviceFrame(FaceLab.PREVIEW_WIDTH, FaceLab.PREVIEW_HEIGHT, Modifier.widthIn(max = 190.dp)) {
                    Box(Modifier.matchParentSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Text("T700\nPro Max", color = androidx.compose.ui.graphics.Color(0xFFDCE8FF),
                            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }
            Text("Phone-only illustration · not the installed watch face", style = MaterialTheme.typography.bodySmall)
            WatchStatusStrip(watch.connection, watch.battery)
        }
        Text("Explore", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DashboardLink("Health", "Activity readings", Modifier.weight(1f)) { onNavigate(CompanionDestination.HEALTH) }
            DashboardLink("Customize", "Local wallpapers", Modifier.weight(1f)) { onNavigate(CompanionDestination.CUSTOMIZE) }
        }
        DashboardLink("Settings", "Read-only watch settings and diagnostics", Modifier.fillMaxWidth()) { onNavigate(CompanionDestination.SETTINGS) }
        Text("Only the observed T700 watch is selectable. Earbuds are ignored; no guessed commands or sensitive phone permissions are used.")
        Section("Connect") {
            Text(if (bluetoothOn()) "Phone Bluetooth: ON" else "Phone Bluetooth: OFF")
            Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Connect automatically on app launch", fontWeight = FontWeight.SemiBold)
                    Text("Recognized watch only. No background retries.", style = MaterialTheme.typography.bodySmall)
                }
                GlassSwitch(checked = autoConnectOnLaunch, onCheckedChange = {
                    autoConnectOnLaunch = it
                    appearancePrefs.edit().putBoolean("auto_connect_on_launch", it).apply()
                    if (!it && watch.connection == "Disconnected") client.stopScan()
                })
            }
            GlassActionButton(onClick = { startScan() }) { Text("Scan for T700 Pro Max") }
            if (targets.isEmpty()) Text("No T700 results yet.")
            targets.forEach { target ->
                HorizontalDivider()
                Text(target.name + " · " + target.rssi + " dBm")
                GlassOutlineButton(onClick = { withPermissions { client.connect(target) } }) {
                    Text("Connect to this watch")
                }
            }
            Text("State: " + watch.connection, fontWeight = FontWeight.SemiBold)
            GlassOutlineButton(onClick = { client.disconnect() }) { Text("Disconnect") }
        }
        Section("Battery, firmware and clock") {
            Text("Battery: " + (watch.battery?.let { it.toString() + "%" } ?: "Not read"),
                style = MaterialTheme.typography.titleLarge)
            Text("Discovered services: " + watch.serviceCount)
            watch.info.forEach { (label, value) -> Text(label + ": " + value) }
            GlassActionButton(enabled = connected, onClick = { withPermissions { client.refresh() } }) {
                Text("Refresh device readings")
            }
            GlassOutlineButton(onClick = {
                phoneClock = SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.getDefault()).format(Date())
            }) { Text("Read phone clock") }
            Text("Phone time: " + phoneClock)
            Text("Manual sync is a one-shot action with no retry. Automatic sync is enabled by default for new preferences.")
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Set time automatically after identity check", fontWeight = FontWeight.SemiBold)
                    Text("Enabling syncs now if connected, then once on later connections after exact identity verification. No retry; disable any time.",
                        style = MaterialTheme.typography.bodySmall)
                }
                GlassSwitch(checked = watch.autoTimeSyncEnabled,
                    onCheckedChange = { client.setAutoTimeSyncEnabled(it) })
            }
            GlassActionButton(enabled = connected && watch.uartListening && !watch.timePending && !watch.timeCommandSent &&
                watch.info["Manufacturer"] == "LY716" && watch.info["Firmware"] == "V09708" &&
                watch.info["Hardware"] == "01" && watch.info["Model"] == "MI RC",
                onClick = { withPermissions { client.testSetWatchTime() } }) {
                Text("Set watch time")
            }
            Text(watch.timeResult)
        }
        Section("Watch-origin Bluetooth events") {
            Text("Only the known battery and T700 notification channels are observed. No unrelated Bluetooth devices are read.")
            Text("Enable observation to receive watch events. Daily activity is under Health; read-only device settings are under Settings.")
            GlassActionButton(enabled = connected && !watch.listening,
                onClick = { withPermissions { client.observeWatchEvents() } }) {
                Text("Enable temporary watch notifications")
            }
            Text("Watch event capture: " + if (watch.listening) "On" else "Off")
            Text("Events received: " + watch.totalEvents)
            watch.packetCounts.forEach { (uuid, count) -> Text(uuid + " : " + count) }
            Text("Disconnect to stop. Clock updates are manual or separately opted in; display information is read-only.")
        }
    }

    @Composable private fun HealthTab() {
        val connected = watch.connection == "Connected"
                Text("Only data already received from the watch is displayed. Measurements are not generated by the phone.")
        val summary = watch.dailySummary
        Section("Activity overview") {
            Text(if (summary == null) "No sample received" else "Provisional watch values",
                style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            MetricTile("Steps", summary?.steps?.let { java.text.NumberFormat.getIntegerInstance().format(it) } ?: "—",
                "steps", Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Distance", summary?.let { String.format(Locale.getDefault(), "%.2f", it.distanceMeters / 1000.0) } ?: "—",
                    "km", Modifier.weight(1f))
                MetricTile("Energy", summary?.calories?.toString() ?: "—",
                    "kcal", Modifier.weight(1f))
            }
            Text(if (summary == null) "Missing data is not zero. Read the daily summary using the existing control below."
                else "Compare these provisional values with the watch. Held only for this connection; not saved or included in diagnostics.",
                style = MaterialTheme.typography.bodySmall)
        }
        Section("Daily activity · read only") {
            Text("Enable temporary watch observation in Watch before requesting the existing daily summary.")
            GlassActionButton(enabled = connected && watch.listening && watch.uartListening &&
                watch.info["Manufacturer"] == "LY716" && watch.info["Firmware"] == "V09708" &&
                watch.info["Hardware"] == "01" && watch.info["Model"] == "MI RC" &&
                !watch.activityReadPending && !watch.activityReadAttempted,
                onClick = { client.requestDailyActivitySummary() }) {
                Text("Read daily activity once")
            }
            Text(watch.activityReadResult)
            Text("This is one read-only request per connection. No retry; reconnect before another request.")
        }
        Section("Other measurements") {
            UnavailableMetric("Heart rate", "Measurement not verified")
            HorizontalDivider()
            UnavailableMetric("Sleep", "History not verified")
            HorizontalDivider()
            UnavailableMetric("Other sensors", "No supported readings available")
            Text("No readings or history are generated by the phone.", style = MaterialTheme.typography.bodySmall)
        }
    }

    @Composable private fun SettingsTab(page: String, onNavigate: (String) -> Unit) {
        var search by rememberSaveable { mutableStateOf("") }
        when (page) {
            "device" -> {
                                Section("Read-only controls") {
                    Text("The controls below read existing watch settings only. They do not change alarms, reminders, display behavior or heart monitoring. Enable temporary observation in Watch first.")
                }
                DeviceSettingsContent()
            }
            "appearance" -> {
                                Section("Phone theme") {
                    PhoneAppearanceSegments(appearance, ::setPhoneAppearance)
                    Text("These preferences affect the Android app only.", style = MaterialTheme.typography.bodySmall)
                }
                Section("Liquid Glass") {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Live backdrop blur", fontWeight = FontWeight.SemiBold)
                            Text(if (Build.VERSION.SDK_INT >= 31) "Blur content behind the floating bar; Android 13+ also adds a subtle lens effect. Turn off for lightweight glass."
                                else "Live blur needs Android 12 or later. Lightweight glass is used here.",
                                style = MaterialTheme.typography.bodySmall)
                        }
                        GlassSwitch(checked = opticalGlass && Build.VERSION.SDK_INT >= 31,
                            enabled = Build.VERSION.SDK_INT >= 31, onCheckedChange = { setPhoneOpticalGlass(it) })
                    }
                }
                Section("Motion") {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Reduce motion", fontWeight = FontWeight.SemiBold)
                            Text("Reduce spring movement and press deformation.", style = MaterialTheme.typography.bodySmall)
                        }
                        GlassSwitch(checked = reducedMotion, onCheckedChange = { setPhoneReducedMotion(it) })
                    }
                }
            }
            "diagnostics" -> {
                                DiagnosticsTab()
            }
            "about" -> {
                                Section("brrWatch · v$appVersion") {
                    Text("T700 Pro Max companion")
                    Text("Android-only interface. No firmware update, face upload or new watch commands.")
                    Text("Local data and offline operation.", style = MaterialTheme.typography.bodySmall)
                }
            }
            "media" -> {
                Section("Audio output · Android") {
                    Text("Your earbuds should play the sound; the watch should only control playback.")
                    Text("In Android Bluetooth settings, open the watch's device details and disable Media audio if available. Keep Media audio enabled for the earbuds. If you still need call alerts, leave Phone calls unchanged.")
                    Text("Some watch firmware links remote-control support to its audio profile. Playback control is not guaranteed after disabling that profile; reconnect it if needed and select the earbuds from Android's media output picker.", style = MaterialTheme.typography.bodySmall)
                    GlassOutlineButton(onClick = { startActivity(Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)) }) { Text("Open Bluetooth settings") }
                    Text("brrWatch never changes audio routes, disconnects earbuds, or forces Bluetooth profile policies.", style = MaterialTheme.typography.bodySmall)
                }
            }
            else -> {
                                OutlinedTextField(value = search, onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
                    label = { Text("Search settings") },
                    leadingIcon = { PhoneSearchGlyph() },
                    trailingIcon = { if (search.isNotEmpty()) TextButton(onClick = { search = "" }) { Text("Clear") } })
                val entries = listOf(
                    PhoneSettingsEntry("device", "Watch settings", "Alarms, display, DND and monitoring · read only", "Device", "alarm brightness raise wake sedentary reminder heart rate"),
                    PhoneSettingsEntry("appearance", "Appearance", "Light, dark, system and reduced motion", "Personalization", "theme glass color animation"),
                    PhoneSettingsEntry("diagnostics", "Advanced diagnostics", "Privacy, export, feature checks and logs", "System", "bluetooth report raw bytes notifications"),
                    PhoneSettingsEntry("media", "Media playback", "Earbuds and watch audio routing", "Device", "music audio earbuds playback Bluetooth play pause seek"),
                    PhoneSettingsEntry("about", "About brrWatch", "Version and device safety", "System", "app version firmware")
                ).filter { it.matches(search) }
                entries.groupBy { it.group }.forEach { (group, items) ->
                    Text(group.uppercase(Locale.ROOT), style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    GlassPanel(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(horizontal = 12.dp)) {
                            items.forEachIndexed { index, entry ->
                                if (index > 0) HorizontalDivider()
                                PhoneSettingsRow(entry.title, entry.subtitle, entry.id) { onNavigate(entry.id) }
                            }
                        }
                    }
                }
                if (entries.isEmpty()) Text("No matching settings.")
            }
        }
    }

    @Composable private fun DeviceSettingsContent() {
        val connected = watch.connection == "Connected"
        Section("Read-only alarms") {
            Text("The original app supports reading the current alarm list. This app does not create, edit, enable, or delete alarms.")
            GlassActionButton(enabled = connected && watch.listening && watch.uartListening &&
                watch.info["Manufacturer"] == "LY716" && watch.info["Firmware"] == "V09708" &&
                watch.info["Hardware"] == "01" && watch.info["Model"] == "MI RC" &&
                !watch.alarmReadPending && !watch.alarmReadAttempted,
                onClick = { client.requestAlarmList() }) {
                Text("Read alarms once")
            }
            Text(watch.alarmReadResult)
            Text("One read per connection. No retry. The watch response and repeat-day mask are not yet physically verified.")
            watch.alarmRecords?.forEachIndexed { index, alarm ->
                Text("Slot ${index + 1}: ${String.format(Locale.ROOT, "%04d-%02d-%02d %02d:%02d", alarm.year, alarm.month, alarm.day, alarm.hour, alarm.minute)} · repeat code 0x${alarm.repeatMask.toString(16).padStart(2, '0')}")
            }
        }
        Section("Raise-to-wake · read only") {
            Text("Read the watch's current enabled state and schedule. This app will not toggle or change it.")
            GlassActionButton(enabled = connected && watch.listening && watch.uartListening &&
                watch.info["Manufacturer"] == "LY716" && watch.info["Firmware"] == "V09708" &&
                watch.info["Hardware"] == "01" && watch.info["Model"] == "MI RC" &&
                !watch.wakeReadPending && !watch.wakeReadAttempted && !watch.activityReadPending &&
                !watch.alarmReadPending && !watch.heartAutoReadPending && !watch.timePending && !watch.dialPending,
                onClick = { client.requestWakeSchedule() }) {
                Text("Read raise-to-wake once")
            }
            Text(watch.wakeReadResult)
            Text("One read per connection; no retry. Target behavior must be compared with the watch.")
            watch.wakeSchedule?.let { schedule ->
                val start = String.format(Locale.ROOT, "%02d:%02d", schedule.startMinute / 60, schedule.startMinute % 60)
                val end = String.format(Locale.ROOT, "%02d:%02d", schedule.endMinute / 60, schedule.endMinute % 60)
                Text("Raise-to-wake: ${if (schedule.enabled) "On" else "Off"} · $start–$end")
                Text("Held only in memory for this connection; values are omitted from diagnostics.")
            }
        }
        Section("Do Not Disturb · read only") {
            Text("Read the watch's current DND state and schedule. This app will not toggle or change it.")
            GlassActionButton(enabled = connected && watch.listening && watch.uartListening &&
                watch.info["Manufacturer"] == "LY716" && watch.info["Firmware"] == "V09708" &&
                watch.info["Hardware"] == "01" && watch.info["Model"] == "MI RC" &&
                !watch.disturbReadPending && !watch.disturbReadAttempted &&
                !watch.wakeReadPending && !watch.alarmReadPending && !watch.activityReadPending &&
                !watch.heartAutoReadPending && !watch.timePending && !watch.dialPending,
                onClick = { client.requestDoNotDisturbSchedule() }) {
                Text("Read DND schedule once")
            }
            Text(watch.disturbReadResult)
            Text("One read per connection; no retry. Target behavior must be compared with the watch.")
            watch.disturbSchedule?.let { schedule ->
                val start = String.format(Locale.ROOT, "%02d:%02d", schedule.startMinute / 60, schedule.startMinute % 60)
                val end = String.format(Locale.ROOT, "%02d:%02d", schedule.endMinute / 60, schedule.endMinute % 60)
                Text("Do Not Disturb: ${if (schedule.enabled) "On" else "Off"} · $start–$end")
                Text("Held only in memory for this connection; values are omitted from diagnostics.")
            }
        }
        Section("Sedentary reminder · read only") {
            Text("Read the watch's existing reminder settings. This app will not enable, disable, or change them.")
            GlassActionButton(enabled = connected && watch.listening && watch.uartListening &&
                watch.info["Manufacturer"] == "LY716" && watch.info["Firmware"] == "V09708" &&
                watch.info["Hardware"] == "01" && watch.info["Model"] == "MI RC" &&
                !watch.sedentaryReadPending && !watch.sedentaryReadAttempted &&
                !watch.disturbReadPending && !watch.wakeReadPending && !watch.alarmReadPending &&
                !watch.activityReadPending && !watch.heartAutoReadPending && !watch.timePending && !watch.dialPending,
                onClick = { client.requestSedentaryReminder() }) {
                Text("Read reminder settings once")
            }
            Text(watch.sedentaryReadResult)
            Text("One read per connection; no retry. Compare the reply with the watch before treating it as verified.")
            watch.sedentaryReminder?.let { reminder ->
                Text("Reminder: ${if (reminder.enabled) "On" else "Off"} · nap/siesta: ${if (reminder.siestaEnabled) "On" else "Off"}")
                Text("Window: ${String.format(Locale.ROOT, "%02d:00–%02d:00", reminder.startHour, reminder.endHour)} · interval field ${reminder.intervalValue} (unit unverified)")
                Text("Repeat mask raw value: 0x${reminder.repeatMaskRaw.toString(16).padStart(2, '0')} (not interpreted)")
                Text("Held only in memory for this connection; values are omitted from diagnostics.")
            }
        }
        Section("Automatic heart-rate monitoring · read only") {
            Text("Read the current monitoring configuration. This does not start a measurement or change the setting.")
            GlassActionButton(enabled = connected && watch.listening && watch.uartListening &&
                watch.info["Manufacturer"] == "LY716" && watch.info["Firmware"] == "V09708" &&
                watch.info["Hardware"] == "01" && watch.info["Model"] == "MI RC" &&
                !watch.heartAutoReadPending && !watch.heartAutoReadAttempted &&
                !watch.sedentaryReadPending && !watch.disturbReadPending && !watch.wakeReadPending &&
                !watch.alarmReadPending && !watch.activityReadPending && !watch.timePending && !watch.dialPending,
                onClick = { client.requestHeartAutoSettings() }) {
                Text("Read monitoring settings once")
            }
            Text(watch.heartAutoReadResult)
            Text("One read per connection; no retry. Compare the reply with the watch before treating it as verified.")
            watch.heartAutoSettings?.let { settings ->
                val start = String.format(Locale.ROOT, "%02d:%02d", settings.startMinute / 60, settings.startMinute % 60)
                val end = String.format(Locale.ROOT, "%02d:%02d", settings.endMinute / 60, settings.endMinute % 60)
                Text("Automatic monitoring: ${if (settings.enabled) "On" else "Off"} · sleep assist: ${if (settings.sleepAssistEnabled) "On" else "Off"}")
                Text("Frequency raw value: ${settings.frequencyRaw} (unit unverified) · window $start–$end")
                Text("Held only in memory for this connection; values are omitted from diagnostics.")
            }
        }
    }

    @Composable private fun WallpaperTab() {
        val connected = watch.connection == "Connected"
                Section("Wallpaper studio · phone only") {
            Text("Choose an original design or import a photo. All editing and export happen on this phone.")
            LocalWallpaperGallery(selectedName = localWallpaperName, available = !imageLoading, onSelect = ::selectLocalWallpaper)
            Text("The crop preview and PNG export are local. Watch upload is not enabled: the exact model font/template and this firmware's normal-transfer completion response are still unverified. No photo or watch-changing command is sent here.")
            GlassActionButton(enabled = !imageLoading, onClick = { chooseFace.launch("image/*") }) {
                Text(if (imageLoading) "Loading…" else "Choose phone image")
            }
            Text(localWallpaperName ?: "No wallpaper selected", style = MaterialTheme.typography.titleMedium)
            WatchFacePreview(faceBitmap, faceCrop, faceWidth.toInt(), faceHeight.toInt()) { faceCrop = it }
            Text(faceSource?.let { "Loaded preview: " + it.width + " × " + it.height } ?: "Choose a photo to begin")
            GlassActionButton(enabled = faceBitmap != null && !imageLoading,
                onClick = { saveFace.launch("T700-offline-face-preview.png") }) {
                Text("Export cropped PNG — local only")
            }
        }
        Section("Display information · read only") {
            Text(if (watch.dialWidth != null) {
                "Watch-reported display: $faceWidth × $faceHeight pixels" +
                    (watch.dialInfo?.let { " · ${it.mainModel}/${it.watchModel} · algorithm ${it.algorithm}" } ?: "")
            } else "Confirmed on this T700: 240 × 286 pixels. A live read is also available.")
            GlassActionButton(enabled = connected && watch.uartListening && !watch.timePending && !watch.dialPending &&
                watch.dialResult == "Not requested" && watch.info["Manufacturer"] == "LY716" &&
                watch.info["Firmware"] == "V09708" && watch.info["Hardware"] == "01" && watch.info["Model"] == "MI RC",
                onClick = { withPermissions { client.requestDisplayInfo() } }) {
                Text("Read watch display dimensions")
            }
            Text(watch.dialResult)
        }
        Section("Upload status") {
            Text("Watch uploads are disabled for this Android-only overhaul. Preview and PNG export do not change the physical watch.")
        }
    }

    @Composable private fun DiagnosticsTab() {
        Text("Copy report is always available at the top. Raw watch bytes are excluded unless you explicitly enable them below.")
        Section("Phone notification privacy") {
            Text("This sideloaded APK does not request Notification Access, SMS, call logs, contacts, or Accessibility privileges. These are unnecessary for the currently implemented watch functions.")
            Text("Guided phone-action checks count only watch-origin packets. No phone notification, message content, or caller data is read.")
            Text("Earbuds and other phone Bluetooth connections are never disconnected.")
        }
        Section("Guided feature checks") {
            Text("Start a check, perform the normal action, then finish. Only watch-origin packet counts are recorded; this does not decode message delivery.")
            if (activeExperiment == null) {
                listOf("Watch screen/button action", "Watch fitness screen", "Incoming WhatsApp", "Incoming SMS", "Incoming phone call", "Watch-face image preview").forEach { label ->
                    GlassOutlineButton(onClick = { startTest(label) }) { Text("Start: " + label) }
                }
            } else {
                Text("ACTIVE: " + activeExperiment!!.label, fontWeight = FontWeight.Bold)
                GlassActionButton(onClick = { finishTest() }) { Text("Finish and record") }
            }
            Text("Completed checks: " + results.size)
            results.takeLast(8).forEach { Text(it.label + " · " + it.watchEvents + " watch-origin packets") }
        }
        Section("Local diagnostics and privacy") {
            Row {
                Checkbox(checked = includeWatchPayloads, onCheckedChange = { includeWatchPayloads = it })
                Text("Include raw watch bytes (PRIVATE)", Modifier.padding(top = 12.dp))
            }
            Text("Raw watch packets may contain private data. They are excluded by default; diagnostics remain on this device unless you copy or export them.")
            GlassActionButton(onClick = {
                save.launch("T700-Companion-" + SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date()) + ".zip")
            }) { Text("Export diagnostic ZIP") }
        }
        Section("Not enabled yet") {
            Text("Notifications and calls to the watch, health history, alarms, find-watch, and face upload require watch-specific commands and behavior to be verified.")
            Text("Firmware update, OTA/DFU, factory reset, and arbitrary vendor writes are prohibited.")
        }
        Section("Session log") {
            Text(status, fontWeight = FontWeight.Bold)
            messages.takeLast(12).forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
    @Composable private fun Section(title: String, content: @Composable () -> Unit) {
        GlassPanel(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold)
                content()
            }
        }
    }
}
