package android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.data.processor

import android.ai.smartvisionaimlkitplayground.core.utils.awaitResult
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.DigitalInkResult
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkCandidate
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkRecognitionLanguage
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkStroke
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizer
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.recognition.Ink
import com.google.mlkit.vision.digitalink.recognition.RecognitionContext
import com.google.mlkit.vision.digitalink.recognition.WritingArea
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * Wraps Google ML Kit's [DigitalInkRecognizer] and [RemoteModelManager] to recognize
 * handwritten strokes into text, emojis, or drawn shapes across 300+ languages.
 */
class DigitalInkProcessor @Inject constructor() {

    private val recognizers = ConcurrentHashMap<String, DigitalInkRecognizer>()
    private val modelManager: RemoteModelManager by lazy { RemoteModelManager.getInstance() }

    suspend fun getSupportedLanguages(): List<InkRecognitionLanguage> {
        return popularTags.mapNotNull { (tag, name) ->
            val identifier = DigitalInkRecognitionModelIdentifier.fromLanguageTag(tag)
                ?: return@mapNotNull null
            val model = DigitalInkRecognitionModel.builder(identifier).build()
            val downloaded = runCatching {
                modelManager.isModelDownloaded(model).awaitResult()
            }.getOrDefault(false)
            InkRecognitionLanguage(
                languageTag = tag,
                displayName = name,
                isDownloaded = downloaded
            )
        }
    }

    suspend fun recognize(
        strokes: List<InkStroke>,
        languageTag: String,
        writingAreaWidth: Float,
        writingAreaHeight: Float
    ): DigitalInkResult {
        val identifier = DigitalInkRecognitionModelIdentifier.fromLanguageTag(languageTag)
            ?: throw IllegalArgumentException("Unsupported digital ink language tag: $languageTag")

        val model = DigitalInkRecognitionModel.builder(identifier).build()
        val isDownloaded = modelManager.isModelDownloaded(model).awaitResult()
        if (!isDownloaded) {
            modelManager.download(model, DownloadConditions.Builder().build()).awaitResult()
        }

        val recognizer = recognizers.getOrPut(languageTag) {
            DigitalInkRecognition.getClient(
                DigitalInkRecognizerOptions.builder(model).build()
            )
        }

        val inkBuilder = Ink.builder()
        strokes.forEach { stroke ->
            if (stroke.points.isNotEmpty()) {
                val strokeBuilder = Ink.Stroke.builder()
                stroke.points.forEach { pt ->
                    strokeBuilder.addPoint(Ink.Point.create(pt.x, pt.y, pt.timestampMillis))
                }
                inkBuilder.addStroke(strokeBuilder.build())
            }
        }
        val ink = inkBuilder.build()

        val result = if (writingAreaWidth > 0f && writingAreaHeight > 0f) {
            val context = RecognitionContext.builder()
                .setWritingArea(WritingArea(writingAreaWidth, writingAreaHeight))
                .build()
            recognizer.recognize(ink, context).awaitResult()
        } else {
            recognizer.recognize(ink).awaitResult()
        }

        return DigitalInkResult(
            candidates = result.candidates.map { candidate ->
                InkCandidate(
                    text = candidate.text,
                    score = candidate.score
                )
            },
            languageTag = languageTag
        )
    }

    fun close() {
        recognizers.values.forEach { recognizer ->
            runCatching { recognizer.close() }
        }
        recognizers.clear()
    }

    private companion object {
        val popularTags = listOf(
            "en-US" to "English (US)",
            "hi" to "Hindi",
            "es" to "Spanish",
            "ja" to "Japanese",
            "ko" to "Korean",
            "zxx-Zsye-x-emoji" to "Emoji",
            "zxx-Zsym-x-autodraw" to "Shapes"
        )
    }
}
