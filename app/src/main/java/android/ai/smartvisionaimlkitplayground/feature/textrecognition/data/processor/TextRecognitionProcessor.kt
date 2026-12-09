package android.ai.smartvisionaimlkitplayground.feature.textrecognition.data.processor

import android.ai.smartvisionaimlkitplayground.core.utils.awaitResult
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.RecognizedTextBlock
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.RecognizedTextElement
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.RecognizedTextLine
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.RecognizedTextResult
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.TextScript
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.japanese.JapaneseTextRecognizerOptions
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * Wraps Google ML Kit's [TextRecognizer] for Latin, Chinese, Devanagari,
 * Japanese, and Korean scripts, lazily instantiating and caching clients per script.
 */
class TextRecognitionProcessor @Inject constructor() {

    private val recognizers = ConcurrentHashMap<TextScript, TextRecognizer>()

    suspend fun process(inputImage: InputImage, script: TextScript): RecognizedTextResult {
        val recognizer = getOrCreateRecognizer(script)
        val visionText = recognizer.process(inputImage).awaitResult()
        return visionText.toDomain(script)
    }

    private fun getOrCreateRecognizer(script: TextScript): TextRecognizer {
        return recognizers.getOrPut(script) {
            when (script) {
                TextScript.LATIN -> TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                TextScript.CHINESE -> TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
                TextScript.DEVANAGARI -> TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())
                TextScript.JAPANESE -> TextRecognition.getClient(JapaneseTextRecognizerOptions.Builder().build())
                TextScript.KOREAN -> TextRecognition.getClient(KoreanTextRecognizerOptions.Builder().build())
            }
        }
    }

    fun close() {
        recognizers.values.forEach { recognizer ->
            runCatching { recognizer.close() }
        }
        recognizers.clear()
    }

    private fun Text.toDomain(script: TextScript): RecognizedTextResult {
        return RecognizedTextResult(
            fullText = text,
            script = script,
            blocks = textBlocks.map { block ->
                RecognizedTextBlock(
                    text = block.text,
                    boundingBox = block.boundingBox,
                    recognizedLanguage = block.recognizedLanguage,
                    lines = block.lines.map { line ->
                        RecognizedTextLine(
                            text = line.text,
                            boundingBox = line.boundingBox,
                            confidence = line.confidence,
                            recognizedLanguage = line.recognizedLanguage,
                            elements = line.elements.map { element ->
                                RecognizedTextElement(
                                    text = element.text,
                                    boundingBox = element.boundingBox,
                                    confidence = element.confidence
                                )
                            }
                        )
                    }
                )
            }
        )
    }
}
