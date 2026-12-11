package android.ai.smartvisionaimlkitplayground.feature.entityextraction.data.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.di.DefaultDispatcher
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.data.processor.EntityExtractionProcessor
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.model.EntityExtractionResult
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.repository.EntityExtractionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class EntityExtractionRepositoryImpl @Inject constructor(
    private val processor: EntityExtractionProcessor,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : EntityExtractionRepository {

    override suspend fun extractEntities(text: String): MlKitResult<EntityExtractionResult> =
        withContext(defaultDispatcher) {
            try {
                val result = processor.extract(text)
                MlKitResult.Success(result)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                MlKitResult.Error(
                    exception = e,
                    message = e.localizedMessage ?: "Entity extraction failed."
                )
            }
        }

    override fun close() {
        processor.close()
    }
}
