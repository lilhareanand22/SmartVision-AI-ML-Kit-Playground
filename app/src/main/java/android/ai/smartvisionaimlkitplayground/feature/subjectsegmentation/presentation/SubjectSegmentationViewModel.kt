package android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.presentation

import android.ai.smartvisionaimlkitplayground.core.base.BaseViewModel
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.camera.CameraXManager
import android.ai.smartvisionaimlkitplayground.core.camera.ImageCaptureHelper
import android.ai.smartvisionaimlkitplayground.core.utils.BitmapUtils
import android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.domain.usecase.SegmentSubjectsUseCase
import android.graphics.Bitmap
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubjectSegmentationViewModel @Inject constructor(
    private val segmentSubjectsUseCase: SegmentSubjectsUseCase,
    val cameraXManager: CameraXManager,
    private val imageCaptureHelper: ImageCaptureHelper
) : BaseViewModel<SubjectSegmentationUiState, SubjectSegmentationIntent, SubjectSegmentationEffect>(
    initialState = SubjectSegmentationUiState()
) {

    override fun handleIntent(intent: SubjectSegmentationIntent) {
        when (intent) {
            is SubjectSegmentationIntent.SelectInputMode -> {
                setState { copy(inputMode = intent.mode) }
            }

            is SubjectSegmentationIntent.AnalyzeBitmap -> {
                analyzeBitmap(intent.bitmap)
            }

            is SubjectSegmentationIntent.CapturePhotoAndSegment -> {
                captureAndSegment()
            }

            is SubjectSegmentationIntent.SelectSubjectIndex -> {
                setState { copy(selectedSubjectIndex = intent.index) }
            }

            is SubjectSegmentationIntent.ToggleLensFacing -> {
                val nextLens = cameraXManager.toggleLensFacing()
                setState { copy(lensFacing = nextLens) }
            }

            is SubjectSegmentationIntent.ClearResult -> {
                setState {
                    copy(
                        selectedBitmap = null,
                        selectedSubjectIndex = null,
                        result = MlKitResult.Idle
                    )
                }
            }
        }
    }

    private fun captureAndSegment() {
        setState { copy(result = MlKitResult.Loading) }
        viewModelScope.launch {
            try {
                val bitmap = imageCaptureHelper.captureBitmap(cameraXManager)
                setState { copy(inputMode = SubjectInputMode.GALLERY) }
                analyzeBitmap(bitmap)
            } catch (e: Exception) {
                setState {
                    copy(
                        result = MlKitResult.Error(
                            exception = e,
                            message = e.localizedMessage ?: "Failed to capture photo."
                        )
                    )
                }
            }
        }
    }

    private fun analyzeBitmap(bitmap: Bitmap) {
        setState {
            copy(
                selectedBitmap = bitmap,
                selectedSubjectIndex = null,
                result = MlKitResult.Loading
            )
        }
        viewModelScope.launch {
            val inputImage = BitmapUtils.bitmapToInputImage(bitmap)
            val result = segmentSubjectsUseCase(inputImage)
            setState { copy(result = result) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        cameraXManager.release()
        segmentSubjectsUseCase.release()
    }
}
