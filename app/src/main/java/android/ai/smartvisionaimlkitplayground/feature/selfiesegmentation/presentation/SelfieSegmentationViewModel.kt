package android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.presentation

import android.ai.smartvisionaimlkitplayground.core.base.BaseViewModel
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.camera.CameraXManager
import android.ai.smartvisionaimlkitplayground.core.camera.FrameInfo
import android.ai.smartvisionaimlkitplayground.core.utils.BitmapUtils
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationEffectMode
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationMode
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.usecase.SegmentSelfieUseCase
import android.graphics.Bitmap
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.common.InputImage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

@HiltViewModel
class SelfieSegmentationViewModel @Inject constructor(
    private val segmentSelfieUseCase: SegmentSelfieUseCase,
    val cameraXManager: CameraXManager
) : BaseViewModel<SelfieSegmentationUiState, SelfieSegmentationIntent, SelfieSegmentationEffect>(
    initialState = SelfieSegmentationUiState()
) {
    private val isProcessingFrame = AtomicBoolean(false)

    override fun handleIntent(intent: SelfieSegmentationIntent) {
        when (intent) {
            is SelfieSegmentationIntent.SelectInputMode -> {
                setState {
                    copy(
                        inputMode = intent.mode,
                        result = MlKitResult.Idle,
                        frameInfo = if (intent.mode == SelfieInputMode.GALLERY) null else frameInfo
                    )
                }
            }

            is SelfieSegmentationIntent.SelectEffectMode -> {
                setState { copy(effectMode = intent.effectMode) }
                val bitmap = currentState.selectedBitmap
                if (currentState.inputMode == SelfieInputMode.GALLERY && bitmap != null) {
                    analyzeBitmap(bitmap, intent.effectMode)
                }
            }

            is SelfieSegmentationIntent.AnalyzeLiveFrame -> {
                analyzeLiveFrame(intent.inputImage, intent.frameInfo, intent.onComplete)
            }

            is SelfieSegmentationIntent.AnalyzeBitmap -> {
                setState { copy(selectedBitmap = intent.bitmap) }
                analyzeBitmap(intent.bitmap, currentState.effectMode)
            }

            is SelfieSegmentationIntent.ToggleLensFacing -> {
                val nextLens = cameraXManager.toggleLensFacing()
                setState { copy(lensFacing = nextLens, result = MlKitResult.Idle) }
            }

            is SelfieSegmentationIntent.ToggleFlash -> {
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

        val effectMode = currentState.effectMode
        viewModelScope.launch {
            try {
                val result = segmentSelfieUseCase(
                    inputImage = inputImage,
                    mode = SegmentationMode.STREAM,
                    effectMode = effectMode
                )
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

    private fun analyzeBitmap(bitmap: Bitmap, effectMode: SegmentationEffectMode) {
        setState { copy(result = MlKitResult.Loading) }
        viewModelScope.launch {
            val inputImage = BitmapUtils.bitmapToInputImage(bitmap)
            val result = segmentSelfieUseCase(
                inputImage = inputImage,
                mode = SegmentationMode.SINGLE_IMAGE,
                effectMode = effectMode
            )
            setState { copy(result = result) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        cameraXManager.release()
        segmentSelfieUseCase.release()
    }
}
