package android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model

import android.graphics.Rect

/**
 * Supported ML Kit Text Recognition v2 script models.
 */
enum class TextScript(val displayName: String) {
    LATIN("Latin"),
    CHINESE("Chinese"),
    DEVANAGARI("Devanagari"),
    JAPANESE("Japanese"),
    KOREAN("Korean")
}

/**
 * Domain model representing the complete OCR output for an image.
 */
data class RecognizedTextResult(
    val fullText: String,
    val blocks: List<RecognizedTextBlock>,
    val script: TextScript
)

data class RecognizedTextBlock(
    val text: String,
    val boundingBox: Rect?,
    val recognizedLanguage: String,
    val lines: List<RecognizedTextLine>
)

data class RecognizedTextLine(
    val text: String,
    val boundingBox: Rect?,
    val confidence: Float?,
    val recognizedLanguage: String,
    val elements: List<RecognizedTextElement>
)

data class RecognizedTextElement(
    val text: String,
    val boundingBox: Rect?,
    val confidence: Float?
)
