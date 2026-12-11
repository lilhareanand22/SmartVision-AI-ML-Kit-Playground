package android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.model

import android.graphics.Rect

data class ObjectDetectionConfig(
    val isStreamMode: Boolean = true,
    val enableMultipleObjects: Boolean = true,
    val enableClassification: Boolean = true
)

data class ObjectLabel(
    val text: String,
    val confidence: Float,
    val index: Int
)

data class DetectedObjectInfo(
    val trackingId: Int?,
    val boundingBox: Rect,
    val labels: List<ObjectLabel>
)

data class ObjectDetectionResult(
    val objects: List<DetectedObjectInfo>,
    val config: ObjectDetectionConfig
)
