package android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.RecognizedTextResult
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.TextScript
import com.google.mlkit.vision.common.InputImage

interface TextRecognitionRepository {
    suspend fun recognizeText(
        inputImage: InputImage,
        script: TextScript
    ): MlKitResult<RecognizedTextResult>

    fun close()
}
