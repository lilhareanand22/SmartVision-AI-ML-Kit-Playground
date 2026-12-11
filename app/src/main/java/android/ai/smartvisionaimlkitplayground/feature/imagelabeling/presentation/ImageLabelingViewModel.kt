package android.ai.smartvisionaimlkitplayground.feature.imagelabeling.presentation

import android.ai.smartvisionaimlkitplayground.core.base.BaseViewModel
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.camera.CameraXManager
import android.ai.smartvisionaimlkitplayground.core.utils.BitmapUtils
import android.ai.smartvisionaimlkitplayground.feature.imagelabeling.domain.usecase.LabelImageUseCase
import android.graphics.Bitmap
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.common.InputImage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

@HiltViewModel
class ImageLabelingViewModel @Inject constructor(
    private val labelImageUseCase: LabelImageUseCase,
    val cameraXManager: CameraXManager
) : BaseViewModel<ImageLabelingUiState, ImageLabelingIntent, ImageLabelingEffect>(
    initialState = ImageLabelingUiState()
) {
    private val isProcessingFrame = AtomicBoolean(false)

    override fun handleIntent(intent: ImageLabelingIntent) {
        when (intent) {
            is ImageLabelingIntent.SelectInputMode -> {
                setState {
                    copy(
                        inputMode = intent.mode,
                        result = MlKitResult.Idle
                    )
                }
            }

            is ImageLabelingIntent.UpdateConfidenceThreshold -> {
                val clamped = intent.threshold.coerceIn(0.1f, 0.95f)
                setState { copy(confidenceThreshold = clamped) }
                val bitmap = currentState.selectedBitmap
                if (currentState.inputMode == LabelInputMode.GALLERY && bitmap != null) {
                    analyzeBitmap(bitmap, clamped)
                }
            }

            is ImageLabelingIntent.AnalyzeLiveFrame -> {
                analyzeLiveFrame(intent.inputImage, intent.onComplete)
            }

            is ImageLabelingIntent.AnalyzeBitmap -> {
                setState { copy(selectedBitmap = intent.bitmap) }
                analyzeBitmap(intent.bitmap, currentState.confidenceThreshold)
            }

            is ImageLabelingIntent.ToggleLensFacing -> {
                val nextLens = cameraXManager.toggleLensFacing()
                setState { copy(lensFacing = nextLens, result = MlKitResult.Idle) }
            }

            is ImageLabelingIntent.ToggleFlash -> {
                cameraXManager.toggleFlash()
            }
        }
    }

    private fun analyzeLiveFrame(
        inputImage: InputImage,
        onComplete: () -> Unit
    ) {
        if (!isProcessingFrame.compareAndSet(false, true)) {
            onComplete()
            return
        }

        val threshold = currentState.confidenceThreshold
        viewModelScope.launch {
            try {
                val result = labelImageUseCase(inputImage, threshold)
                setState { copy(result = result) }
            } finally {
                isProcessingFrame.set(false)
                onComplete()
            }
        }
    }

    private fun analyzeBitmap(bitmap: Bitmap, threshold: Float) {
        setState { copy(result = MlKitResult.Loading) }
        viewModelScope.launch {
            val inputImage = BitmapUtils.bitmapToInputImage(bitmap)
            val result = labelImageUseCase(inputImage, threshold)
            setState { copy(result = result) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        cameraXManager.release()
        labelImageUseCase.release()
    }
}
