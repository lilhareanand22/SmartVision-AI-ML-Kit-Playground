package android.ai.smartvisionaimlkitplayground.feature.facedetection.presentation

import android.ai.smartvisionaimlkitplayground.core.base.BaseViewModel
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.camera.CameraXManager
import android.ai.smartvisionaimlkitplayground.core.camera.FrameInfo
import android.ai.smartvisionaimlkitplayground.core.utils.BitmapUtils
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FacePerformanceMode
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.usecase.DetectFacesUseCase
import android.graphics.Bitmap
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.common.InputImage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

@HiltViewModel
class FaceDetectionViewModel @Inject constructor(
    private val detectFacesUseCase: DetectFacesUseCase,
    val cameraXManager: CameraXManager
) : BaseViewModel<FaceDetectionUiState, FaceDetectionIntent, FaceDetectionEffect>(
    initialState = FaceDetectionUiState()
) {
    private val isProcessingFrame = AtomicBoolean(false)

    override fun handleIntent(intent: FaceDetectionIntent) {
        when (intent) {
            is FaceDetectionIntent.SelectInputMode -> {
                setState {
                    copy(
                        inputMode = intent.mode,
                        result = MlKitResult.Idle,
                        frameInfo = if (intent.mode == FaceInputMode.GALLERY) null else frameInfo
                    )
                }
            }

            is FaceDetectionIntent.SelectPerformanceMode -> {
                setState { copy(performanceMode = intent.mode) }
                val bitmap = currentState.selectedBitmap
                if (currentState.inputMode == FaceInputMode.GALLERY && bitmap != null) {
                    analyzeBitmap(bitmap, intent.mode)
                }
            }

            is FaceDetectionIntent.AnalyzeLiveFrame -> {
                analyzeLiveFrame(intent.inputImage, intent.frameInfo, intent.onComplete)
            }

            is FaceDetectionIntent.AnalyzeBitmap -> {
                setState { copy(selectedBitmap = intent.bitmap) }
                analyzeBitmap(intent.bitmap, currentState.performanceMode)
            }

            is FaceDetectionIntent.ToggleLandmarks -> {
                setState { copy(showLandmarks = !showLandmarks) }
            }

            is FaceDetectionIntent.ToggleContours -> {
                setState { copy(showContours = !showContours) }
            }

            is FaceDetectionIntent.ToggleLensFacing -> {
                val nextLens = cameraXManager.toggleLensFacing()
                setState { copy(lensFacing = nextLens, result = MlKitResult.Idle) }
            }

            is FaceDetectionIntent.ToggleFlash -> {
                cameraXManager.toggleFlash()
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

        val mode = currentState.performanceMode
        viewModelScope.launch {
            try {
                val result = detectFacesUseCase(inputImage, mode)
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

    private fun analyzeBitmap(bitmap: Bitmap, mode: FacePerformanceMode) {
        setState { copy(result = MlKitResult.Loading) }
        viewModelScope.launch {
            val inputImage = BitmapUtils.bitmapToInputImage(bitmap)
            val result = detectFacesUseCase(inputImage, mode)
            setState { copy(result = result) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        cameraXManager.release()
        detectFacesUseCase.release()
    }
}
