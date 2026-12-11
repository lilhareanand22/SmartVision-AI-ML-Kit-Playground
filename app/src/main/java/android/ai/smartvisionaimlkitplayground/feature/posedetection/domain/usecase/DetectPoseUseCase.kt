package android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.usecase

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model.PoseDetectionResult
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model.PoseModelMode
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.repository.PoseDetectionRepository
import com.google.mlkit.vision.common.InputImage
import javax.inject.Inject

class DetectPoseUseCase @Inject constructor(
    private val repository: PoseDetectionRepository
) {
    suspend operator fun invoke(
        inputImage: InputImage,
        modelMode: PoseModelMode = PoseModelMode.BASE_FAST
    ): MlKitResult<PoseDetectionResult> {
        return repository.detectPose(inputImage, modelMode)
    }

    fun release() {
        repository.close()
    }
}
