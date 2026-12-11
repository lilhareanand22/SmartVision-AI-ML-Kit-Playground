package android.ai.smartvisionaimlkitplayground.feature.translation.data.processor

import android.ai.smartvisionaimlkitplayground.core.utils.awaitResult
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.model.TranslationLanguage
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.model.TranslationResult
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * Wraps Google ML Kit's [Translator] and [RemoteModelManager] for 50+ offline
 * translation models, managing model downloads, deletions, and cached translators.
 */
class TranslationProcessor @Inject constructor() {

    private val translators = ConcurrentHashMap<String, Translator>()
    private val modelManager: RemoteModelManager by lazy { RemoteModelManager.getInstance() }

    suspend fun getSupportedLanguages(): List<TranslationLanguage> {
        val downloadedCodes = runCatching {
            modelManager.getDownloadedModels(TranslateRemoteModel::class.java)
                .awaitResult()
                .map { it.language }
                .toSet()
        }.getOrDefault(emptySet())

        return TranslateLanguage.getAllLanguages()
            .map { code ->
                val displayName = Locale.forLanguageTag(code).displayName
                    .takeIf { it.isNotBlank() && !it.equals(code, ignoreCase = true) }
                    ?: code.uppercase(Locale.US)
                TranslationLanguage(
                    code = code,
                    displayName = displayName,
                    isDownloaded = code in downloadedCodes
                )
            }
            .sortedBy { it.displayName }
    }

    suspend fun downloadModel(languageCode: String) {
        val model = TranslateRemoteModel.Builder(languageCode).build()
        val conditions = DownloadConditions.Builder().build()
        modelManager.download(model, conditions).awaitResult()
    }

    suspend fun deleteModel(languageCode: String) {
        val model = TranslateRemoteModel.Builder(languageCode).build()
        modelManager.deleteDownloadedModel(model).awaitResult()
    }

    suspend fun translate(
        text: String,
        sourceCode: String,
        targetCode: String
    ): TranslationResult {
        val translator = getOrCreateTranslator(sourceCode, targetCode)
        val conditions = DownloadConditions.Builder().build()
        translator.downloadModelIfNeeded(conditions).awaitResult()
        val translated = translator.translate(text).awaitResult()
        return TranslationResult(
            sourceText = text,
            translatedText = translated,
            sourceLanguageCode = sourceCode,
            targetLanguageCode = targetCode
        )
    }

    private fun getOrCreateTranslator(sourceCode: String, targetCode: String): Translator {
        val key = "$sourceCode->$targetCode"
        return translators.getOrPut(key) {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(sourceCode)
                .setTargetLanguage(targetCode)
                .build()
            Translation.getClient(options)
        }
    }

    fun close() {
        translators.values.forEach { translator ->
            runCatching { translator.close() }
        }
        translators.clear()
    }
}
