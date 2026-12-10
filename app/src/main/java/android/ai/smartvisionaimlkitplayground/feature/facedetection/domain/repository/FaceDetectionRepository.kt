package android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FaceDetectionResult
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FacePerformanceMode
import com.google.mlkit.vision.common.InputImage

interface FaceDetectionRepository {
    suspend fun detectFaces(
        inputImage: InputImage,
        performanceMode: FacePerformanceMode
    ): MlKitResult<FaceDetectionResult>

    fun close()
}
