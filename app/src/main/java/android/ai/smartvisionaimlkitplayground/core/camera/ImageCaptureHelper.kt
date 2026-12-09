package android.ai.smartvisionaimlkitplayground.core.camera

import android.content.Context
import android.graphics.Bitmap
import android.ai.smartvisionaimlkitplayground.core.utils.BitmapUtils
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Helper for capturing still photos from [CameraXManager] as upright [Bitmap] instances
 * or temporary JPEG files for downstream ML Kit processing.
 */
class ImageCaptureHelper @Inject constructor() {

    /**
     * Captures a single photo from [cameraXManager] and suspends until an upright [Bitmap]
     * is produced or an error occurs.
     */
    suspend fun captureBitmap(cameraXManager: CameraXManager): Bitmap {
        return suspendCancellableCoroutine { continuation ->
            cameraXManager.captureBitmap(
                onCaptured = { bitmap ->
                    if (continuation.isActive) {
                        continuation.resume(bitmap)
                    }
                },
                onError = { error ->
                    if (continuation.isActive) {
                        continuation.resumeWithException(error)
                    }
                }
            )
        }
    }

    /**
     * Saves a [Bitmap] into the app's cache directory as a JPEG file and returns the [File].
     */
    fun saveBitmapToCache(
        context: Context,
        bitmap: Bitmap,
        fileNamePrefix: String = "smartvision_capture",
        quality: Int = 92
    ): File {
        val cacheDir = File(context.cacheDir, "captured_images").apply {
            if (!exists()) mkdirs()
        }
        val outputFile = File(cacheDir, "${fileNamePrefix}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outputFile).use { stream ->
            val bytes = BitmapUtils.toJpegByteArray(bitmap, quality)
            stream.write(bytes)
            stream.flush()
        }
        return outputFile
    }
}
