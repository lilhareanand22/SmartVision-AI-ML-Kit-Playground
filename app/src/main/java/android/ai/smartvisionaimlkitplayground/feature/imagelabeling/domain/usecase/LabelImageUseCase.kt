package android.ai.smartvisionaimlkitplayground.feature.imagelabeling.domain.usecase

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.imagelabeling.domain.model.ImageLabelingResult
import android.ai.smartvisionaimlkitplayground.feature.imagelabeling.domain.repository.ImageLabelingRepository
import com.google.mlkit.vision.common.InputImage
import javax.inject.Inject

class LabelImageUseCase @Inject constructor(
    private val repository: ImageLabelingRepository
) {
    suspend operator fun invoke(
        inputImage: InputImage,
        confidenceThreshold: Float = 0.5f
    ): MlKitResult<ImageLabelingResult> {
        return repository.labelImage(inputImage, confidenceThreshold)
    }

    fun release() {
        repository.close()
    }
}
