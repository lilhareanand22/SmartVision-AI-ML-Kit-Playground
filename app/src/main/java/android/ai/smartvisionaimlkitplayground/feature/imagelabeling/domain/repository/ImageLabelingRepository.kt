package android.ai.smartvisionaimlkitplayground.feature.imagelabeling.domain.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.imagelabeling.domain.model.ImageLabelingResult
import com.google.mlkit.vision.common.InputImage

interface ImageLabelingRepository {
    suspend fun labelImage(
        inputImage: InputImage,
        confidenceThreshold: Float
    ): MlKitResult<ImageLabelingResult>

    fun close()
}
