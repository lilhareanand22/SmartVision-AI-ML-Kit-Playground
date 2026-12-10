package android.ai.smartvisionaimlkitplayground.feature.facedetection.data.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.di.DefaultDispatcher
import android.ai.smartvisionaimlkitplayground.feature.facedetection.data.processor.FaceDetectionProcessor
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FaceDetectionResult
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FacePerformanceMode
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.repository.FaceDetectionRepository
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class FaceDetectionRepositoryImpl @Inject constructor(
    private val processor: FaceDetectionProcessor,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : FaceDetectionRepository {

    override suspend fun detectFaces(
        inputImage: InputImage,
        performanceMode: FacePerformanceMode
    ): MlKitResult<FaceDetectionResult> = withContext(defaultDispatcher) {
        try {
            val result = processor.process(inputImage, performanceMode)
            MlKitResult.Success(result)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            MlKitResult.Error(
                exception = e,
                message = e.localizedMessage ?: "Face detection failed."
            )
        }
    }

    override fun close() {
        processor.close()
    }
}
