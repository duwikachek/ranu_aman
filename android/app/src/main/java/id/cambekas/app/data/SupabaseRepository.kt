package id.cambekas.app.data

import id.cambekas.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

data class CameraItem(
    val id: String,
    val name: String,
    val deviceModel: String,
    val lens: String = "belakang",
    val status: String = "live",
    val quality: String = "480p",
    val battery: Int = 94,
    val isCharging: Boolean = true,
    val temperature: Int = 33,
    val networkLabel: String = "Wi-Fi",
    val lastEventText: String = "Deteksi gerak aktif",
    val driveAuto: Boolean = true,
    val lowLightEnabled: Boolean = false,
    val flashlightEnabled: Boolean = false,
    val audioEnabled: Boolean = true,
    val zoom: Float = 1.0f
)

data class EventItem(
    val id: String,
    val cameraId: String,
    val cameraName: String,
    val title: String,
    val subtitle: String,
    val type: String,
    val timestamp: String,
    val resolution: String,
    val durationLabel: String,
    val syncStatus: String
)

object SampleData {
    val cameras = listOf(
        CameraItem(
            id = "teras",
            name = "Teras Depan",
            deviceModel = "Redmi Note 8",
            status = "live",
            quality = "480p",
            battery = 94,
            temperature = 33,
            networkLabel = "Wi-Fi Kuat",
            lastEventText = "Deteksi gerak aktif",
            driveAuto = true
        ),
        CameraItem(
            id = "kasir",
            name = "Kasir Utama",
            deviceModel = "Galaxy A10",
            status = "live",
            quality = "480p",
            battery = 81,
            temperature = 36,
            networkLabel = "4G LTE",
            lastEventText = "Gerakan 12 mnt lalu",
            driveAuto = true
        ),
        CameraItem(
            id = "kamar",
            name = "Kamar Bayi",
            deviceModel = "Oppo A5s",
            status = "low-light",
            quality = "360p",
            battery = 68,
            isCharging = false,
            temperature = 31,
            networkLabel = "Wi-Fi",
            lastEventText = "Audio sekitar aktif",
            driveAuto = false,
            lowLightEnabled = true
        )
    )

    val events = listOf(
        EventItem(
            id = "clip-1",
            cameraId = "teras",
            cameraName = "Teras Depan",
            title = "Teras Depan — Gerakan",
            subtitle = "15 Des 2026 · Sensitivitas Tinggi",
            type = "video",
            timestamp = "14:18 WIB",
            resolution = "720p",
            durationLabel = "00:32",
            syncStatus = "DRIVE"
        ),
        EventItem(
            id = "clip-2",
            cameraId = "kasir",
            cameraName = "Kasir Utama",
            title = "Kasir Utama — Gerakan",
            subtitle = "15 Des 2026 · Rekam Manual",
            type = "video",
            timestamp = "14:04 WIB",
            resolution = "480p",
            durationLabel = "00:24",
            syncStatus = "DRIVE"
        ),
        EventItem(
            id = "clip-3",
            cameraId = "kamar",
            cameraName = "Kamar Bayi",
            title = "Kamar Bayi — Foto HD",
            subtitle = "15 Des 2026 · Eksposur Malam",
            type = "photo",
            timestamp = "12:45 WIB",
            resolution = "HD",
            durationLabel = "FOTO",
            syncStatus = "LOKAL"
        )
    )
}

data class AuthResult(
    val accessToken: String? = null,
    val email: String? = null,
    val error: String? = null,
    val needsConfirmation: Boolean = false
)

class SupabaseRepository(
    var accessToken: String? = null
) {
    private val client = OkHttpClient()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    val isConfigured: Boolean
        get() = BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

    private fun authBearer(): String = accessToken ?: BuildConfig.SUPABASE_ANON_KEY

    suspend fun signIn(email: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext AuthResult(error = "Supabase belum dikonfigurasi")
        val payload = JSONObject().apply {
            put("email", email)
            put("password", password)
        }
        val request = Request.Builder()
            .url("${BuildConfig.SUPABASE_URL}/auth/v1/token?grant_type=password")
            .addHeader("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .post(payload.toString().toRequestBody(jsonType))
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val obj = runCatching { JSONObject(body) }.getOrNull()
                if (!response.isSuccessful) {
                    val msg = obj?.optString("error_description")
                        ?.takeIf { it.isNotBlank() }
                        ?: obj?.optString("msg")?.takeIf { it.isNotBlank() }
                        ?: "Email atau kata sandi salah"
                    return@use AuthResult(error = msg)
                }
                val token = obj?.optString("access_token").orEmpty()
                val userEmail = obj?.optJSONObject("user")?.optString("email") ?: email
                accessToken = token
                AuthResult(accessToken = token, email = userEmail)
            }
        }.getOrElse { AuthResult(error = it.message ?: "Gagal terhubung ke server") }
    }

    suspend fun signUp(email: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext AuthResult(error = "Supabase belum dikonfigurasi")
        val payload = JSONObject().apply {
            put("email", email)
            put("password", password)
        }
        val request = Request.Builder()
            .url("${BuildConfig.SUPABASE_URL}/auth/v1/signup")
            .addHeader("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .post(payload.toString().toRequestBody(jsonType))
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val obj = runCatching { JSONObject(body) }.getOrNull()
                if (!response.isSuccessful) {
                    val msg = obj?.optString("msg")?.takeIf { it.isNotBlank() }
                        ?: obj?.optString("error_description")?.takeIf { it.isNotBlank() }
                        ?: "Gagal mendaftarkan akun"
                    return@use AuthResult(error = msg)
                }
                val token = obj?.optString("access_token").orEmpty()
                if (token.isNotBlank()) {
                    val userEmail = obj?.optJSONObject("user")?.optString("email") ?: email
                    accessToken = token
                    AuthResult(accessToken = token, email = userEmail)
                } else {
                    AuthResult(needsConfirmation = true)
                }
            }
        }.getOrElse { AuthResult(error = it.message ?: "Gagal terhubung ke server") }
    }

    suspend fun fetchCameras(): List<CameraItem>? = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext null
        val request = Request.Builder()
            .url("${BuildConfig.SUPABASE_URL}/rest/v1/cameras?select=*&order=updated_at.desc")
            .addHeader("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .addHeader("Authorization", "Bearer ${authBearer()}")
            .get()
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val body = response.body?.string() ?: return@use null
                val arr = JSONArray(body)
                buildList<CameraItem> {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(
                            CameraItem(
                                id = obj.optString("id"),
                                name = obj.optString("name", "Kamera"),
                                deviceModel = obj.optString("device_model", "Android"),
                                lens = obj.optString("lens", "belakang"),
                                status = obj.optString("status", "live"),
                                quality = obj.optString("quality", "480p"),
                                battery = obj.optInt("battery", 100),
                                isCharging = obj.optBoolean("is_charging", true),
                                temperature = obj.optInt("temperature", 32),
                                networkLabel = obj.optString("network_label", "Wi-Fi"),
                                lastEventText = obj.optString("last_event_text", "Aktif"),
                                driveAuto = obj.optBoolean("drive_auto", true),
                                lowLightEnabled = obj.optBoolean("low_light_enabled", false),
                                flashlightEnabled = obj.optBoolean("flashlight_enabled", false),
                                audioEnabled = obj.optBoolean("audio_enabled", true),
                                zoom = obj.optDouble("zoom", 1.0).toFloat()
                            )
                        )
                    }
                }
            }
        }.getOrNull()
    }

    suspend fun upsertCamera(cam: CameraItem, pairingCode: String = "CBK-0000"): Boolean =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext false
            val payload = JSONObject().apply {
                put("id", cam.id)
                put("name", cam.name)
                put("device_model", cam.deviceModel)
                put("pairing_code", pairingCode)
                put("lens", cam.lens)
                put("status", cam.status)
                put("quality", cam.quality)
                put("battery", cam.battery)
                put("is_charging", cam.isCharging)
                put("temperature", cam.temperature)
                put("network_label", cam.networkLabel)
                put("network_type", if (cam.networkLabel.contains("4G")) "cellular" else "wifi")
                put("last_event_text", cam.lastEventText)
                put("drive_auto", cam.driveAuto)
                put("low_light_enabled", cam.lowLightEnabled)
                put("flashlight_enabled", cam.flashlightEnabled)
                put("audio_enabled", cam.audioEnabled)
                put("zoom", cam.zoom.toDouble())
                put("preview_image", "")
            }
            val request = Request.Builder()
                .url("${BuildConfig.SUPABASE_URL}/rest/v1/cameras")
                .addHeader("apikey", BuildConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer ${authBearer()}")
                .addHeader("Prefer", "resolution=merge-duplicates")
                .post(payload.toString().toRequestBody(jsonType))
                .build()
            runCatching {
                client.newCall(request).execute().use { it.isSuccessful }
            }.getOrDefault(false)
        }

    suspend fun deleteCamera(id: String): Boolean = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext false
        val request = Request.Builder()
            .url("${BuildConfig.SUPABASE_URL}/rest/v1/cameras?id=eq.$id")
            .addHeader("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .addHeader("Authorization", "Bearer ${authBearer()}")
            .delete()
            .build()
        runCatching {
            client.newCall(request).execute().use { it.isSuccessful }
        }.getOrDefault(false)
    }

    suspend fun fetchEvents(): List<EventItem>? = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext null
        val request = Request.Builder()
            .url("${BuildConfig.SUPABASE_URL}/rest/v1/events?select=*&order=created_at.desc")
            .addHeader("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .addHeader("Authorization", "Bearer ${authBearer()}")
            .get()
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val body = response.body?.string() ?: return@use null
                val arr = JSONArray(body)
                buildList<EventItem> {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(
                            EventItem(
                                id = obj.optString("id"),
                                cameraId = obj.optString("camera_id", "teras"),
                                cameraName = obj.optString("camera_name", "Kamera"),
                                title = obj.optString("title", "Gerakan terdeteksi"),
                                subtitle = obj.optString("subtitle", "15 Des 2026"),
                                type = obj.optString("type", "video"),
                                timestamp = obj.optString("timestamp", "-"),
                                resolution = obj.optString("resolution", "720p"),
                                durationLabel = obj.optString("duration_label", "00:15"),
                                syncStatus = obj.optString("sync_status", "LOKAL")
                            )
                        )
                    }
                }
            }
        }.getOrNull()
    }

    suspend fun insertEvent(evt: EventItem): Boolean = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext false
        val payload = JSONObject().apply {
            put("id", evt.id)
            put("camera_id", evt.cameraId)
            put("camera_name", evt.cameraName)
            put("title", evt.title)
            put("subtitle", evt.subtitle)
            put("type", evt.type)
            put("trigger", if (evt.subtitle.contains("Manual", ignoreCase = true)) "manual" else "motion")
            put("timestamp", evt.timestamp)
            put("date_label", "Hari Ini")
            put("resolution", evt.resolution)
            put("duration_sec", if (evt.type == "photo") 0 else 15)
            put("duration_label", evt.durationLabel)
            put("sync_status", evt.syncStatus)
            put("thumbnail", "")
        }

        val request = Request.Builder()
            .url("${BuildConfig.SUPABASE_URL}/rest/v1/events")
            .addHeader("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .addHeader("Authorization", "Bearer ${authBearer()}")
            .addHeader("Prefer", "resolution=merge-duplicates")
            .post(payload.toString().toRequestBody(jsonType))
            .build()

        runCatching {
            client.newCall(request).execute().use { it.isSuccessful }
        }.getOrDefault(false)
    }

    suspend fun deleteEvent(id: String): Boolean = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext false
        val request = Request.Builder()
            .url("${BuildConfig.SUPABASE_URL}/rest/v1/events?id=eq.$id")
            .addHeader("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .addHeader("Authorization", "Bearer ${authBearer()}")
            .delete()
            .build()
        runCatching {
            client.newCall(request).execute().use { it.isSuccessful }
        }.getOrDefault(false)
    }
}
