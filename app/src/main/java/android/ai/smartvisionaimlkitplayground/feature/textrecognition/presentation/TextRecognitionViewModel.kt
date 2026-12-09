package android.ai.smartvisionaimlkitplayground.feature.textrecognition.presentation

import android.ai.smartvisionaimlkitplayground.core.base.BaseViewModel
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.getOrNull
import android.ai.smartvisionaimlkitplayground.core.camera.CameraXManager
import android.ai.smartvisionaimlkitplayground.core.camera.FrameInfo
import android.ai.smartvisionaimlkitplayground.core.utils.BitmapUtils
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.TextScript
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.usecase.RecognizeTextUseCase
import android.graphics.Bitmap
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.common.InputImage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

@HiltViewModel
class TextRecognitionViewModel @Inject constructor(
    private val recognizeTextUseCase: RecognizeTextUseCase,
    val cameraXManager: CameraXManager
) : BaseViewModel<TextRecognitionUiState, TextRecognitionIntent, TextRecognitionEffect>(
    initialState = TextRecognitionUiState()
) {
    private val isProcessingFrame = AtomicBoolean(false)

    override fun handleIntent(intent: TextRecognitionIntent) {
        when (intent) {
            is TextRecognitionIntent.SelectInputMode -> {
                setState {
                    copy(
                        inputMode = intent.mode,
                        result = MlKitResult.Idle,
                        frameInfo = if (intent.mode == TextInputMode.GALLERY) null else frameInfo
                    )
                }
            }

            is TextRecognitionIntent.SelectScript -> {
                setState { copy(selectedScript = intent.script) }
                val bitmap = currentState.selectedBitmap
                if (currentState.inputMode == TextInputMode.GALLERY && bitmap != null) {
                    analyzeBitmap(bitmap, intent.script)
                }
            }

            is TextRecognitionIntent.AnalyzeLiveFrame -> {
                analyzeLiveFrame(intent.inputImage, intent.frameInfo, intent.onComplete)
            }

            is TextRecognitionIntent.AnalyzeBitmap -> {
                setState { copy(selectedBitmap = intent.bitmap) }
                analyzeBitmap(intent.bitmap, currentState.selectedScript)
            }

            is TextRecognitionIntent.ToggleBoundingBoxes -> {
                setState { copy(showBoundingBoxes = !showBoundingBoxes) }
            }

            is TextRecognitionIntent.ToggleLensFacing -> {
                val nextLens = cameraXManager.toggleLensFacing()
                setState { copy(lensFacing = nextLens, result = MlKitResult.Idle) }
            }

            is TextRecognitionIntent.ToggleFlash -> {
                cameraXManager.toggleFlash()
            }

            is TextRecognitionIntent.CopyRecognizedText -> {
                val text = currentState.result.getOrNull()?.fullText.orEmpty()
                if (text.isBlank()) {
                    sendEffect(TextRecognitionEffect.ShowMessage("No recognized text to copy."))
                } else {
                    sendEffect(TextRecognitionEffect.CopyToClipboard(text))
                }
            }

            is TextRecognitionIntent.ClearResult -> {
                setState { copy(selectedBitmap = null, result = MlKitResult.Idle) }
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

        val script = currentState.selectedScript
        viewModelScope.launch {
            try {
                val result = recognizeTextUseCase(inputImage, script)
                setState {
                    copy(
                        frameInfo = frameInfo,
                        result = result
                    )
                }
            } finally {
                isProcessingFrame.set(false)
                onComplete()
            }
        }
    }

    private fun analyzeBitmap(bitmap: Bitmap, script: TextScript) {
        setState { copy(result = MlKitResult.Loading) }
        viewModelScope.launch {
            val inputImage = BitmapUtils.bitmapToInputImage(bitmap)
            val result = recognizeTextUseCase(inputImage, script)
            setState { copy(result = result) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        cameraXManager.release()
        recognizeTextUseCase.release()
    }
}
