package id.cambekas.app.data

import android.content.Context

data class AppSettings(
    val googleEmail: String = "Perangkat Lokal (Tanpa Cloud)",
    val localAutoCleanup48h: Boolean = true,
    val retentionHours: Int = 48,
    val videoQuality: String = "720p",
    val dataSaver: Boolean = true,
    val batterySaver: Boolean = true,
    val thermalAlert: Boolean = true,
    val autoStartBoot: Boolean = true,
    val motionNotifications: Boolean = true,
    val rtspEnabled: Boolean = false,
    val rtspPort: Int = 8554,
    val darkTheme: Boolean = true
)

data class DetectionSettings(
    val motionEnabled: Boolean = true,
    val sensitivity: String = "tinggi",
    val cooldownSeconds: Int = 30,
    val captureFormat: String = "video",
    val storageUsedGb: Float = 1.8f,
    val storageQuotaGb: Float = 4.0f
)

class PrefsStore(context: Context) {
    private val prefs = context.getSharedPreferences("cambekas_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): AppSettings = AppSettings(
        googleEmail = prefs.getString("google_email", "Perangkat Lokal (Tanpa Cloud)")
            ?: "Perangkat Lokal (Tanpa Cloud)",
        localAutoCleanup48h = prefs.getBoolean("local_auto_cleanup_48h", true),
        retentionHours = prefs.getInt("retention_hours", 48),
        videoQuality = prefs.getString("video_quality", "720p") ?: "720p",
        dataSaver = prefs.getBoolean("data_saver", true),
        batterySaver = prefs.getBoolean("battery_saver", true),
        thermalAlert = prefs.getBoolean("thermal_alert", true),
        autoStartBoot = prefs.getBoolean("auto_start_boot", true),
        motionNotifications = prefs.getBoolean("motion_notifications", true),
        rtspEnabled = prefs.getBoolean("rtsp_enabled", false),
        rtspPort = prefs.getInt("rtsp_port", 8554),
        darkTheme = prefs.getBoolean("dark_theme", true)
    )

    fun saveSettings(s: AppSettings) {
        prefs.edit()
            .putString("google_email", s.googleEmail)
            .putBoolean("local_auto_cleanup_48h", s.localAutoCleanup48h)
            .putInt("retention_hours", s.retentionHours)
            .putString("video_quality", s.videoQuality)
            .putBoolean("data_saver", s.dataSaver)
            .putBoolean("battery_saver", s.batterySaver)
            .putBoolean("thermal_alert", s.thermalAlert)
            .putBoolean("auto_start_boot", s.autoStartBoot)
            .putBoolean("motion_notifications", s.motionNotifications)
            .putBoolean("rtsp_enabled", s.rtspEnabled)
            .putInt("rtsp_port", s.rtspPort)
            .putBoolean("dark_theme", s.darkTheme)
            .apply()
    }

    fun loadDetection(): DetectionSettings = DetectionSettings(
        motionEnabled = prefs.getBoolean("det_motion_enabled", true),
        sensitivity = prefs.getString("det_sensitivity", "tinggi") ?: "tinggi",
        cooldownSeconds = prefs.getInt("det_cooldown_sec", 30),
        captureFormat = prefs.getString("det_capture_format", "video") ?: "video",
        storageUsedGb = prefs.getFloat("det_storage_used_gb", 1.8f),
        storageQuotaGb = prefs.getFloat("det_storage_quota_gb", 4.0f)
    )

    fun saveDetection(d: DetectionSettings) {
        prefs.edit()
            .putBoolean("det_motion_enabled", d.motionEnabled)
            .putString("det_sensitivity", d.sensitivity)
            .putInt("det_cooldown_sec", d.cooldownSeconds)
            .putString("det_capture_format", d.captureFormat)
            .putFloat("det_storage_used_gb", d.storageUsedGb)
            .putFloat("det_storage_quota_gb", d.storageQuotaGb)
            .apply()
    }

    fun loadAuthToken(): String? = prefs.getString("auth_access_token", null)

    fun loadAuthEmail(): String? = prefs.getString("auth_user_email", null)

    fun saveAuthSession(token: String, email: String) {
        prefs.edit()
            .putString("auth_access_token", token)
            .putString("auth_user_email", email)
            .apply()
    }

    fun clearAuthSession() {
        prefs.edit()
            .remove("auth_access_token")
            .remove("auth_user_email")
            .apply()
    }
}
