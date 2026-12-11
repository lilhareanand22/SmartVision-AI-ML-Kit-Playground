package android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model.PoseDetectionResult
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model.PoseModelMode
import com.google.mlkit.vision.common.InputImage

interface PoseDetectionRepository {
    suspend fun detectPose(
        inputImage: InputImage,
        modelMode: PoseModelMode
    ): MlKitResult<PoseDetectionResult>

    fun close()
}
