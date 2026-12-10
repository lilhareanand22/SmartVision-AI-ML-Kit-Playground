package android.ai.smartvisionaimlkitplayground.feature.facedetection.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.UiEffect
import android.ai.smartvisionaimlkitplayground.core.base.UiIntent
import android.ai.smartvisionaimlkitplayground.core.base.UiState
import android.ai.smartvisionaimlkitplayground.core.camera.FrameInfo
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FaceDetectionResult
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FacePerformanceMode
import android.graphics.Bitmap
import androidx.camera.core.CameraSelector
import com.google.mlkit.vision.common.InputImage

enum class FaceInputMode(val label: String) {
    LIVE_CAMERA("Live Camera"),
    GALLERY("Gallery")
}

data class FaceDetectionUiState(
    val inputMode: FaceInputMode = FaceInputMode.LIVE_CAMERA,
    val performanceMode: FacePerformanceMode = FacePerformanceMode.FAST,
    val lensFacing: Int = CameraSelector.LENS_FACING_FRONT,
    val showLandmarks: Boolean = true,
    val showContours: Boolean = true,
    val selectedBitmap: Bitmap? = null,
    val frameInfo: FrameInfo? = null,
    val result: MlKitResult<FaceDetectionResult> = MlKitResult.Idle
) : UiState

sealed interface FaceDetectionIntent : UiIntent {
    data class SelectInputMode(val mode: FaceInputMode) : FaceDetectionIntent
    data class SelectPerformanceMode(val mode: FacePerformanceMode) : FaceDetectionIntent
    data class AnalyzeLiveFrame(
        val inputImage: InputImage,
        val frameInfo: FrameInfo,
        val onComplete: () -> Unit
    ) : FaceDetectionIntent
    data class AnalyzeBitmap(val bitmap: Bitmap) : FaceDetectionIntent
    data object ToggleLandmarks : FaceDetectionIntent
    data object ToggleContours : FaceDetectionIntent
    data object ToggleLensFacing : FaceDetectionIntent
    data object ToggleFlash : FaceDetectionIntent
}

sealed interface FaceDetectionEffect : UiEffect
