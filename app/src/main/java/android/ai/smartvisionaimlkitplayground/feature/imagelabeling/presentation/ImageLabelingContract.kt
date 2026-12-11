package android.ai.smartvisionaimlkitplayground.feature.imagelabeling.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.UiEffect
import android.ai.smartvisionaimlkitplayground.core.base.UiIntent
import android.ai.smartvisionaimlkitplayground.core.base.UiState
import android.ai.smartvisionaimlkitplayground.feature.imagelabeling.domain.model.ImageLabelingResult
import android.graphics.Bitmap
import androidx.camera.core.CameraSelector
import com.google.mlkit.vision.common.InputImage

enum class LabelInputMode(val label: String) {
    LIVE_CAMERA("Live Camera"),
    GALLERY("Gallery")
}

data class ImageLabelingUiState(
    val inputMode: LabelInputMode = LabelInputMode.LIVE_CAMERA,
    val confidenceThreshold: Float = 0.5f,
    val lensFacing: Int = CameraSelector.LENS_FACING_BACK,
    val selectedBitmap: Bitmap? = null,
    val result: MlKitResult<ImageLabelingResult> = MlKitResult.Idle
) : UiState

sealed interface ImageLabelingIntent : UiIntent {
    data class SelectInputMode(val mode: LabelInputMode) : ImageLabelingIntent
    data class UpdateConfidenceThreshold(val threshold: Float) : ImageLabelingIntent
    data class AnalyzeLiveFrame(
        val inputImage: InputImage,
        val onComplete: () -> Unit
    ) : ImageLabelingIntent
    data class AnalyzeBitmap(val bitmap: Bitmap) : ImageLabelingIntent
    data object ToggleLensFacing : ImageLabelingIntent
    data object ToggleFlash : ImageLabelingIntent
}

sealed interface ImageLabelingEffect : UiEffect
