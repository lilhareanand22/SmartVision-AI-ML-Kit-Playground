package android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.data.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.di.DefaultDispatcher
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.data.processor.DigitalInkProcessor
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.DigitalInkResult
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkRecognitionLanguage
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkStroke
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.repository.DigitalInkRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class DigitalInkRepositoryImpl @Inject constructor(
    private val processor: DigitalInkProcessor,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : DigitalInkRepository {

    override suspend fun getSupportedLanguages(): List<InkRecognitionLanguage> =
        withContext(defaultDispatcher) {
            processor.getSupportedLanguages()
        }

    override suspend fun recognize(
        strokes: List<InkStroke>,
        languageTag: String,
        writingAreaWidth: Float,
        writingAreaHeight: Float
    ): MlKitResult<DigitalInkResult> = withContext(defaultDispatcher) {
        try {
            val result = processor.recognize(
                strokes = strokes,
                languageTag = languageTag,
                writingAreaWidth = writingAreaWidth,
                writingAreaHeight = writingAreaHeight
            )
            MlKitResult.Success(result)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            MlKitResult.Error(
                exception = e,
                message = e.localizedMessage ?: "Digital ink recognition failed."
            )
        }
    }

    override fun close() {
        processor.close()
    }
}
