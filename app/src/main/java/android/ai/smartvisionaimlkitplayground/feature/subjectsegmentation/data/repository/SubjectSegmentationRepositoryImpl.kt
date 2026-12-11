package android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.data.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.di.DefaultDispatcher
import android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.data.processor.SubjectSegmentationProcessor
import android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.domain.model.SubjectSegmentationResult
import android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.domain.repository.SubjectSegmentationRepository
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SubjectSegmentationRepositoryImpl @Inject constructor(
    private val processor: SubjectSegmentationProcessor,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : SubjectSegmentationRepository {

    override suspend fun segmentSubjects(
        inputImage: InputImage
    ): MlKitResult<SubjectSegmentationResult> = withContext(defaultDispatcher) {
        try {
            val result = processor.process(inputImage)
            MlKitResult.Success(result)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            MlKitResult.Error(
                exception = e,
                message = e.localizedMessage ?: "Subject segmentation failed."
            )
        }
    }

    override fun close() {
        processor.close()
    }
}
