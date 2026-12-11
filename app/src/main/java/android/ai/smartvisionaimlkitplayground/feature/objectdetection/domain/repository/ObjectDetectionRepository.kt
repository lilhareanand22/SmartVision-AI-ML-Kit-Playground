package android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.model.ObjectDetectionConfig
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.model.ObjectDetectionResult
import com.google.mlkit.vision.common.InputImage

interface ObjectDetectionRepository {
    suspend fun detectObjects(
        inputImage: InputImage,
        config: ObjectDetectionConfig
    ): MlKitResult<ObjectDetectionResult>

    fun close()
}
