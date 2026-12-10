package android.ai.smartvisionaimlkitplayground.feature.barcodescanning.presentation

import android.ai.smartvisionaimlkitplayground.core.base.BaseViewModel
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.getOrNull
import android.ai.smartvisionaimlkitplayground.core.camera.CameraXManager
import android.ai.smartvisionaimlkitplayground.core.camera.FrameInfo
import android.ai.smartvisionaimlkitplayground.core.utils.BitmapUtils
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.BarcodeFormatFilter
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.ScannedBarcode
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.usecase.ScanBarcodesUseCase
import android.graphics.Bitmap
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.common.InputImage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

@HiltViewModel
class BarcodeScanningViewModel @Inject constructor(
    private val scanBarcodesUseCase: ScanBarcodesUseCase,
    val cameraXManager: CameraXManager
) : BaseViewModel<BarcodeScanningUiState, BarcodeScanningIntent, BarcodeScanningEffect>(
    initialState = BarcodeScanningUiState()
) {
    private val isProcessingFrame = AtomicBoolean(false)

    override fun handleIntent(intent: BarcodeScanningIntent) {
        when (intent) {
            is BarcodeScanningIntent.SelectInputMode -> {
                setState {
                    copy(
                        inputMode = intent.mode,
                        result = MlKitResult.Idle,
                        frameInfo = if (intent.mode == BarcodeInputMode.GALLERY) null else frameInfo
                    )
                }
            }

            is BarcodeScanningIntent.SelectFormat -> {
                setState { copy(selectedFormat = intent.format) }
                val bitmap = currentState.selectedBitmap
                if (currentState.inputMode == BarcodeInputMode.GALLERY && bitmap != null) {
                    analyzeBitmap(bitmap, intent.format)
                }
            }

            is BarcodeScanningIntent.AnalyzeLiveFrame -> {
                analyzeLiveFrame(intent.inputImage, intent.frameInfo, intent.onComplete)
            }

            is BarcodeScanningIntent.AnalyzeBitmap -> {
                setState { copy(selectedBitmap = intent.bitmap) }
                analyzeBitmap(intent.bitmap, currentState.selectedFormat)
            }

            is BarcodeScanningIntent.ToggleBoundingBoxes -> {
                setState { copy(showBoundingBoxes = !showBoundingBoxes) }
            }

            is BarcodeScanningIntent.ToggleLensFacing -> {
                val nextLens = cameraXManager.toggleLensFacing()
                setState { copy(lensFacing = nextLens, result = MlKitResult.Idle) }
            }

            is BarcodeScanningIntent.ToggleFlash -> {
                cameraXManager.toggleFlash()
            }

            is BarcodeScanningIntent.CopyRawValue -> {
                if (intent.value.isBlank()) {
                    sendEffect(BarcodeScanningEffect.ShowMessage("Nothing to copy."))
                } else {
                    sendEffect(BarcodeScanningEffect.CopyToClipboard(intent.value))
                }
            }

            is BarcodeScanningIntent.OpenActionUri -> {
                sendEffect(BarcodeScanningEffect.LaunchUri(intent.uriString))
            }

            is BarcodeScanningIntent.ClearHistory -> {
                setState { copy(scanHistory = emptyList()) }
                sendEffect(BarcodeScanningEffect.ShowMessage("Scan history cleared"))
            }
        }
    }

    private fun analyzeLiveFrame(
        inputImage: InputImage,
        frameInfo: FrameInfo,
        onComplete: () -> Unit
    ) {
        if (!isProcessingFrame.compareAndSet(false, true)) {
            onComplete()
            return
        }

        val format = currentState.selectedFormat
        viewModelScope.launch {
            try {
                val result = scanBarcodesUseCase(inputImage, format)
                val detected = result.getOrNull()?.barcodes.orEmpty()
                setState {
                    copy(
                        frameInfo = frameInfo,
                        result = result,
                        scanHistory = mergeHistory(scanHistory, detected)
                    )
                }
            } finally {
                isProcessingFrame.set(false)
                onComplete()
            }
        }
    }

    private fun analyzeBitmap(bitmap: Bitmap, format: BarcodeFormatFilter) {
        setState { copy(result = MlKitResult.Loading) }
        viewModelScope.launch {
            val inputImage = BitmapUtils.bitmapToInputImage(bitmap)
            val result = scanBarcodesUseCase(inputImage, format)
            val detected = result.getOrNull()?.barcodes.orEmpty()
            setState {
                copy(
                    result = result,
                    scanHistory = mergeHistory(scanHistory, detected)
                )
            }
        }
    }

    private fun mergeHistory(
        existing: List<ScannedBarcode>,
        incoming: List<ScannedBarcode>
    ): List<ScannedBarcode> {
        if (incoming.isEmpty()) return existing
        val nonBlank = incoming.filter { it.rawValue.isNotBlank() }
        if (nonBlank.isEmpty()) return existing
        val merged = (nonBlank + existing).distinctBy { "${it.formatName}:${it.rawValue}" }
        return merged.take(20)
    }

    override fun onCleared() {
        super.onCleared()
        cameraXManager.release()
        scanBarcodesUseCase.release()
    }
}
