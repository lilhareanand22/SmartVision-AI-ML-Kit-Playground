package android.ai.smartvisionaimlkitplayground.feature.objectdetection.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.UiEffect
import android.ai.smartvisionaimlkitplayground.core.base.UiIntent
import android.ai.smartvisionaimlkitplayground.core.base.UiState
import android.ai.smartvisionaimlkitplayground.core.camera.FrameInfo
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.model.ObjectDetectionResult
import android.graphics.Bitmap
import androidx.camera.core.CameraSelector
import com.google.mlkit.vision.common.InputImage

enum class ObjectInputMode(val label: String) {
    LIVE_CAMERA("Live Stream"),
    GALLERY("Gallery")
}

data class ObjectDetectionUiState(
    val inputMode: ObjectInputMode = ObjectInputMode.LIVE_CAMERA,
    val enableMultipleObjects: Boolean = true,
    val enableClassification: Boolean = true,
    val lensFacing: Int = CameraSelector.LENS_FACING_BACK,
    val selectedBitmap: Bitmap? = null,
    val frameInfo: FrameInfo? = null,
    val result: MlKitResult<ObjectDetectionResult> = MlKitResult.Idle
) : UiState

sealed interface ObjectDetectionIntent : UiIntent {
    data class SelectInputMode(val mode: ObjectInputMode) : ObjectDetectionIntent
    data object ToggleMultipleObjects : ObjectDetectionIntent
    data object ToggleClassification : ObjectDetectionIntent
    data class AnalyzeLiveFrame(
        val inputImage: InputImage,
        val frameInfo: FrameInfo,
        val onComplete: () -> Unit
    ) : ObjectDetectionIntent
    data class AnalyzeBitmap(val bitmap: Bitmap) : ObjectDetectionIntent
    data object ToggleLensFacing : ObjectDetectionIntent
    data object ToggleFlash : ObjectDetectionIntent
}

sealed interface ObjectDetectionEffect : UiEffect
