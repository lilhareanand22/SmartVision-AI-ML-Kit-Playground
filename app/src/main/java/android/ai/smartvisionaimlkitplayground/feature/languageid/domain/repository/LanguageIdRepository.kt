package android.ai.smartvisionaimlkitplayground.feature.languageid.domain.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.languageid.domain.model.LanguageIdResult

interface LanguageIdRepository {
    suspend fun identifyLanguage(
        text: String,
        confidenceThreshold: Float
    ): MlKitResult<LanguageIdResult>

    fun close()
}
