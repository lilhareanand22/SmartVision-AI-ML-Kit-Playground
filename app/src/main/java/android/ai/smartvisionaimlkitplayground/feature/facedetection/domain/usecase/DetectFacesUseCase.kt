package android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.usecase

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FaceDetectionResult
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FacePerformanceMode
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.repository.FaceDetectionRepository
import com.google.mlkit.vision.common.InputImage
import javax.inject.Inject

class DetectFacesUseCase @Inject constructor(
    private val repository: FaceDetectionRepository
) {
    suspend operator fun invoke(
        inputImage: InputImage,
        performanceMode: FacePerformanceMode = FacePerformanceMode.FAST
    ): MlKitResult<FaceDetectionResult> {
        return repository.detectFaces(inputImage, performanceMode)
    }

    fun release() {
        repository.close()
    }
}
