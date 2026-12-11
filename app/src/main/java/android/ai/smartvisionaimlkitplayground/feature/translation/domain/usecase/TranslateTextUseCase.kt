package android.ai.smartvisionaimlkitplayground.feature.translation.domain.usecase

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.model.TranslationLanguage
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.model.TranslationResult
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.repository.TranslationRepository
import javax.inject.Inject

class TranslateTextUseCase @Inject constructor(
    private val repository: TranslationRepository
) {
    suspend operator fun invoke(
        text: String,
        sourceCode: String,
        targetCode: String
    ): MlKitResult<TranslationResult> {
        if (text.isBlank()) return MlKitResult.Idle
        return repository.translate(text, sourceCode, targetCode)
    }

    suspend fun getSupportedLanguages(): List<TranslationLanguage> {
        return repository.getSupportedLanguages()
    }

    suspend fun downloadModel(languageCode: String): MlKitResult<Unit> {
        return repository.downloadModel(languageCode)
    }

    suspend fun deleteModel(languageCode: String): MlKitResult<Unit> {
        return repository.deleteModel(languageCode)
    }

    fun release() {
        repository.close()
    }
}
