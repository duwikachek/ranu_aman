package id.cambekas.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.FlashlightOff
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material.icons.outlined.LinkOff
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import id.cambekas.app.camera.CameraCaptureController
import id.cambekas.app.camera.CameraPreviewBox
import id.cambekas.app.data.AppSettings
import id.cambekas.app.data.DetectionSettings
import id.cambekas.app.data.LocalRecordingManager
import id.cambekas.app.data.SupabaseRepository
import id.cambekas.app.service.CameraForegroundService
import id.cambekas.app.ui.theme.ObsidianColors
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.random.Random

@Composable
fun AuthScreen(
    repo: SupabaseRepository,
    onAuthenticated: (token: String, email: String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var mode by remember { mutableStateOf("Masuk") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var infoMsg by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Videocam,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(24.dp)
                    )
                }
                Column {
                    Text(
                        text = "CamBekas",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "AKSES KELUARGA · SUPABASE AUTH",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            SegmentedOptionsRow(
                options = listOf("Masuk", "Daftar Akun"),
                selected = mode,
                onSelect = {
                    mode = it
                    errorMsg = null
                    infoMsg = null
                }
            )

            SettingsCard {
                Text(
                    text = if (mode == "Masuk") {
                        "Masuk untuk memantau kamera rumah dan rekaman bersama keluarga."
                    } else {
                        "Buat akun baru untuk HP anggota keluarga atau perangkat kamera."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Kata Sandi (min. 6 karakter)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (infoMsg != null) {
                    Text(
                        text = infoMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = ObsidianColors.Success
                    )
                }

                Button(
                    enabled = !loading,
                    onClick = {
                        val cleanEmail = email.trim()
                        if (cleanEmail.isBlank() || password.length < 6) {
                            errorMsg = "Masukkan email yang valid dan kata sandi minimal 6 karakter."
                            return@Button
                        }
                        loading = true
                        errorMsg = null
                        infoMsg = null
                        scope.launch {
                            val res = if (mode == "Masuk") {
                                repo.signIn(cleanEmail, password)
                            } else {
                                repo.signUp(cleanEmail, password)
                            }
                            loading = false
                            when {
                                res.error != null -> errorMsg = res.error
                                res.needsConfirmation -> {
                                    infoMsg = "Pendaftaran berhasil. Periksa email Anda untuk konfirmasi lalu masuk."
                                    mode = "Masuk"
                                }
                                !res.accessToken.isNullOrBlank() -> {
                                    onAuthenticated(res.accessToken, res.email ?: cleanEmail)
                                }
                            }
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text(
                        when {
                            loading -> "Memproses..."
                            mode == "Masuk" -> "Masuk ke CamBekas"
                            else -> "Buat Akun Baru"
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CameraHostScreen(
    detection: DetectionSettings,
    retentionHours: Int,
    autoCleanup48h: Boolean,
    onUpdateDetection: (DetectionSettings) -> Unit,
    onMotionDetected: () -> Unit,
    onLocalSaved: (fileName: String, isPhoto: Boolean) -> Unit,
    onBackToMonitor: () -> Unit
) {
    val context = LocalContext.current
    val storageManager = remember { LocalRecordingManager(context) }
    val captureController = remember { CameraCaptureController(context, storageManager) }
    var hasPermissions by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasPermissions = result[Manifest.permission.CAMERA] == true
    }

    var isServiceActive by remember { mutableStateOf(false) }
    var isRecordingClip by remember { mutableStateOf(false) }
    var useFrontLens by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var quality by remember { mutableStateOf("720p") }
    var zoomRatio by remember { mutableFloatStateOf(1f) }
    var motionCount by remember { mutableIntStateOf(0) }
    var usedMb by remember { mutableFloatStateOf(storageManager.getStorageUsedMb()) }
    var savedFilesCount by remember { mutableIntStateOf(storageManager.listRecordings().size) }
    var qrCode by remember { mutableStateOf("CBK-8492") }

    val batteryStatus = remember { readBatteryTelemetry(context) }
    val storageProgress = ((usedMb / 1024f) / detection.storageQuotaGb).coerceIn(0f, 1f)

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Beranda Kamera",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${Build.MODEL} · API ${Build.VERSION.SDK_INT}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(onClick = onBackToMonitor, shape = CircleShape) {
                    Text("Mode Monitor")
                }
            }
        }

        // CameraX Preview & Controls
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .background(ObsidianColors.DarkSurfaceLowest),
                        contentAlignment = Alignment.Center
                    ) {
                        if (hasPermissions) {
                            CameraPreviewBox(
                                modifier = Modifier.fillMaxSize(),
                                controller = captureController,
                                useFrontLens = useFrontLens,
                                torchEnabled = torchEnabled,
                                zoomRatio = zoomRatio,
                                motionEnabled = detection.motionEnabled,
                                onMotionDetected = {
                                    motionCount += 1
                                    if (autoCleanup48h) {
                                        storageManager.cleanupExpiredRecordings(retentionHours)
                                    }
                                    if (detection.captureFormat == "photo") {
                                        captureController.takePhoto(
                                            onSaved = { f ->
                                                usedMb = storageManager.getStorageUsedMb()
                                                savedFilesCount = storageManager.listRecordings().size
                                                onLocalSaved(f.name, true)
                                            },
                                            onError = {}
                                        )
                                    } else if (!captureController.isRecording) {
                                        captureController.recordClip(
                                            durationSeconds = 15,
                                            onStarted = { isRecordingClip = true },
                                            onSaved = { f ->
                                                isRecordingClip = false
                                                usedMb = storageManager.getStorageUsedMb()
                                                savedFilesCount = storageManager.listRecordings().size
                                                onLocalSaved(f.name, false)
                                            },
                                            onError = { isRecordingClip = false }
                                        )
                                    }
                                    onMotionDetected()
                                }
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Videocam,
                                    contentDescription = null,
                                    tint = ObsidianColors.DarkOnSurfaceVariant,
                                    modifier = Modifier.size(32.dp)
                                )
                                Button(
                                    onClick = {
                                        val perms = buildList {
                                            add(Manifest.permission.CAMERA)
                                            add(Manifest.permission.RECORD_AUDIO)
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                add(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        }.toTypedArray()
                                        permissionLauncher.launch(perms)
                                    },
                                    shape = CircleShape
                                ) {
                                    Text("Izinkan Kamera & Mikrofon")
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = ObsidianColors.DarkSurfaceLowest.copy(alpha = 0.9f),
                                border = BorderStroke(1.dp, ObsidianColors.DarkOutlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(if (isServiceActive) ObsidianColors.Success else ObsidianColors.Warning)
                                    )
                                    Text(
                                        text = if (isServiceActive) "ONLINE · 24 JAM" else "STANDBY",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ObsidianColors.DarkOnSurface
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = ObsidianColors.DarkSurfaceLowest.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, ObsidianColors.DarkOutlineVariant)
                            ) {
                                Text(
                                    text = quality,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = ObsidianColors.DarkOnSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Telemetry row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Outlined.BatteryChargingFull, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("${batteryStatus.first}%", fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Outlined.Thermostat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("${batteryStatus.second}°C", fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Outlined.Wifi, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Wi-Fi", fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { useFrontLens = !useFrontLens },
                                shape = CircleShape,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.FlipCameraAndroid, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (useFrontLens) "Depan" else "Belakang")
                            }
                            OutlinedButton(
                                onClick = { torchEnabled = !torchEnabled },
                                shape = CircleShape,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    if (torchEnabled) Icons.Outlined.FlashlightOn else Icons.Outlined.FlashlightOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (torchEnabled) "Senter On" else "Senter Off")
                            }
                        }

                        SegmentedOptionsRow(
                            options = listOf("720p", "480p", "360p"),
                            selected = quality,
                            onSelect = { quality = it }
                        )

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Zoom", style = MaterialTheme.typography.labelMedium)
                            Slider(
                                value = zoomRatio,
                                onValueChange = { zoomRatio = it },
                                valueRange = 1f..4f,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = String.format(Locale.US, "%.1fx", zoomRatio),
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }

                        Button(
                            onClick = {
                                if (isServiceActive) {
                                    CameraForegroundService.stop(context)
                                } else {
                                    CameraForegroundService.start(context)
                                }
                                isServiceActive = !isServiceActive
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isServiceActive) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primary
                            ),
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text(if (isServiceActive) "Hentikan Layanan 24 Jam" else "Mulai Kamera 24 Jam")
                        }

                        if (hasPermissions) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        captureController.takePhoto(
                                            onSaved = { f ->
                                                usedMb = storageManager.getStorageUsedMb()
                                                savedFilesCount = storageManager.listRecordings().size
                                                onLocalSaved(f.name, true)
                                                Toast.makeText(context, "Foto tersimpan: ${f.name}", Toast.LENGTH_SHORT).show()
                                            },
                                            onError = { err ->
                                                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    },
                                    shape = CircleShape,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Foto Lokal")
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (isRecordingClip) {
                                            captureController.stopRecordingIfActive()
                                        } else {
                                            captureController.recordClip(
                                                durationSeconds = 15,
                                                onStarted = { isRecordingClip = true },
                                                onSaved = { f ->
                                                    isRecordingClip = false
                                                    usedMb = storageManager.getStorageUsedMb()
                                                    savedFilesCount = storageManager.listRecordings().size
                                                    onLocalSaved(f.name, false)
                                                    Toast.makeText(context, "Video tersimpan: ${f.name}", Toast.LENGTH_SHORT).show()
                                                },
                                                onError = { err ->
                                                    isRecordingClip = false
                                                    Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                                }
                                            )
                                        }
                                    },
                                    shape = CircleShape,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (isRecordingClip) "Stop Rekam" else "Rekam 15 dtk")
                                }
                            }
                        }
                    }
                }
            }
        }

        // QR Pairing Card
        item {
            SectionHeader("PAIRING QR SEKALI PAKAI")
            Spacer(Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.QrCode2, contentDescription = null, tint = Color.Black, modifier = Modifier.size(56.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Pindai dari HP Utama", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Gunakan akun Google yang sama untuk menautkan perangkat ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("KODE: $qrCode", fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall)
                            TextButton(onClick = { qrCode = "CBK-${Random.nextInt(1000, 9999)}" }) {
                                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Perbarui")
                            }
                        }
                    }
                }
            }
        }

        // Pengaturan Deteksi
        item {
            SectionHeader("PENGATURAN DETEKSI")
            Spacer(Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Deteksi Gerak On-Device ($motionCount)", style = MaterialTheme.typography.titleSmall)
                            Text("Rekam otomatis & kirim notifikasi", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = detection.motionEnabled,
                            onCheckedChange = { onUpdateDetection(detection.copy(motionEnabled = it)) }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Sensitivitas Gerakan", style = MaterialTheme.typography.titleSmall)
                        SegmentedOptionsRow(
                            options = listOf("rendah", "sedang", "tinggi"),
                            selected = detection.sensitivity,
                            onSelect = { onUpdateDetection(detection.copy(sensitivity = it)) }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Jeda Kejadian (Cooldown)", style = MaterialTheme.typography.titleSmall)
                            Text("${detection.cooldownSeconds} dtk", fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall)
                        }
                        SegmentedOptionsRow(
                            options = listOf("15 dtk", "30 dtk", "60 dtk"),
                            selected = "${detection.cooldownSeconds} dtk",
                            onSelect = { label ->
                                val sec = label.removeSuffix(" dtk").toIntOrNull() ?: 30
                                onUpdateDetection(detection.copy(cooldownSeconds = sec))
                            }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Hasil Rekam Otomatis", style = MaterialTheme.typography.titleSmall)
                        SegmentedOptionsRow(
                            options = listOf("Video Bersuara", "Foto HD"),
                            selected = if (detection.captureFormat == "video") "Video Bersuara" else "Foto HD",
                            onSelect = {
                                onUpdateDetection(
                                    detection.copy(captureFormat = if (it == "Foto HD") "photo" else "video")
                                )
                            }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Memori Lokal ($savedFilesCount file)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                String.format(Locale.US, "%.1f MB / %.0f GB", usedMb, detection.storageQuotaGb),
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        LinearProgressIndicator(
                            progress = { storageProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            if (autoCleanup48h) {
                                "Format otomatis setiap ${retentionHours / 24}x24 jam ($retentionHours jam)"
                            } else {
                                "Rekaman terlama dihapus otomatis saat kuota penuh"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FullSettingsScreen(
    settings: AppSettings,
    userEmail: String?,
    onUpdateSettings: (AppSettings) -> Unit,
    onUnlinkDevice: () -> Unit,
    onSignOut: (() -> Unit)? = null
) {
    var confirmUnlink by remember { mutableStateOf(false) }
    val accountLabel = userEmail?.takeIf { it.isNotBlank() } ?: "Lokal saja · Tanpa Google Drive"
    val avatarChar = userEmail?.firstOrNull()?.uppercaseChar()?.toString() ?: "L"

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "Pengaturan Perangkat",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Konfigurasi sistem untuk Mode Monitor & Mode Kamera",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Section 1: Penyimpanan Lokal (Tanpa Google Drive)
        item {
            SectionHeader("PENYIMPANAN PERANGKAT")
            Spacer(Modifier.height(6.dp))
            SettingsCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(avatarChar, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        }
                        Column {
                            Text(
                                if (userEmail != null) "Akun Terdaftar" else "Penyimpanan Memori HP",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                accountLabel,
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianColors.Success)
                            )
                            Text("Aktif", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingSwitchRow(
                    title = "Format Otomatis 2×24 Jam",
                    subtitle = "Hapus rekaman lebih lama dari 48 jam secara otomatis",
                    checked = settings.localAutoCleanup48h,
                    onCheckedChange = { onUpdateSettings(settings.copy(localAutoCleanup48h = it)) }
                )
            }
        }

        // Section 2: Video & Jaringan
        item {
            SectionHeader("VIDEO & JARINGAN")
            Spacer(Modifier.height(6.dp))
            SettingsCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Kualitas Live View", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "H.264 HW",
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    SegmentedOptionsRow(
                        options = listOf("720p", "480p", "360p"),
                        selected = settings.videoQuality,
                        onSelect = { onUpdateSettings(settings.copy(videoQuality = it)) }
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingSwitchRow(
                    title = "Mode Hemat Data",
                    subtitle = "Turun otomatis ke 480p di jaringan 4G/5G",
                    checked = settings.dataSaver,
                    onCheckedChange = { onUpdateSettings(settings.copy(dataSaver = it)) }
                )
            }
        }

        // Section 3: Daya & Keandalan 24 Jam
        item {
            SectionHeader("DAYA & KEANDALAN 24 JAM")
            Spacer(Modifier.height(6.dp))
            SettingsCard {
                SettingSwitchRow(
                    title = "Mode Hemat Baterai",
                    subtitle = "Matikan layar HP bekas saat merekam",
                    checked = settings.batterySaver,
                    onCheckedChange = { onUpdateSettings(settings.copy(batterySaver = it)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingSwitchRow(
                    title = "Peringatan Suhu Tinggi",
                    subtitle = "Kirim peringatan bila suhu melebihi 42°C",
                    checked = settings.thermalAlert,
                    onCheckedChange = { onUpdateSettings(settings.copy(thermalAlert = it)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingSwitchRow(
                    title = "Mulai Otomatis & Pulih",
                    subtitle = "Aktif kembali setelah HP menyala ulang",
                    checked = settings.autoStartBoot,
                    onCheckedChange = { onUpdateSettings(settings.copy(autoStartBoot = it)) }
                )
            }
        }

        // Section 4: Notifikasi & Integrasi
        item {
            SectionHeader("NOTIFIKASI & INTEGRASI")
            Spacer(Modifier.height(6.dp))
            SettingsCard {
                SettingSwitchRow(
                    title = "Notifikasi Deteksi Gerak",
                    subtitle = "Jeda antar-notifikasi 30 detik",
                    checked = settings.motionNotifications,
                    onCheckedChange = { onUpdateSettings(settings.copy(motionNotifications = it)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingSwitchRow(
                    title = "Server RTSP Lokal",
                    subtitle = "Port ${settings.rtspPort} · Wajib kata sandi",
                    checked = settings.rtspEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(rtspEnabled = it)) }
                )
                if (settings.rtspEnabled) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "rtsp://192.168.1.42:${settings.rtspPort}/live",
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                "User: cambekas · Pass: ••••••••",
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingSwitchRow(
                    title = "Tema Obsidian Gelap",
                    subtitle = "Mode gelap kontras rendah untuk malam hari",
                    checked = settings.darkTheme,
                    onCheckedChange = { onUpdateSettings(settings.copy(darkTheme = it)) }
                )
            }
        }

        // Destructive Actions: Keluar Akun & Putuskan Tautan Perangkat
        item {
            if (onSignOut != null) {
                OutlinedButton(
                    onClick = onSignOut,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Icon(Icons.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Keluar Akun")
                }
                Spacer(Modifier.height(10.dp))
            }
            if (!confirmUnlink) {
                OutlinedButton(
                    onClick = { confirmUnlink = true },
                    shape = CircleShape,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Icon(Icons.Outlined.LinkOff, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Putuskan Tautan Perangkat")
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Putuskan tautan kamera terakhir dari akun ini?", style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { confirmUnlink = false },
                                shape = CircleShape,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Batal")
                            }
                            Button(
                                onClick = {
                                    confirmUnlink = false
                                    onUnlinkDevice()
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Ya, Putuskan")
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            content()
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SegmentedOptionsRow(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { option ->
                val active = option == selected
                Surface(
                    onClick = { onSelect(option) },
                    shape = CircleShape,
                    color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun readBatteryTelemetry(context: Context): Pair<Int, Int> {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
    val tempTenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 320) ?: 320
    return pct to (tempTenths / 10)
}
