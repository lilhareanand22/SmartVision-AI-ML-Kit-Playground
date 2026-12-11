package android.ai.smartvisionaimlkitplayground.feature.imagelabeling.domain.model

data class DetectedLabel(
    val text: String,
    val confidence: Float,
    val index: Int
)

data class ImageLabelingResult(
    val labels: List<DetectedLabel>,
    val confidenceThreshold: Float
)
