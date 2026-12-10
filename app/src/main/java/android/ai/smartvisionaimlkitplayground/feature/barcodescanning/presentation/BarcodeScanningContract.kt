package android.ai.smartvisionaimlkitplayground.feature.barcodescanning.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.UiEffect
import android.ai.smartvisionaimlkitplayground.core.base.UiIntent
import android.ai.smartvisionaimlkitplayground.core.base.UiState
import android.ai.smartvisionaimlkitplayground.core.camera.FrameInfo
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.BarcodeFormatFilter
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.BarcodeScanResult
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.ScannedBarcode
import android.graphics.Bitmap
import androidx.camera.core.CameraSelector
import com.google.mlkit.vision.common.InputImage

enum class BarcodeInputMode(val label: String) {
    LIVE_CAMERA("Live Camera"),
    GALLERY("Gallery")
}

data class BarcodeScanningUiState(
    val inputMode: BarcodeInputMode = BarcodeInputMode.LIVE_CAMERA,
    val selectedFormat: BarcodeFormatFilter = BarcodeFormatFilter.ALL,
    val lensFacing: Int = CameraSelector.LENS_FACING_BACK,
    val showBoundingBoxes: Boolean = true,
    val selectedBitmap: Bitmap? = null,
    val frameInfo: FrameInfo? = null,
    val result: MlKitResult<BarcodeScanResult> = MlKitResult.Idle,
    val scanHistory: List<ScannedBarcode> = emptyList()
) : UiState

sealed interface BarcodeScanningIntent : UiIntent {
    data class SelectInputMode(val mode: BarcodeInputMode) : BarcodeScanningIntent
    data class SelectFormat(val format: BarcodeFormatFilter) : BarcodeScanningIntent
    data class AnalyzeLiveFrame(
        val inputImage: InputImage,
        val frameInfo: FrameInfo,
        val onComplete: () -> Unit
    ) : BarcodeScanningIntent
    data class AnalyzeBitmap(val bitmap: Bitmap) : BarcodeScanningIntent
    data object ToggleBoundingBoxes : BarcodeScanningIntent
    data object ToggleLensFacing : BarcodeScanningIntent
    data object ToggleFlash : BarcodeScanningIntent
    data class CopyRawValue(val value: String) : BarcodeScanningIntent
    data class OpenActionUri(val uriString: String) : BarcodeScanningIntent
    data object ClearHistory : BarcodeScanningIntent
}

sealed interface BarcodeScanningEffect : UiEffect {
    data class CopyToClipboard(val text: String) : BarcodeScanningEffect
    data class LaunchUri(val uriString: String) : BarcodeScanningEffect
    data class ShowMessage(val message: String) : BarcodeScanningEffect
}
