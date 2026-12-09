package android.ai.smartvisionaimlkitplayground.feature.textrecognition.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.UiEffect
import android.ai.smartvisionaimlkitplayground.core.base.UiIntent
import android.ai.smartvisionaimlkitplayground.core.base.UiState
import android.ai.smartvisionaimlkitplayground.core.camera.FrameInfo
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.RecognizedTextResult
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.TextScript
import android.graphics.Bitmap
import androidx.camera.core.CameraSelector
import com.google.mlkit.vision.common.InputImage

enum class TextInputMode(val label: String) {
    LIVE_CAMERA("Live Camera"),
    GALLERY("Gallery")
}

data class TextRecognitionUiState(
    val inputMode: TextInputMode = TextInputMode.LIVE_CAMERA,
    val selectedScript: TextScript = TextScript.LATIN,
    val lensFacing: Int = CameraSelector.LENS_FACING_BACK,
    val showBoundingBoxes: Boolean = true,
    val selectedBitmap: Bitmap? = null,
    val frameInfo: FrameInfo? = null,
    val result: MlKitResult<RecognizedTextResult> = MlKitResult.Idle
) : UiState

sealed interface TextRecognitionIntent : UiIntent {
    data class SelectInputMode(val mode: TextInputMode) : TextRecognitionIntent
    data class SelectScript(val script: TextScript) : TextRecognitionIntent
    data class AnalyzeLiveFrame(
        val inputImage: InputImage,
        val frameInfo: FrameInfo,
        val onComplete: () -> Unit
    ) : TextRecognitionIntent
    data class AnalyzeBitmap(val bitmap: Bitmap) : TextRecognitionIntent
    data object ToggleBoundingBoxes : TextRecognitionIntent
    data object ToggleLensFacing : TextRecognitionIntent
    data object ToggleFlash : TextRecognitionIntent
    data object CopyRecognizedText : TextRecognitionIntent
    data object ClearResult : TextRecognitionIntent
}

sealed interface TextRecognitionEffect : UiEffect {
    data class CopyToClipboard(val text: String) : TextRecognitionEffect
    data class ShowMessage(val message: String) : TextRecognitionEffect
}
