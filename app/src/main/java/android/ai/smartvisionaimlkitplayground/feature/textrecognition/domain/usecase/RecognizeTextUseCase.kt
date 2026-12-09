package android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.usecase

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.RecognizedTextResult
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.TextScript
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.repository.TextRecognitionRepository
import com.google.mlkit.vision.common.InputImage
import javax.inject.Inject

class RecognizeTextUseCase @Inject constructor(
    private val repository: TextRecognitionRepository
) {
    suspend operator fun invoke(
        inputImage: InputImage,
        script: TextScript = TextScript.LATIN
    ): MlKitResult<RecognizedTextResult> {
        return repository.recognizeText(inputImage, script)
    }

    fun release() {
        repository.close()
    }
}
