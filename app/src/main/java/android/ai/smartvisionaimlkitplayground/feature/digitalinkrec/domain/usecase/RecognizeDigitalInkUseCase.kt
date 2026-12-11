package android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.usecase

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.DigitalInkResult
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkRecognitionLanguage
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkStroke
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.repository.DigitalInkRepository
import javax.inject.Inject

class RecognizeDigitalInkUseCase @Inject constructor(
    private val repository: DigitalInkRepository
) {
    suspend operator fun invoke(
        strokes: List<InkStroke>,
        languageTag: String,
        writingAreaWidth: Float = 0f,
        writingAreaHeight: Float = 0f
    ): MlKitResult<DigitalInkResult> {
        if (strokes.isEmpty()) return MlKitResult.Idle
        return repository.recognize(strokes, languageTag, writingAreaWidth, writingAreaHeight)
    }

    suspend fun getSupportedLanguages(): List<InkRecognitionLanguage> {
        return repository.getSupportedLanguages()
    }

    fun release() {
        repository.close()
    }
}
