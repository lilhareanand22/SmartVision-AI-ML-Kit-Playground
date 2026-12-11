package android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.data.processor

import android.ai.smartvisionaimlkitplayground.core.utils.awaitResult
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationEffectMode
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationMaskResult
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationMode
import android.graphics.Bitmap
import android.graphics.Color
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.Segmentation
import com.google.mlkit.vision.segmentation.Segmenter
import com.google.mlkit.vision.segmentation.selfie.SelfieSegmenterOptions
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * Wraps Google ML Kit's [Segmenter] for real-time and single-image selfie segmentation,
 * converting the raw float confidence mask into an ARGB [Bitmap] overlay off the main thread.
 */
class SelfieSegmentationProcessor @Inject constructor() {

    private val segmenters = ConcurrentHashMap<SegmentationMode, Segmenter>()

    suspend fun process(
        inputImage: InputImage,
        mode: SegmentationMode,
        effectMode: SegmentationEffectMode
    ): SegmentationMaskResult {
        val segmenter = getOrCreateSegmenter(mode)
        val mask = segmenter.process(inputImage).awaitResult()

        val maskWidth = mask.width
        val maskHeight = mask.height
        val buffer = mask.buffer
        buffer.rewind()

        val totalPixels = maskWidth * maskHeight
        val pixels = IntArray(totalPixels)
        var foregroundCount = 0

        for (i in 0 until totalPixels) {
            val fgConfidence = buffer.float.coerceIn(0f, 1f)
            if (fgConfidence >= FOREGROUND_THRESHOLD) {
                foregroundCount++
            }
            val bgConfidence = 1f - fgConfidence
            pixels[i] = colorForPixel(fgConfidence, bgConfidence, effectMode)
        }

        val maskBitmap = Bitmap.createBitmap(
            pixels,
            maskWidth,
            maskHeight,
            Bitmap.Config.ARGB_8888
        )

        val foregroundRatio = if (totalPixels > 0) {
            foregroundCount.toFloat() / totalPixels
        } else {
            0f
        }

        return SegmentationMaskResult(
            maskBitmap = maskBitmap,
            maskWidth = maskWidth,
            maskHeight = maskHeight,
            foregroundRatio = foregroundRatio,
            mode = mode
        )
    }

    private fun colorForPixel(
        fgConfidence: Float,
        bgConfidence: Float,
        effectMode: SegmentationEffectMode
    ): Int {
        return when (effectMode) {
            SegmentationEffectMode.MASK_OVERLAY -> {
                if (fgConfidence >= FOREGROUND_THRESHOLD) {
                    Color.argb((fgConfidence * 60).toInt(), 0, 229, 255)
                } else {
                    Color.argb((bgConfidence * 155).toInt(), 180, 0, 120)
                }
            }

            SegmentationEffectMode.BACKGROUND_DIM -> {
                val alpha = (bgConfidence * 210).toInt().coerceIn(0, 210)
                Color.argb(alpha, 12, 14, 24)
            }

            SegmentationEffectMode.BACKGROUND_COLOR -> {
                val alpha = (bgConfidence * 255).toInt().coerceIn(0, 255)
                Color.argb(alpha, 24, 58, 122)
            }

            SegmentationEffectMode.GREEN_SCREEN -> {
                val alpha = (bgConfidence * 255).toInt().coerceIn(0, 255)
                Color.argb(alpha, 0, 200, 83)
            }
        }
    }

    private fun getOrCreateSegmenter(mode: SegmentationMode): Segmenter {
        return segmenters.getOrPut(mode) {
            val mlKitMode = when (mode) {
                SegmentationMode.STREAM -> SelfieSegmenterOptions.STREAM_MODE
                SegmentationMode.SINGLE_IMAGE -> SelfieSegmenterOptions.SINGLE_IMAGE_MODE
            }
            val options = SelfieSegmenterOptions.Builder()
                .setDetectorMode(mlKitMode)
                .enableRawSizeMask()
                .build()
            Segmentation.getClient(options)
        }
    }

    fun close() {
        segmenters.values.forEach { segmenter ->
            runCatching { segmenter.close() }
        }
        segmenters.clear()
    }

    private companion object {
        const val FOREGROUND_THRESHOLD = 0.5f
    }
}
