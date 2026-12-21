package id.cambekas.app

import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.cambekas.app.data.CameraItem
import id.cambekas.app.data.EventItem
import id.cambekas.app.data.LocalRecordingManager
import id.cambekas.app.data.PrefsStore
import id.cambekas.app.data.SampleData
import id.cambekas.app.data.SupabaseRepository
import id.cambekas.app.ui.screens.AuthScreen
import id.cambekas.app.ui.screens.CameraHostScreen
import id.cambekas.app.ui.screens.EventsGalleryScreen
import id.cambekas.app.ui.screens.FullSettingsScreen
import id.cambekas.app.ui.screens.LiveViewScreen
import id.cambekas.app.ui.screens.MonitorListScreen
import id.cambekas.app.ui.screens.QrPairingDialog
import id.cambekas.app.ui.theme.CamBekasTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val prefsStore = remember { PrefsStore(this) }
            var settings by remember { mutableStateOf(prefsStore.loadSettings()) }

            CamBekasTheme(darkTheme = settings.darkTheme) {
                CamBekasApp(
                    prefsStore = prefsStore,
                    settings = settings,
                    onUpdateSettings = { updated ->
                        settings = updated
                        prefsStore.saveSettings(updated)
                    }
                )
            }
        }
    }
}

private enum class AppMode { MONITOR, KAMERA }
private enum class MonitorTab { KAMERA, LIVE, KEJADIAN, PENGATURAN }

@Composable
private fun CamBekasApp(
    prefsStore: PrefsStore,
    settings: id.cambekas.app.data.AppSettings,
    onUpdateSettings: (id.cambekas.app.data.AppSettings) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var authToken by remember { mutableStateOf(prefsStore.loadAuthToken()) }
    var authEmail by remember { mutableStateOf(prefsStore.loadAuthEmail()) }
    val repo = remember(authToken) { SupabaseRepository(accessToken = authToken) }

    if (repo.isConfigured && authToken.isNullOrBlank()) {
        AuthScreen(
            repo = repo,
            onAuthenticated = { token, email ->
                prefsStore.saveAuthSession(token, email)
                authToken = token
                authEmail = email
            }
        )
        return
    }

    var appMode by remember { mutableStateOf(AppMode.MONITOR) }
    var activeTab by remember { mutableStateOf(MonitorTab.KAMERA) }
    var cameras by remember { mutableStateOf<List<CameraItem>>(emptyList()) }
    var selectedCameraId by remember { mutableStateOf("") }
    var events by remember { mutableStateOf<List<EventItem>>(emptyList()) }
    var detection by remember { mutableStateOf(prefsStore.loadDetection()) }
    var showQrDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (settings.localAutoCleanup48h) {
            val deleted = LocalRecordingManager(context).cleanupExpiredRecordings(settings.retentionHours)
            if (deleted > 0) {
                Toast.makeText(context, "$deleted rekaman >48 jam dibersihkan", Toast.LENGTH_SHORT).show()
            }
        }
        val dbCameras = repo.fetchCameras()
        if (dbCameras != null) {
            cameras = dbCameras
            selectedCameraId = dbCameras.firstOrNull()?.id ?: ""
        }
        val dbEvents = repo.fetchEvents()
        if (dbEvents != null) {
            events = dbEvents
        }
    }

    fun showToast(msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Column {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_ranu_camera),
                                contentDescription = "Logo Ranu Camera",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Column {
                                Text(
                                    text = "Ranu Camera",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = when {
                                        appMode == AppMode.KAMERA -> "MODE KAMERA · 24 JAM"
                                        repo.isConfigured -> "SUPABASE · REALTIME"
                                        else -> "WEBRTC · ANDROID 5+"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            onClick = { showQrDialog = true },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.QrCodeScanner,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Pindai QR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }

                // Mode Switcher (Mode Monitor / Mode Kamera)
                if (activeTab == MonitorTab.KAMERA || appMode == AppMode.KAMERA) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Row(modifier = Modifier.padding(4.dp)) {
                            ModePill(
                                label = "Mode Monitor",
                                selected = appMode == AppMode.MONITOR,
                                onClick = { appMode = AppMode.MONITOR },
                                modifier = Modifier.weight(1f)
                            )
                            ModePill(
                                label = "Mode Kamera",
                                selected = appMode == AppMode.KAMERA,
                                onClick = { appMode = AppMode.KAMERA },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                NavigationBarItem(
                    selected = appMode == AppMode.MONITOR && activeTab == MonitorTab.KAMERA,
                    onClick = {
                        appMode = AppMode.MONITOR
                        activeTab = MonitorTab.KAMERA
                    },
                    icon = { Icon(Icons.Outlined.GridView, contentDescription = "Kamera") },
                    label = { Text("Kamera") }
                )
                NavigationBarItem(
                    selected = appMode == AppMode.MONITOR && activeTab == MonitorTab.LIVE,
                    onClick = {
                        appMode = AppMode.MONITOR
                        activeTab = MonitorTab.LIVE
                    },
                    icon = { Icon(Icons.Outlined.Videocam, contentDescription = "Live") },
                    label = { Text("Live") }
                )
                NavigationBarItem(
                    selected = appMode == AppMode.MONITOR && activeTab == MonitorTab.KEJADIAN,
                    onClick = {
                        appMode = AppMode.MONITOR
                        activeTab = MonitorTab.KEJADIAN
                        scope.launch {
                            repo.fetchEvents()?.let { if (it.isNotEmpty()) events = it }
                        }
                    },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (events.isNotEmpty()) {
                                    Badge { Text("${events.size}") }
                                }
                            }
                        ) {
                            Icon(Icons.Outlined.VideoLibrary, contentDescription = "Kejadian")
                        }
                    },
                    label = { Text("Kejadian") }
                )
                NavigationBarItem(
                    selected = appMode == AppMode.MONITOR && activeTab == MonitorTab.PENGATURAN,
                    onClick = {
                        appMode = AppMode.MONITOR
                        activeTab = MonitorTab.PENGATURAN
                    },
                    icon = { Icon(Icons.Outlined.Settings, contentDescription = "Pengaturan") },
                    label = { Text("Pengaturan") }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            if (appMode == AppMode.KAMERA) {
                CameraHostScreen(
                    detection = detection,
                    retentionHours = settings.retentionHours,
                    autoCleanup48h = settings.localAutoCleanup48h,
                    onUpdateDetection = {
                        detection = it
                        prefsStore.saveDetection(it)
                    },
                    onMotionDetected = {
                        val timeText = SimpleDateFormat("HH:mm 'WIB'", Locale.getDefault()).format(Date())
                        val evt = EventItem(
                            id = "evt-${System.currentTimeMillis()}",
                            cameraId = "android-cam",
                            cameraName = Build.MODEL,
                            title = "${Build.MODEL} — Gerakan",
                            subtitle = "Deteksi Gerak On-Device",
                            type = detection.captureFormat,
                            timestamp = timeText,
                            resolution = "720p",
                            durationLabel = if (detection.captureFormat == "photo") "FOTO" else "00:15",
                            syncStatus = "LOKAL"
                        )
                        events = listOf(evt) + events
                        scope.launch { repo.insertEvent(evt) }
                    },
                    onLocalSaved = { fileName, isPhoto ->
                        val timeText = SimpleDateFormat("HH:mm 'WIB'", Locale.getDefault()).format(Date())
                        val evt = EventItem(
                            id = "loc-${System.currentTimeMillis()}",
                            cameraId = "android-cam",
                            cameraName = Build.MODEL,
                            title = if (isPhoto) "${Build.MODEL} — Foto Lokal" else "${Build.MODEL} — Klip Lokal",
                            subtitle = fileName,
                            type = if (isPhoto) "photo" else "video",
                            timestamp = timeText,
                            resolution = "720p",
                            durationLabel = if (isPhoto) "FOTO" else "00:15",
                            syncStatus = "LOKAL"
                        )
                        events = listOf(evt) + events
                        scope.launch { repo.insertEvent(evt) }
                    },
                    onBackToMonitor = {
                        appMode = AppMode.MONITOR
                        activeTab = MonitorTab.KAMERA
                    }
                )
            } else {
                when (activeTab) {
                    MonitorTab.KAMERA -> MonitorListScreen(
                        cameras = cameras,
                        dataSaver = settings.dataSaver,
                        onSelectCamera = { id ->
                            selectedCameraId = id
                            activeTab = MonitorTab.LIVE
                        }
                    )

                    MonitorTab.LIVE -> LiveViewScreen(
                        cameras = cameras,
                        selectedCameraId = selectedCameraId,
                        onSelectCamera = { selectedCameraId = it },
                        onUpdateCamera = { id, transform ->
                            cameras = cameras.map { cam ->
                                if (cam.id != id) cam
                                else transform(cam).also { updated ->
                                    scope.launch { repo.upsertCamera(updated) }
                                }
                            }
                        },
                        onCapturePhoto = { cam ->
                            val timeText = SimpleDateFormat("HH:mm 'WIB'", Locale.getDefault()).format(Date())
                            val evt = EventItem(
                                id = "photo-${System.currentTimeMillis()}",
                                cameraId = cam.id,
                                cameraName = cam.name,
                                title = "${cam.name} — Foto HD",
                                subtitle = "15 Des 2026 · Foto Manual",
                                type = "photo",
                                timestamp = timeText,
                                resolution = "HD",
                                durationLabel = "FOTO",
                                syncStatus = "LOKAL"
                            )
                            events = listOf(evt) + events
                            scope.launch { repo.insertEvent(evt) }
                            showToast("Foto HD dari ${cam.name} tersimpan.")
                        },
                        onSaveRecording = { cam, sec ->
                            val timeText = SimpleDateFormat("HH:mm 'WIB'", Locale.getDefault()).format(Date())
                            val dur = String.format(Locale.US, "%02d:%02d", sec / 60, sec % 60)
                            val evt = EventItem(
                                id = "rec-${System.currentTimeMillis()}",
                                cameraId = cam.id,
                                cameraName = cam.name,
                                title = "${cam.name} — Rekam Manual",
                                subtitle = "15 Des 2026 · Video Bersuara",
                                type = "video",
                                timestamp = timeText,
                                resolution = settings.videoQuality,
                                durationLabel = dur,
                                syncStatus = "LOKAL"
                            )
                            events = listOf(evt) + events
                            scope.launch { repo.insertEvent(evt) }
                            showToast("Klip $dur dari ${cam.name} tersimpan.")
                        }
                    )

                    MonitorTab.KEJADIAN -> EventsGalleryScreen(
                        events = events,
                        cameras = cameras,
                        onDeleteEvent = { id ->
                            events = events.filterNot { it.id == id }
                            scope.launch { repo.deleteEvent(id) }
                            showToast("Klip dihapus dari galeri.")
                        },
                        onShareEvent = { evt ->
                            showToast("Tautan \"${evt.title}\" siap dibagikan.")
                        }
                    )

                    MonitorTab.PENGATURAN -> FullSettingsScreen(
                        settings = settings,
                        userEmail = authEmail,
                        onUpdateSettings = onUpdateSettings,
                        onUnlinkDevice = {
                            if (cameras.isNotEmpty()) {
                                val removed = cameras.last()
                                cameras = cameras.dropLast(1)
                                if (selectedCameraId == removed.id) {
                                    selectedCameraId = cameras.firstOrNull()?.id ?: ""
                                }
                                scope.launch { repo.deleteCamera(removed.id) }
                                showToast("Tautan \"${removed.name}\" diputuskan.")
                            } else {
                                showToast("Belum ada kamera yang ditautkan.")
                            }
                        },
                        onSignOut = if (repo.isConfigured) {
                            {
                                prefsStore.clearAuthSession()
                                authToken = null
                                authEmail = null
                            }
                        } else null
                    )
                }
            }
        }
    }

    if (showQrDialog) {
        QrPairingDialog(
            cameraCount = cameras.size,
            maxCameras = 3,
            onDismiss = { showQrDialog = false },
            onPairCamera = { name, model, code ->
                val newCam = CameraItem(
                    id = "cam-${System.currentTimeMillis()}",
                    name = name,
                    deviceModel = model,
                    lastEventText = "Terhubung ($code)",
                    driveAuto = false
                )
                cameras = cameras + newCam
                scope.launch { repo.upsertCamera(newCam, code) }
                showToast("Kamera \"$name\" berhasil ditautkan.")
            }
        )
    }
}

@Composable
private fun ModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
