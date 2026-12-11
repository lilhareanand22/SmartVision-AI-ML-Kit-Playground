package android.ai.smartvisionaimlkitplayground.feature.languageid.domain.usecase

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.languageid.domain.model.LanguageIdResult
import android.ai.smartvisionaimlkitplayground.feature.languageid.domain.repository.LanguageIdRepository
import javax.inject.Inject

class IdentifyLanguageUseCase @Inject constructor(
    private val repository: LanguageIdRepository
) {
    suspend operator fun invoke(
        text: String,
        confidenceThreshold: Float = 0.3f
    ): MlKitResult<LanguageIdResult> {
        if (text.isBlank()) {
            return MlKitResult.Idle
        }
        return repository.identifyLanguage(text, confidenceThreshold)
    }

    fun release() {
        repository.close()
    }
}
