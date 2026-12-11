package android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.domain.usecase

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.domain.model.SubjectSegmentationResult
import android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.domain.repository.SubjectSegmentationRepository
import com.google.mlkit.vision.common.InputImage
import javax.inject.Inject

class SegmentSubjectsUseCase @Inject constructor(
    private val repository: SubjectSegmentationRepository
) {
    suspend operator fun invoke(inputImage: InputImage): MlKitResult<SubjectSegmentationResult> {
        return repository.segmentSubjects(inputImage)
    }

    fun release() {
        repository.close()
    }
}
