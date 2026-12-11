package android.ai.smartvisionaimlkitplayground.feature.facemesh.presentation

import android.ai.smartvisionaimlkitplayground.core.base.BaseViewModel
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.camera.CameraXManager
import android.ai.smartvisionaimlkitplayground.core.camera.FrameInfo
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.usecase.DetectFaceMeshUseCase
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.common.InputImage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

@HiltViewModel
class FaceMeshViewModel @Inject constructor(
    private val detectFaceMeshUseCase: DetectFaceMeshUseCase,
    val cameraXManager: CameraXManager
) : BaseViewModel<FaceMeshUiState, FaceMeshIntent, FaceMeshEffect>(
    initialState = FaceMeshUiState()
) {
    private val isProcessingFrame = AtomicBoolean(false)

    override fun handleIntent(intent: FaceMeshIntent) {
        when (intent) {
            is FaceMeshIntent.SelectMode -> {
                setState { copy(mode = intent.mode) }
            }

            is FaceMeshIntent.AnalyzeLiveFrame -> {
                analyzeLiveFrame(intent.inputImage, intent.frameInfo, intent.onComplete)
            }

            is FaceMeshIntent.ToggleTriangles -> {
                setState { copy(showTriangles = !showTriangles) }
            }

            is FaceMeshIntent.TogglePoints -> {
                setState { copy(showPoints = !showPoints) }
            }

            is FaceMeshIntent.ToggleLensFacing -> {
                val nextLens = cameraXManager.toggleLensFacing()
                setState { copy(lensFacing = nextLens, result = MlKitResult.Idle) }
            }

            is FaceMeshIntent.ToggleFlash -> {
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

        val mode = currentState.mode
        viewModelScope.launch {
            try {
                val result = detectFaceMeshUseCase(inputImage, mode)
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

    override fun onCleared() {
        super.onCleared()
        cameraXManager.release()
        detectFaceMeshUseCase.release()
    }
}
