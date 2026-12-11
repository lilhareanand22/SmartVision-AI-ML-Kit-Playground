package android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model

data class InkPoint(
    val x: Float,
    val y: Float,
    val timestampMillis: Long
)

data class InkStroke(
    val points: List<InkPoint>
)

data class InkRecognitionLanguage(
    val languageTag: String,
    val displayName: String,
    val isDownloaded: Boolean = false
)

data class InkCandidate(
    val text: String,
    val score: Float?
)

data class DigitalInkResult(
    val candidates: List<InkCandidate>,
    val languageTag: String
)
