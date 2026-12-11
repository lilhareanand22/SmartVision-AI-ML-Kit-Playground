package android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.UiEffect
import android.ai.smartvisionaimlkitplayground.core.base.UiIntent
import android.ai.smartvisionaimlkitplayground.core.base.UiState
import android.ai.smartvisionaimlkitplayground.core.camera.FrameInfo
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationEffectMode
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationMaskResult
import android.graphics.Bitmap
import androidx.camera.core.CameraSelector
import com.google.mlkit.vision.common.InputImage

enum class SelfieInputMode(val label: String) {
    LIVE_CAMERA("Live Stream"),
    GALLERY("Gallery")
}

data class SelfieSegmentationUiState(
    val inputMode: SelfieInputMode = SelfieInputMode.LIVE_CAMERA,
    val effectMode: SegmentationEffectMode = SegmentationEffectMode.MASK_OVERLAY,
    val lensFacing: Int = CameraSelector.LENS_FACING_FRONT,
    val selectedBitmap: Bitmap? = null,
    val frameInfo: FrameInfo? = null,
    val result: MlKitResult<SegmentationMaskResult> = MlKitResult.Idle
) : UiState

sealed interface SelfieSegmentationIntent : UiIntent {
    data class SelectInputMode(val mode: SelfieInputMode) : SelfieSegmentationIntent
    data class SelectEffectMode(val effectMode: SegmentationEffectMode) : SelfieSegmentationIntent
    data class AnalyzeLiveFrame(
        val inputImage: InputImage,
        val frameInfo: FrameInfo,
        val onComplete: () -> Unit
    ) : SelfieSegmentationIntent
    data class AnalyzeBitmap(val bitmap: Bitmap) : SelfieSegmentationIntent
    data object ToggleLensFacing : SelfieSegmentationIntent
    data object ToggleFlash : SelfieSegmentationIntent
}

sealed interface SelfieSegmentationEffect : UiEffect
