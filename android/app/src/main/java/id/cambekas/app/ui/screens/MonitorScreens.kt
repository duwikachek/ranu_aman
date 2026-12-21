package id.cambekas.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FiberManualRecord
import androidx.compose.material.icons.outlined.FlashlightOff
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.VideocamOff
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.cambekas.app.data.CameraItem
import id.cambekas.app.data.EventItem
import id.cambekas.app.ui.theme.ObsidianColors
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun MonitorListScreen(
    cameras: List<CameraItem>,
    dataSaver: Boolean,
    onSelectCamera: (String) -> Unit
) {
    var gridMode by remember { mutableStateOf(false) }
    val activeCount = cameras.count { it.status != "offline" }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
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
                        text = "Daftar Kamera",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "$activeCount perangkat aktif · ${if (dataSaver) "Hemat kuota" else "Standar"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { gridMode = !gridMode },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Icon(
                            imageVector = if (gridMode) Icons.Outlined.ViewAgenda else Icons.Outlined.GridView,
                            contentDescription = "Ubah tata letak",
                            modifier = Modifier
                                .padding(8.dp)
                                .size(18.dp)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = "${cameras.size} / 3",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        if (cameras.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Belum ada kamera terpasang",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Buka Mode Kamera di HP bekas, lalu tekan Pindai QR di kanan atas untuk menautkan kamera (maks. 3 kamera).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else if (!gridMode) {
            items(cameras, key = { it.id }) { cam ->
                CameraCard(cam = cam, compact = false, onClick = { onSelectCamera(cam.id) })
            }
        } else {
            val rows = cameras.chunked(2)
            items(rows) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { cam ->
                        Box(modifier = Modifier.weight(1f)) {
                            CameraCard(cam = cam, compact = true, onClick = { onSelectCamera(cam.id) })
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraCard(
    cam: CameraItem,
    compact: Boolean,
    onClick: () -> Unit
) {
    val isOffline = cam.status == "offline"
    val isLowLight = cam.status == "low-light" || cam.lowLightEnabled

    Card(
        onClick = onClick,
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
                    .background(ObsidianColors.DarkSurfaceLowest)
            ) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isOffline) Icons.Outlined.VideocamOff else Icons.Outlined.Videocam,
                        contentDescription = null,
                        tint = ObsidianColors.DarkOnSurfaceVariant,
                        modifier = Modifier.size(if (compact) 22.dp else 28.dp)
                    )
                    if (!compact) {
                        Text(
                            text = if (isOffline) "KAMERA OFFLINE" else "UMPAN VIDEO AKTIF",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = ObsidianColors.DarkOnSurfaceVariant
                        )
                    }
                }

                // Top status overlay
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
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
                                    .background(
                                        when {
                                            isOffline -> ObsidianColors.DarkError
                                            isLowLight -> ObsidianColors.Warning
                                            else -> ObsidianColors.Success
                                        }
                                    )
                            )
                            Text(
                                text = when {
                                    isOffline -> "OFFLINE"
                                    isLowLight && !compact -> "CAHAYA RENDAH"
                                    else -> "LIVE"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianColors.DarkOnSurface
                            )
                        }
                    }

                    if (!compact) {
                        Surface(
                            shape = CircleShape,
                            color = ObsidianColors.DarkSurfaceLowest.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, ObsidianColors.DarkOutlineVariant)
                        ) {
                            Text(
                                text = "${cam.quality} · 14:32 WIB",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = ObsidianColors.DarkOnSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                if (!compact) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = cam.lastEventText,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = ObsidianColors.DarkOnSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Buka 720p",
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianColors.DarkOnSurface
                            )
                            Icon(
                                imageVector = Icons.Outlined.OpenInFull,
                                contentDescription = null,
                                tint = ObsidianColors.DarkOnSurface,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(if (compact) 10.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = cam.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!compact) {
                            val modeInfo = when {
                                cam.driveAuto -> "Drive Otomatis"
                                cam.lowLightEnabled -> "Eksposur Malam"
                                cam.lens == "depan" -> "Kamera Depan"
                                else -> "Kamera Belakang"
                            }
                            Text(
                                text = "${cam.deviceModel} · $modeInfo",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!compact) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.BatteryChargingFull,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "${cam.battery}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Thermostat,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "${cam.temperature}°C",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (cam.networkLabel.contains("4G")) {
                                    Icons.Outlined.SignalCellularAlt
                                } else {
                                    Icons.Outlined.Wifi
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = cam.networkLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveViewScreen(
    cameras: List<CameraItem>,
    selectedCameraId: String,
    onSelectCamera: (String) -> Unit,
    onUpdateCamera: (String, (CameraItem) -> CameraItem) -> Unit,
    onCapturePhoto: (CameraItem) -> Unit,
    onSaveRecording: (CameraItem, Int) -> Unit
) {
    val camera = cameras.find { it.id == selectedCameraId } ?: cameras.firstOrNull()
    if (camera == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Belum ada kamera. Tekan Pindai QR untuk menautkan kamera.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }
    var isTalking by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var recordSeconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            while (true) {
                delay(1000)
                recordSeconds += 1
            }
        }
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Camera Switcher Pills
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cameras.forEach { cam ->
                    val selected = cam.id == camera.id
                    Surface(
                        onClick = { onSelectCamera(cam.id) },
                        shape = CircleShape,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (cam.lowLightEnabled) ObsidianColors.Warning else ObsidianColors.Success)
                            )
                            Text(
                                text = cam.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Viewport + Zoom + Quick Controls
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
                            .background(ObsidianColors.DarkSurfaceLowest)
                    ) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .border(1.dp, ObsidianColors.DarkOutlineVariant, RoundedCornerShape(4.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(ObsidianColors.DarkPrimary)
                                )
                            }
                            Text(
                                text = "${camera.name} · ${camera.quality}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = ObsidianColors.DarkOnSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    onClick = {
                                        val order = listOf("720p", "480p", "360p")
                                        val next = order[(order.indexOf(camera.quality) + 1) % order.size]
                                        onUpdateCamera(camera.id) { it.copy(quality = next) }
                                    },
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
                                                .background(ObsidianColors.Success)
                                        )
                                        Text(
                                            text = "LIVE ${camera.quality}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ObsidianColors.DarkOnSurface
                                        )
                                    }
                                }

                                if (isTalking) {
                                    Surface(shape = CircleShape, color = ObsidianColors.Success) {
                                        Text(
                                            text = "BICARA",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.Black,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                if (isRecording) {
                                    Surface(shape = CircleShape, color = ObsidianColors.DarkErrorContainer) {
                                        Text(
                                            text = "REC ${formatDuration(recordSeconds)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${camera.deviceModel} · Lensa ${if (camera.lens == "depan") "Depan" else "Belakang"}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = ObsidianColors.DarkOnSurfaceVariant
                            )
                            Text(
                                text = String.format(Locale.US, "%.1fx · 42 ms", camera.zoom),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = ObsidianColors.DarkOnSurface
                            )
                        }
                    }

                    // Digital Zoom Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Zoom",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        IconButton(
                            onClick = {
                                val next = (camera.zoom - 0.5f).coerceAtLeast(1.0f)
                                onUpdateCamera(camera.id) { it.copy(zoom = next) }
                            },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(Icons.Outlined.Remove, contentDescription = "Perkecil", modifier = Modifier.size(16.dp))
                        }
                        Slider(
                            value = camera.zoom,
                            onValueChange = { z -> onUpdateCamera(camera.id) { it.copy(zoom = z) } },
                            valueRange = 1f..4f,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                val next = (camera.zoom + 0.5f).coerceAtMost(4.0f)
                                onUpdateCamera(camera.id) { it.copy(zoom = next) }
                            },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = "Perbesar", modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = String.format(Locale.US, "%.1fx", camera.zoom),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // 4 Quick Control Buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuickControlTile(
                            icon = Icons.Outlined.FlipCameraAndroid,
                            label = if (camera.lens == "depan") "Depan" else "Belakang",
                            active = false,
                            onClick = {
                                onUpdateCamera(camera.id) {
                                    it.copy(lens = if (it.lens == "depan") "belakang" else "depan")
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        QuickControlTile(
                            icon = if (camera.flashlightEnabled) Icons.Outlined.FlashlightOn else Icons.Outlined.FlashlightOff,
                            label = "Senter",
                            active = camera.flashlightEnabled,
                            onClick = {
                                onUpdateCamera(camera.id) { it.copy(flashlightEnabled = !it.flashlightEnabled) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        QuickControlTile(
                            icon = Icons.Outlined.Nightlight,
                            label = "Malam",
                            active = camera.lowLightEnabled,
                            onClick = {
                                onUpdateCamera(camera.id) { it.copy(lowLightEnabled = !it.lowLightEnabled) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        QuickControlTile(
                            icon = if (camera.audioEnabled) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                            label = if (camera.audioEnabled) "Audio" else "Bisu",
                            active = false,
                            onClick = {
                                onUpdateCamera(camera.id) { it.copy(audioEnabled = !it.audioEnabled) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Walkie-Talkie Hold-to-Talk + Manual Record & Photo
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = CircleShape,
                    color = if (isTalking) ObsidianColors.Success else MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    isTalking = true
                                    tryAwaitRelease()
                                    isTalking = false
                                }
                            )
                        }
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isTalking) Icons.Outlined.GraphicEq else Icons.Outlined.Mic,
                            contentDescription = null,
                            tint = if (isTalking) Color.Black else MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isTalking) "Berbicara ke Kamera..." else "Tahan untuk Bicara",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isTalking) Color.Black else MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (isRecording) {
                                onSaveRecording(camera, recordSeconds.coerceAtLeast(5))
                                isRecording = false
                                recordSeconds = 0
                            } else {
                                recordSeconds = 0
                                isRecording = true
                            }
                        },
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(
                            imageVector = if (isRecording) Icons.Outlined.StopCircle else Icons.Outlined.FiberManualRecord,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isRecording) "Simpan (${formatDuration(recordSeconds)})" else "Rekam Manual")
                    }

                    OutlinedButton(
                        onClick = { onCapturePhoto(camera) },
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Foto HD")
                    }
                }
            }
        }

        // Telemetry Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryTile("Baterai", "${camera.battery}%", Modifier.weight(1f))
                TelemetryTile("Suhu", "${camera.temperature}°C", Modifier.weight(1f))
                TelemetryTile("Jaringan", camera.networkLabel, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun QuickControlTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = if (active) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TelemetryTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EventsGalleryScreen(
    events: List<EventItem>,
    cameras: List<CameraItem>,
    onDeleteEvent: (String) -> Unit,
    onShareEvent: (EventItem) -> Unit
) {
    var filterCam by remember { mutableStateOf("all") }
    var selectedId by remember(events) { mutableStateOf(events.firstOrNull()?.id ?: "") }
    var isPlaying by remember { mutableStateOf(false) }

    val selected = events.find { it.id == selectedId } ?: events.firstOrNull()
    val filtered = if (filterCam == "all") events else events.filter { it.cameraId == filterCam }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Analisis & Rekaman",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Pemutaran ulang klip gerak & arsip Drive",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = "14 HARI",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        if (selected != null) {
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
                                .background(ObsidianColors.DarkSurfaceLowest)
                        ) {
                            Row(
                                modifier = Modifier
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
                                                .background(if (selected.syncStatus == "DRIVE") ObsidianColors.Success else ObsidianColors.DarkPrimary)
                                        )
                                        Text(
                                            text = selected.syncStatus,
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
                                        text = "${selected.resolution} · ${selected.timestamp}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = FontFamily.Monospace,
                                        color = ObsidianColors.DarkOnSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (selected.type == "video") {
                                Surface(
                                    onClick = { isPlaying = !isPlaying },
                                    shape = CircleShape,
                                    color = ObsidianColors.DarkPrimary,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                            contentDescription = "Putar",
                                            tint = ObsidianColors.DarkOnPrimary
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                LinearProgressIndicator(
                                    progress = { if (selected.type == "photo") 1f else if (isPlaying) 0.7f else 0.4f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(CircleShape),
                                    color = ObsidianColors.DarkPrimary,
                                    trackColor = ObsidianColors.DarkSurfaceHighest
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (selected.type == "video") "00:14 / ${selected.durationLabel}" else "Foto Statis",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = FontFamily.Monospace,
                                        color = ObsidianColors.DarkOnSurface
                                    )
                                    Text(
                                        text = if (selected.type == "video") "Pra-rekam 3 dtk" else "Resolusi Tinggi",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = FontFamily.Monospace,
                                        color = ObsidianColors.DarkOnSurfaceVariant
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column {
                                Text(selected.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    selected.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                OutlinedButton(onClick = { onShareEvent(selected) }, shape = CircleShape) {
                                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Bagikan")
                                }
                                OutlinedButton(
                                    onClick = {
                                        isPlaying = false
                                        onDeleteEvent(selected.id)
                                    },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Icon(Icons.Outlined.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Hapus")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Analytics Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryTile("Hari Ini", "${events.size} Klip", Modifier.weight(1f))
                TelemetryTile("Memori HP", "1,8 GB", Modifier.weight(1f))
                TelemetryTile("Drive Sync", "100%", Modifier.weight(1f))
            }
        }

        // Camera Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filterItems = listOf("all" to "Semua") + cameras.map { it.id to it.name }
                filterItems.forEach { (id, label) ->
                    val active = filterCam == id
                    Surface(
                        onClick = { filterCam = id },
                        shape = CircleShape,
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                        border = if (active) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { evt ->
            val isSel = selected?.id == evt.id
            Card(
                onClick = {
                    selectedId = evt.id
                    isPlaying = false
                },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSel) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainer
                ),
                border = BorderStroke(
                    1.dp,
                    if (isSel) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(evt.cameraName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(evt.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${evt.timestamp} · ${evt.durationLabel} · ${evt.syncStatus}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = if (evt.type == "video") Icons.Outlined.PlayCircle else Icons.Outlined.PhotoCamera,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun QrPairingDialog(
    cameraCount: Int,
    maxCameras: Int = 3,
    onDismiss: () -> Unit,
    onPairCamera: (name: String, model: String, code: String) -> Unit
) {
    var code by remember { mutableStateOf("CBK-7419") }
    var name by remember { mutableStateOf("Gudang Belakang") }
    var model by remember { mutableStateOf("Vivo Y12") }
    val atLimit = cameraCount >= maxCameras

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        title = {
            Column {
                Text("Pindai QR Pairing", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "Maksimal $maxCameras kamera ($cameraCount/$maxCameras terpasang)",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianColors.DarkSurfaceLowest),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.QrCode2,
                            contentDescription = null,
                            tint = ObsidianColors.DarkPrimary,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            "Masukkan kode QR dari HP Mode Kamera",
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianColors.DarkOnSurfaceVariant
                        )
                    }
                }
                if (atLimit) {
                    Text(
                        "Batas MVP 3 kamera aktif sudah tercapai. Putuskan tautan salah satu kamera di Pengaturan terlebih dahulu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ObsidianColors.Warning
                    )
                } else {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text("Kode Pairing") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Lokasi") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it },
                        label = { Text("Perangkat") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            if (!atLimit) {
                Button(
                    onClick = {
                        onPairCamera(
                            name.ifBlank { "Kamera Baru" },
                            model.ifBlank { "Android HP Bekas" },
                            code.ifBlank { "CBK-0000" }
                        )
                        onDismiss()
                    }
                ) {
                    Text("Tautkan Kamera")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}

private fun formatDuration(sec: Int): String {
    val m = sec / 60
    val s = sec % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}
