package android.ai.smartvisionaimlkitplayground.feature.posedetection.presentation

import android.ai.smartvisionaimlkitplayground.core.base.BaseViewModel
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.getOrNull
import android.ai.smartvisionaimlkitplayground.core.camera.CameraXManager
import android.ai.smartvisionaimlkitplayground.core.camera.FrameInfo
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model.SquatRepCounter
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.usecase.DetectPoseUseCase
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.common.InputImage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

@HiltViewModel
class PoseDetectionViewModel @Inject constructor(
    private val detectPoseUseCase: DetectPoseUseCase,
    val cameraXManager: CameraXManager
) : BaseViewModel<PoseDetectionUiState, PoseDetectionIntent, PoseDetectionEffect>(
    initialState = PoseDetectionUiState()
) {
    private val isProcessingFrame = AtomicBoolean(false)
    private val squatCounter = SquatRepCounter()

    override fun handleIntent(intent: PoseDetectionIntent) {
        when (intent) {
            is PoseDetectionIntent.SelectModelMode -> {
                setState { copy(modelMode = intent.mode) }
            }

            is PoseDetectionIntent.AnalyzeLiveFrame -> {
                analyzeLiveFrame(intent.inputImage, intent.frameInfo, intent.onComplete)
            }

            is PoseDetectionIntent.ToggleSkeleton -> {
                setState { copy(showSkeleton = !showSkeleton) }
            }

            is PoseDetectionIntent.ToggleLensFacing -> {
                val nextLens = cameraXManager.toggleLensFacing()
                setState { copy(lensFacing = nextLens, result = MlKitResult.Idle) }
            }

            is PoseDetectionIntent.ToggleFlash -> {
                cameraXManager.toggleFlash()
            }

            is PoseDetectionIntent.ResetSquatCounter -> {
                squatCounter.reset()
                setState {
                    copy(
                        squatCount = 0,
                        isSquatting = false,
                        kneeAngleDegrees = null
                    )
                }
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

        val mode = currentState.modelMode
        viewModelScope.launch {
            try {
                val result = detectPoseUseCase(inputImage, mode)
                val landmarks = result.getOrNull()?.landmarks.orEmpty()
                val kneeAngle = squatCounter.update(landmarks)

                setState {
                    copy(
                        frameInfo = frameInfo,
                        result = result,
                        squatCount = squatCounter.repCount,
                        isSquatting = squatCounter.isSquatting,
                        kneeAngleDegrees = kneeAngle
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
        detectPoseUseCase.release()
    }
}
