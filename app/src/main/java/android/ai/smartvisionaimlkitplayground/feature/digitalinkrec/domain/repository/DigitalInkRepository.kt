package android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.DigitalInkResult
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkRecognitionLanguage
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkStroke

interface DigitalInkRepository {
    suspend fun getSupportedLanguages(): List<InkRecognitionLanguage>
    suspend fun recognize(
        strokes: List<InkStroke>,
        languageTag: String,
        writingAreaWidth: Float,
        writingAreaHeight: Float
    ): MlKitResult<DigitalInkResult>

    fun close()
}
