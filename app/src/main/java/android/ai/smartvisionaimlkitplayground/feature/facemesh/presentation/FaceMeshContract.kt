package android.ai.smartvisionaimlkitplayground.feature.facemesh.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.UiEffect
import android.ai.smartvisionaimlkitplayground.core.base.UiIntent
import android.ai.smartvisionaimlkitplayground.core.base.UiState
import android.ai.smartvisionaimlkitplayground.core.camera.FrameInfo
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.FaceMeshResult
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.FaceMeshUseCaseMode
import androidx.camera.core.CameraSelector
import com.google.mlkit.vision.common.InputImage

data class FaceMeshUiState(
    val mode: FaceMeshUseCaseMode = FaceMeshUseCaseMode.FACE_MESH,
    val lensFacing: Int = CameraSelector.LENS_FACING_FRONT,
    val showTriangles: Boolean = true,
    val showPoints: Boolean = true,
    val frameInfo: FrameInfo? = null,
    val result: MlKitResult<FaceMeshResult> = MlKitResult.Idle
) : UiState

sealed interface FaceMeshIntent : UiIntent {
    data class SelectMode(val mode: FaceMeshUseCaseMode) : FaceMeshIntent
    data class AnalyzeLiveFrame(
        val inputImage: InputImage,
        val frameInfo: FrameInfo,
        val onComplete: () -> Unit
    ) : FaceMeshIntent
    data object ToggleTriangles : FaceMeshIntent
    data object TogglePoints : FaceMeshIntent
    data object ToggleLensFacing : FaceMeshIntent
    data object ToggleFlash : FaceMeshIntent
}

sealed interface FaceMeshEffect : UiEffect
