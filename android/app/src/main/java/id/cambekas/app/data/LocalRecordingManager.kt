package id.cambekas.app.data

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Mengelola penyimpanan rekaman lokal pada memori perangkat
 * dengan pembersihan otomatis setiap 2x24 jam (48 jam) dan batas kuota.
 */
class LocalRecordingManager(private val context: Context) {

    fun getRecordingsDir(): File {
        val base = context.getExternalFilesDir("recordings") ?: File(context.filesDir, "recordings")
        if (!base.exists()) {
            base.mkdirs()
        }
        return base
    }

    fun createPhotoFile(prefix: String = "cam"): File {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return File(getRecordingsDir(), "${prefix}_IMG_${stamp}.jpg")
    }

    fun createVideoFile(prefix: String = "cam"): File {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return File(getRecordingsDir(), "${prefix}_VID_${stamp}.mp4")
    }

    fun listRecordings(): List<File> {
        return getRecordingsDir()
            .listFiles()
            ?.filter { it.isFile && (it.name.endsWith(".mp4") || it.name.endsWith(".jpg")) }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    fun getStorageUsedGb(): Float {
        val totalBytes = listRecordings().sumOf { it.length() }
        return totalBytes.toFloat() / (1024f * 1024f * 1024f)
    }

    fun getStorageUsedMb(): Float {
        val totalBytes = listRecordings().sumOf { it.length() }
        return totalBytes.toFloat() / (1024f * 1024f)
    }

    /**
     * Menghapus file yang usianya lebih dari [retentionHours] (default 48 jam = 2x24 jam)
     * dan menjaga ukuran total tetap di bawah [maxQuotaBytes].
     */
    fun cleanupExpiredRecordings(
        retentionHours: Int = 48,
        maxQuotaBytes: Long = 2L * 1024L * 1024L * 1024L
    ): Int {
        val now = System.currentTimeMillis()
        val maxAgeMs = retentionHours * 60L * 60L * 1000L
        var deletedCount = 0

        val files = listRecordings().toMutableList()

        // 1. Hapus semua file yang lebih tua dari 2x24 jam
        val iterator = files.iterator()
        while (iterator.hasNext()) {
            val file = iterator.next()
            if ((now - file.lastModified()) > maxAgeMs) {
                if (file.delete()) {
                    deletedCount++
                    iterator.remove()
                }
            }
        }

        // 2. Jika kuota masih penuh, hapus dari yang paling lama
        var totalSize = files.sumOf { it.length() }
        val oldestFirst = files.sortedBy { it.lastModified() }
        for (file in oldestFirst) {
            if (totalSize <= maxQuotaBytes) break
            val size = file.length()
            if (file.delete()) {
                totalSize -= size
                deletedCount++
            }
        }

        return deletedCount
    }
}
