package android.ai.smartvisionaimlkitplayground.feature.objectdetection.data.processor

import android.ai.smartvisionaimlkitplayground.core.utils.awaitResult
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.model.DetectedObjectInfo
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.model.ObjectDetectionConfig
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.model.ObjectDetectionResult
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.model.ObjectLabel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.objects.DetectedObject
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.ObjectDetector
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * Wraps Google ML Kit's [ObjectDetector] with cached configurations for
 * Stream vs Single-Image mode, Multiple Objects, and Coarse Classification.
 */
class ObjectDetectionProcessor @Inject constructor() {

    private val detectors = ConcurrentHashMap<ObjectDetectionConfig, ObjectDetector>()

    suspend fun process(
        inputImage: InputImage,
        config: ObjectDetectionConfig
    ): ObjectDetectionResult {
        val detector = getOrCreateDetector(config)
        val objects = detector.process(inputImage).awaitResult()
        return ObjectDetectionResult(
            objects = objects.map { it.toDomain() },
            config = config
        )
    }

    private fun getOrCreateDetector(config: ObjectDetectionConfig): ObjectDetector {
        return detectors.getOrPut(config) {
            val builder = ObjectDetectorOptions.Builder()
                .setDetectorMode(
                    if (config.isStreamMode) {
                        ObjectDetectorOptions.STREAM_MODE
                    } else {
                        ObjectDetectorOptions.SINGLE_IMAGE_MODE
                    }
                )
            if (config.enableMultipleObjects) {
                builder.enableMultipleObjects()
            }
            if (config.enableClassification) {
                builder.enableClassification()
            }
            ObjectDetection.getClient(builder.build())
        }
    }

    fun close() {
        detectors.values.forEach { detector ->
            runCatching { detector.close() }
        }
        detectors.clear()
    }

    private fun DetectedObject.toDomain(): DetectedObjectInfo {
        return DetectedObjectInfo(
            trackingId = trackingId,
            boundingBox = boundingBox,
            labels = labels.map { label ->
                ObjectLabel(
                    text = label.text,
                    confidence = label.confidence,
                    index = label.index
                )
            }
        )
    }
}
