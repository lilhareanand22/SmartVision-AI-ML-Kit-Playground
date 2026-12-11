package android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.model.EntityExtractionResult

interface EntityExtractionRepository {
    suspend fun extractEntities(text: String): MlKitResult<EntityExtractionResult>
    fun close()
}
