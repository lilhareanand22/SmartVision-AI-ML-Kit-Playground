package android.ai.smartvisionaimlkitplayground.feature.languageid.data.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.di.DefaultDispatcher
import android.ai.smartvisionaimlkitplayground.feature.languageid.data.processor.LanguageIdProcessor
import android.ai.smartvisionaimlkitplayground.feature.languageid.domain.model.LanguageIdResult
import android.ai.smartvisionaimlkitplayground.feature.languageid.domain.repository.LanguageIdRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class LanguageIdRepositoryImpl @Inject constructor(
    private val processor: LanguageIdProcessor,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : LanguageIdRepository {

    override suspend fun identifyLanguage(
        text: String,
        confidenceThreshold: Float
    ): MlKitResult<LanguageIdResult> = withContext(defaultDispatcher) {
        try {
            val result = processor.process(text, confidenceThreshold)
            MlKitResult.Success(result)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            MlKitResult.Error(
                exception = e,
                message = e.localizedMessage ?: "Language identification failed."
            )
        }
    }

    override fun close() {
        processor.close()
    }
}
