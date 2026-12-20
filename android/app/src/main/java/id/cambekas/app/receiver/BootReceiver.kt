package id.cambekas.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import id.cambekas.app.service.CameraForegroundService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = context.getSharedPreferences("cambekas_prefs", Context.MODE_PRIVATE)
            val autoStart = prefs.getBoolean("auto_start_boot", true)
            if (autoStart) {
                CameraForegroundService.start(context)
            }
        }
    }
}
