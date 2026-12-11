package android.ai.smartvisionaimlkitplayground.feature.imagelabeling.data.processor

import android.ai.smartvisionaimlkitplayground.core.utils.awaitResult
import android.ai.smartvisionaimlkitplayground.feature.imagelabeling.domain.model.DetectedLabel
import android.ai.smartvisionaimlkitplayground.feature.imagelabeling.domain.model.ImageLabelingResult
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeler
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import javax.inject.Inject

/**
 * Wraps Google ML Kit's [ImageLabeler] (400+ general-purpose entities).
 * Uses a low internal threshold (0.1f) so the UI confidence slider can filter
 * predictions dynamically without recreating native TFLite labeler instances.
 */
class ImageLabelingProcessor @Inject constructor() {

    private var labeler: ImageLabeler? = null

    suspend fun process(
        inputImage: InputImage,
        confidenceThreshold: Float
    ): ImageLabelingResult {
        val client = getOrCreateLabeler()
        val labels = client.process(inputImage).awaitResult()
            .asSequence()
            .filter { it.confidence >= confidenceThreshold }
            .sortedByDescending { it.confidence }
            .map { label ->
                DetectedLabel(
                    text = label.text,
                    confidence = label.confidence,
                    index = label.index
                )
            }
            .toList()

        return ImageLabelingResult(
            labels = labels,
            confidenceThreshold = confidenceThreshold
        )
    }

    private fun getOrCreateLabeler(): ImageLabeler {
        return labeler ?: synchronized(this) {
            labeler ?: ImageLabeling.getClient(
                ImageLabelerOptions.Builder()
                    .setConfidenceThreshold(MIN_INTERNAL_THRESHOLD)
                    .build()
            ).also { labeler = it }
        }
    }

    fun close() {
        runCatching { labeler?.close() }
        labeler = null
    }

    private companion object {
        const val MIN_INTERNAL_THRESHOLD = 0.1f
    }
}
