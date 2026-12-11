package android.ai.smartvisionaimlkitplayground.feature.languageid.data.processor

import android.ai.smartvisionaimlkitplayground.core.utils.awaitResult
import android.ai.smartvisionaimlkitplayground.feature.languageid.domain.model.IdentifiedLanguageInfo
import android.ai.smartvisionaimlkitplayground.feature.languageid.domain.model.LanguageIdResult
import com.google.mlkit.nl.languageid.IdentifiedLanguage
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.languageid.LanguageIdentificationOptions
import com.google.mlkit.nl.languageid.LanguageIdentifier
import java.util.Locale
import javax.inject.Inject

/**
 * Wraps Google ML Kit's [LanguageIdentifier] supporting 100+ languages
 * using BCP-47 tags and dynamic Kotlin-side confidence thresholding.
 */
class LanguageIdProcessor @Inject constructor() {

    private var identifier: LanguageIdentifier? = null

    suspend fun process(
        text: String,
        confidenceThreshold: Float
    ): LanguageIdResult {
        val client = getOrCreateIdentifier()
        val candidates = client.identifyPossibleLanguages(text).awaitResult()
            .asSequence()
            .filter { it.languageTag != LanguageIdentifier.UNDETERMINED_LANGUAGE_TAG }
            .filter { it.confidence >= confidenceThreshold }
            .sortedByDescending { it.confidence }
            .map { it.toDomain() }
            .toList()

        return LanguageIdResult(
            inputText = text,
            primaryLanguage = candidates.firstOrNull(),
            possibleLanguages = candidates,
            confidenceThreshold = confidenceThreshold
        )
    }

    private fun getOrCreateIdentifier(): LanguageIdentifier {
        return identifier ?: synchronized(this) {
            identifier ?: LanguageIdentification.getClient(
                LanguageIdentificationOptions.Builder()
                    .setConfidenceThreshold(MIN_INTERNAL_THRESHOLD)
                    .build()
            ).also { identifier = it }
        }
    }

    fun close() {
        runCatching { identifier?.close() }
        identifier = null
    }

    private fun IdentifiedLanguage.toDomain(): IdentifiedLanguageInfo {
        val display = Locale.forLanguageTag(languageTag).displayName
            .takeIf { it.isNotBlank() && !it.equals(languageTag, ignoreCase = true) }
            ?: languageTag.uppercase(Locale.US)
        return IdentifiedLanguageInfo(
            languageCode = languageTag,
            displayName = display,
            confidence = confidence
        )
    }

    private companion object {
        const val MIN_INTERNAL_THRESHOLD = 0.01f
    }
}
