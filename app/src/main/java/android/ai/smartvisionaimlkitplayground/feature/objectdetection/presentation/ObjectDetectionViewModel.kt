package android.ai.smartvisionaimlkitplayground.feature.objectdetection.presentation

import android.ai.smartvisionaimlkitplayground.core.base.BaseViewModel
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.camera.CameraXManager
import android.ai.smartvisionaimlkitplayground.core.camera.FrameInfo
import android.ai.smartvisionaimlkitplayground.core.utils.BitmapUtils
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.model.ObjectDetectionConfig
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.usecase.DetectObjectsUseCase
import android.graphics.Bitmap
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.common.InputImage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

@HiltViewModel
class ObjectDetectionViewModel @Inject constructor(
    private val detectObjectsUseCase: DetectObjectsUseCase,
    val cameraXManager: CameraXManager
) : BaseViewModel<ObjectDetectionUiState, ObjectDetectionIntent, ObjectDetectionEffect>(
    initialState = ObjectDetectionUiState()
) {
    private val isProcessingFrame = AtomicBoolean(false)

    override fun handleIntent(intent: ObjectDetectionIntent) {
        when (intent) {
            is ObjectDetectionIntent.SelectInputMode -> {
                setState {
                    copy(
                        inputMode = intent.mode,
                        result = MlKitResult.Idle,
                        frameInfo = if (intent.mode == ObjectInputMode.GALLERY) null else frameInfo
                    )
                }
            }

            is ObjectDetectionIntent.ToggleMultipleObjects -> {
                setState { copy(enableMultipleObjects = !enableMultipleObjects) }
                reanalyzeGalleryIfPresent()
            }

            is ObjectDetectionIntent.ToggleClassification -> {
                setState { copy(enableClassification = !enableClassification) }
                reanalyzeGalleryIfPresent()
            }

            is ObjectDetectionIntent.AnalyzeLiveFrame -> {
                analyzeLiveFrame(intent.inputImage, intent.frameInfo, intent.onComplete)
            }

            is ObjectDetectionIntent.AnalyzeBitmap -> {
                setState { copy(selectedBitmap = intent.bitmap) }
                analyzeBitmap(intent.bitmap)
            }

            is ObjectDetectionIntent.ToggleLensFacing -> {
                val nextLens = cameraXManager.toggleLensFacing()
                setState { copy(lensFacing = nextLens, result = MlKitResult.Idle) }
            }

            is ObjectDetectionIntent.ToggleFlash -> {
                cameraXManager.toggleFlash()
            }
        }
    }

    private fun reanalyzeGalleryIfPresent() {
        val bitmap = currentState.selectedBitmap
        if (currentState.inputMode == ObjectInputMode.GALLERY && bitmap != null) {
            analyzeBitmap(bitmap)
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

        val config = ObjectDetectionConfig(
            isStreamMode = true,
            enableMultipleObjects = currentState.enableMultipleObjects,
            enableClassification = currentState.enableClassification
        )

        viewModelScope.launch {
            try {
                val result = detectObjectsUseCase(inputImage, config)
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

    private fun analyzeBitmap(bitmap: Bitmap) {
        val config = ObjectDetectionConfig(
            isStreamMode = false,
            enableMultipleObjects = currentState.enableMultipleObjects,
            enableClassification = currentState.enableClassification
        )
        setState { copy(result = MlKitResult.Loading) }
        viewModelScope.launch {
            val inputImage = BitmapUtils.bitmapToInputImage(bitmap)
            val result = detectObjectsUseCase(inputImage, config)
            setState { copy(result = result) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        cameraXManager.release()
        detectObjectsUseCase.release()
    }
}
