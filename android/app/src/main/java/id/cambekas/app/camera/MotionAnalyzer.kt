package id.cambekas.app.camera

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import kotlin.math.abs

/**
 * Deteksi gerak on-device berbasis selisih luminance (grayscale Y-plane)
 * sesuai PRD 4.4 & 6 agar ringan di HP Android 5.0+ (API 21).
 */
class MotionAnalyzer(
    private val sensitivityThreshold: () -> Int = { 22 },
    private val cooldownMs: () -> Long = { 30_000L },
    private val onMotionDetected: (score: Int) -> Unit
) : ImageAnalysis.Analyzer {

    private var previousSample: IntArray? = null
    private var lastTriggerTimeMs = 0L

    override fun analyze(image: ImageProxy) {
        try {
            val yPlane = image.planes.firstOrNull() ?: return
            val buffer = yPlane.buffer
            val size = buffer.remaining()
            if (size == 0) return

            // Downsample every 16th byte for low CPU usage
            val step = 16
            val sampleSize = size / step
            val current = IntArray(sampleSize)
            var idx = 0
            var pos = 0
            while (pos < size && idx < sampleSize) {
                current[idx++] = buffer.get(pos).toInt() and 0xFF
                pos += step
            }

            val prev = previousSample
            previousSample = current
            if (prev == null || prev.size != current.size) return

            var diffSum = 0L
            for (i in current.indices) {
                diffSum += abs(current[i] - prev[i])
            }
            val avgDiff = (diffSum / current.size).toInt()

            val now = System.currentTimeMillis()
            if (avgDiff >= sensitivityThreshold() && (now - lastTriggerTimeMs) >= cooldownMs()) {
                lastTriggerTimeMs = now
                onMotionDetected(avgDiff)
            }
        } finally {
            image.close()
        }
    }
}
