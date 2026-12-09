package android.ai.smartvisionaimlkitplayground.core.camera

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage

/**
 * Metadata describing the analyzed camera frame's dimensions and sensor rotation.
 * Used by UI overlays to scale and map ML Kit bounding boxes/landmarks onto the PreviewView.
 */
data class FrameInfo(
    val width: Int,
    val height: Int,
    val rotationDegrees: Int,
    val isFrontCamera: Boolean = false
) {
    /**
     * Effective width after applying sensor rotation.
     */
    val rotatedWidth: Int
        get() = if (rotationDegrees == 90 || rotationDegrees == 270) height else width

    /**
     * Effective height after applying sensor rotation.
     */
    val rotatedHeight: Int
        get() = if (rotationDegrees == 90 || rotationDegrees == 270) width else height
}

/**
 * Callback interface allowing any ML Kit Vision processor to plug into CameraX's
 * [ImageAnalysis] pipeline.
 *
 * Implementations MUST invoke [onComplete] when ML Kit finishes processing (whether
 * successful or failed) so the underlying [ImageProxy] is closed and the next frame
 * can be delivered.
 */
fun interface ImageAnalyzerCallback {
    fun analyze(
        inputImage: InputImage,
        frameInfo: FrameInfo,
        onComplete: () -> Unit
    )
}

/**
 * Reusable [ImageAnalysis.Analyzer] adapter that safely converts CameraX [ImageProxy]
 * frames into ML Kit [InputImage] objects and guarantees [ImageProxy.close] execution.
 */
class MlKitImageAnalyzer(
    private val isFrontCamera: () -> Boolean = { false },
    private val callback: ImageAnalyzerCallback
) : ImageAnalysis.Analyzer {

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val rotationDegrees = imageProxy.imageInfo.rotationDegrees
        val frameInfo = FrameInfo(
            width = imageProxy.width,
            height = imageProxy.height,
            rotationDegrees = rotationDegrees,
            isFrontCamera = isFrontCamera()
        )

        try {
            val inputImage = InputImage.fromMediaImage(mediaImage, rotationDegrees)
            callback.analyze(inputImage, frameInfo) {
                imageProxy.close()
            }
        } catch (e: Exception) {
            imageProxy.close()
        }
    }
}
