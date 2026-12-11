package android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.domain.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.domain.model.SubjectSegmentationResult
import com.google.mlkit.vision.common.InputImage

interface SubjectSegmentationRepository {
    suspend fun segmentSubjects(inputImage: InputImage): MlKitResult<SubjectSegmentationResult>
    fun close()
}
