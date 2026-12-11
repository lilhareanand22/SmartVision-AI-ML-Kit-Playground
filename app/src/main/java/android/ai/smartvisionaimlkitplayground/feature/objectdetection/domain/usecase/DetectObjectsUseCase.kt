package android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.usecase

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.model.ObjectDetectionConfig
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.model.ObjectDetectionResult
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.repository.ObjectDetectionRepository
import com.google.mlkit.vision.common.InputImage
import javax.inject.Inject

class DetectObjectsUseCase @Inject constructor(
    private val repository: ObjectDetectionRepository
) {
    suspend operator fun invoke(
        inputImage: InputImage,
        config: ObjectDetectionConfig = ObjectDetectionConfig()
    ): MlKitResult<ObjectDetectionResult> {
        return repository.detectObjects(inputImage, config)
    }

    fun release() {
        repository.close()
    }
}
