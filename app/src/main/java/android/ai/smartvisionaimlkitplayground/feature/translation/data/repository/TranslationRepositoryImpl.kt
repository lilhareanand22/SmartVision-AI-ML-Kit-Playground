package android.ai.smartvisionaimlkitplayground.feature.translation.data.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.di.DefaultDispatcher
import android.ai.smartvisionaimlkitplayground.feature.translation.data.processor.TranslationProcessor
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.model.TranslationLanguage
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.model.TranslationResult
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.repository.TranslationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class TranslationRepositoryImpl @Inject constructor(
    private val processor: TranslationProcessor,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : TranslationRepository {

    override suspend fun getSupportedLanguages(): List<TranslationLanguage> =
        withContext(defaultDispatcher) {
            processor.getSupportedLanguages()
        }

    override suspend fun downloadModel(languageCode: String): MlKitResult<Unit> =
        withContext(defaultDispatcher) {
            try {
                processor.downloadModel(languageCode)
                MlKitResult.Success(Unit)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                MlKitResult.Error(e, e.localizedMessage ?: "Failed to download model.")
            }
        }

    override suspend fun deleteModel(languageCode: String): MlKitResult<Unit> =
        withContext(defaultDispatcher) {
            try {
                processor.deleteModel(languageCode)
                MlKitResult.Success(Unit)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                MlKitResult.Error(e, e.localizedMessage ?: "Failed to delete model.")
            }
        }

    override suspend fun translate(
        text: String,
        sourceCode: String,
        targetCode: String
    ): MlKitResult<TranslationResult> = withContext(defaultDispatcher) {
        try {
            val result = processor.translate(text, sourceCode, targetCode)
            MlKitResult.Success(result)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            MlKitResult.Error(
                exception = e,
                message = e.localizedMessage ?: "Translation failed."
            )
        }
    }

    override fun close() {
        processor.close()
    }
}
