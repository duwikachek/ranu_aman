package id.cambekas.app.camera

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import id.cambekas.app.data.LocalRecordingManager
import java.io.File
import java.util.concurrent.Executors

class CameraCaptureController(
    private val context: Context,
    private val storage: LocalRecordingManager
) {
    internal var imageCapture: ImageCapture? = null
    internal var videoCapture: VideoCapture<Recorder>? = null
    private var activeRecording: Recording? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    val isRecording: Boolean
        get() = activeRecording != null

    fun takePhoto(
        onSaved: (File) -> Unit,
        onError: (String) -> Unit
    ) {
        val capture = imageCapture ?: run {
            onError("Kamera belum siap")
            return
        }
        val file = storage.createPhotoFile()
        val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    onSaved(file)
                }

                override fun onError(exception: ImageCaptureException) {
                    onError(exception.message ?: "Gagal menyimpan foto")
                }
            }
        )
    }

    fun recordClip(
        durationSeconds: Int = 15,
        onStarted: () -> Unit,
        onSaved: (File) -> Unit,
        onError: (String) -> Unit
    ) {
        val vc = videoCapture ?: run {
            onError("Perekam video belum siap")
            return
        }
        if (activeRecording != null) {
            activeRecording?.stop()
            return
        }

        val file = storage.createVideoFile()
        val outputOptions = FileOutputOptions.Builder(file).build()
        val hasAudio = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        var pending = vc.output.prepareRecording(context, outputOptions)
        if (hasAudio) {
            pending = pending.withAudioEnabled()
        }

        activeRecording = pending.start(ContextCompat.getMainExecutor(context)) { event ->
            when (event) {
                is VideoRecordEvent.Start -> onStarted()
                is VideoRecordEvent.Finalize -> {
                    activeRecording = null
                    if (event.hasError()) {
                        file.delete()
                        onError("Gagal merekam klip (${event.error})")
                    } else {
                        onSaved(file)
                    }
                }
            }
        }

        mainHandler.postDelayed({
            activeRecording?.stop()
        }, durationSeconds * 1000L)
    }

    fun stopRecordingIfActive() {
        activeRecording?.stop()
    }
}

@Composable
fun CameraPreviewBox(
    modifier: Modifier = Modifier,
    controller: CameraCaptureController,
    useFrontLens: Boolean,
    torchEnabled: Boolean,
    zoomRatio: Float,
    motionEnabled: Boolean,
    onMotionDetected: (Int) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            controller.stopRecordingIfActive()
            analysisExecutor.shutdown()
        }
    }

    LaunchedEffect(useFrontLens, motionEnabled) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }

            val imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()

            val recorder = Recorder.Builder()
                .setQualitySelector(QualitySelector.from(Quality.SD))
                .build()
            val videoCapture = VideoCapture.withOutput(recorder)

            controller.imageCapture = imageCapture
            controller.videoCapture = videoCapture

            val selector = if (useFrontLens) {
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }

            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .apply {
                    if (motionEnabled) {
                        setAnalyzer(
                            analysisExecutor,
                            MotionAnalyzer(
                                onMotionDetected = onMotionDetected
                            )
                        )
                    }
                }

            try {
                cameraProvider.unbindAll()
                boundCamera = if (motionEnabled) {
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        selector,
                        preview,
                        imageCapture,
                        videoCapture,
                        imageAnalysis
                    )
                } else {
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        selector,
                        preview,
                        imageCapture,
                        videoCapture
                    )
                }
            } catch (e: Exception) {
                Log.e("CamBekas", "Gagal mengikat CameraX", e)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    LaunchedEffect(boundCamera, torchEnabled) {
        boundCamera?.cameraControl?.enableTorch(torchEnabled)
    }

    LaunchedEffect(boundCamera, zoomRatio) {
        boundCamera?.cameraControl?.setZoomRatio(zoomRatio.coerceAtLeast(1f))
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
