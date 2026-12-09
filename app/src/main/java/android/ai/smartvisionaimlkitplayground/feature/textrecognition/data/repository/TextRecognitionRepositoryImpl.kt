package android.ai.smartvisionaimlkitplayground.feature.textrecognition.data.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.di.DefaultDispatcher
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.data.processor.TextRecognitionProcessor
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.RecognizedTextResult
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.TextScript
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.repository.TextRecognitionRepository
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class TextRecognitionRepositoryImpl @Inject constructor(
    private val processor: TextRecognitionProcessor,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : TextRecognitionRepository {

    override suspend fun recognizeText(
        inputImage: InputImage,
        script: TextScript
    ): MlKitResult<RecognizedTextResult> = withContext(defaultDispatcher) {
        try {
            val result = processor.process(inputImage, script)
            MlKitResult.Success(result)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            MlKitResult.Error(
                exception = e,
                message = e.localizedMessage ?: "Text recognition failed."
            )
        }
    }

    override fun close() {
        processor.close()
    }
}
