package android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.usecase

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.model.EntityExtractionResult
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.repository.EntityExtractionRepository
import javax.inject.Inject

class ExtractEntitiesUseCase @Inject constructor(
    private val repository: EntityExtractionRepository
) {
    suspend operator fun invoke(text: String): MlKitResult<EntityExtractionResult> {
        if (text.isBlank()) return MlKitResult.Idle
        return repository.extractEntities(text)
    }

    fun release() {
        repository.close()
    }
}
