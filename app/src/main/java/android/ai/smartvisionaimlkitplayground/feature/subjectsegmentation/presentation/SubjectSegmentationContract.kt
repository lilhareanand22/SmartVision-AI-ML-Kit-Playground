package android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.UiEffect
import android.ai.smartvisionaimlkitplayground.core.base.UiIntent
import android.ai.smartvisionaimlkitplayground.core.base.UiState
import android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.domain.model.SubjectSegmentationResult
import android.graphics.Bitmap
import androidx.camera.core.CameraSelector

enum class SubjectInputMode(val label: String) {
    GALLERY("Gallery"),
    CAMERA_CAPTURE("Capture Photo")
}

data class SubjectSegmentationUiState(
    val inputMode: SubjectInputMode = SubjectInputMode.GALLERY,
    val lensFacing: Int = CameraSelector.LENS_FACING_BACK,
    val selectedBitmap: Bitmap? = null,
    val selectedSubjectIndex: Int? = null,
    val result: MlKitResult<SubjectSegmentationResult> = MlKitResult.Idle
) : UiState

sealed interface SubjectSegmentationIntent : UiIntent {
    data class SelectInputMode(val mode: SubjectInputMode) : SubjectSegmentationIntent
    data class AnalyzeBitmap(val bitmap: Bitmap) : SubjectSegmentationIntent
    data object CapturePhotoAndSegment : SubjectSegmentationIntent
    data class SelectSubjectIndex(val index: Int?) : SubjectSegmentationIntent
    data object ToggleLensFacing : SubjectSegmentationIntent
    data object ClearResult : SubjectSegmentationIntent
}

sealed interface SubjectSegmentationEffect : UiEffect {
    data class ShowMessage(val message: String) : SubjectSegmentationEffect
}
