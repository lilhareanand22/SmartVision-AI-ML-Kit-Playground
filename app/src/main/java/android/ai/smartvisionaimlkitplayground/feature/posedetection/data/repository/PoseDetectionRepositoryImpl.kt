package android.ai.smartvisionaimlkitplayground.feature.posedetection.data.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.di.DefaultDispatcher
import android.ai.smartvisionaimlkitplayground.feature.posedetection.data.processor.PoseDetectionProcessor
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model.PoseDetectionResult
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model.PoseModelMode
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.repository.PoseDetectionRepository
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class PoseDetectionRepositoryImpl @Inject constructor(
    private val processor: PoseDetectionProcessor,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : PoseDetectionRepository {

    override suspend fun detectPose(
        inputImage: InputImage,
        modelMode: PoseModelMode
    ): MlKitResult<PoseDetectionResult> = withContext(defaultDispatcher) {
        try {
            val result = processor.process(inputImage, modelMode)
            MlKitResult.Success(result)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            MlKitResult.Error(
                exception = e,
                message = e.localizedMessage ?: "Pose detection failed."
            )
        }
    }

    override fun close() {
        processor.close()
    }
}
