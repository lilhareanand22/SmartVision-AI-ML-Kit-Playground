package android.ai.smartvisionaimlkitplayground.feature.posedetection.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.UiEffect
import android.ai.smartvisionaimlkitplayground.core.base.UiIntent
import android.ai.smartvisionaimlkitplayground.core.base.UiState
import android.ai.smartvisionaimlkitplayground.core.camera.FrameInfo
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model.PoseDetectionResult
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model.PoseModelMode
import androidx.camera.core.CameraSelector
import com.google.mlkit.vision.common.InputImage

data class PoseDetectionUiState(
    val modelMode: PoseModelMode = PoseModelMode.BASE_FAST,
    val lensFacing: Int = CameraSelector.LENS_FACING_BACK,
    val showSkeleton: Boolean = true,
    val squatCount: Int = 0,
    val isSquatting: Boolean = false,
    val kneeAngleDegrees: Float? = null,
    val frameInfo: FrameInfo? = null,
    val result: MlKitResult<PoseDetectionResult> = MlKitResult.Idle
) : UiState

sealed interface PoseDetectionIntent : UiIntent {
    data class SelectModelMode(val mode: PoseModelMode) : PoseDetectionIntent
    data class AnalyzeLiveFrame(
        val inputImage: InputImage,
        val frameInfo: FrameInfo,
        val onComplete: () -> Unit
    ) : PoseDetectionIntent
    data object ToggleSkeleton : PoseDetectionIntent
    data object ToggleLensFacing : PoseDetectionIntent
    data object ToggleFlash : PoseDetectionIntent
    data object ResetSquatCounter : PoseDetectionIntent
}

sealed interface PoseDetectionEffect : UiEffect
