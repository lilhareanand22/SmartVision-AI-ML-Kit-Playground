package android.ai.smartvisionaimlkitplayground.feature.translation.domain.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.model.TranslationLanguage
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.model.TranslationResult

interface TranslationRepository {
    suspend fun getSupportedLanguages(): List<TranslationLanguage>
    suspend fun downloadModel(languageCode: String): MlKitResult<Unit>
    suspend fun deleteModel(languageCode: String): MlKitResult<Unit>
    suspend fun translate(
        text: String,
        sourceCode: String,
        targetCode: String
    ): MlKitResult<TranslationResult>

    fun close()
}
