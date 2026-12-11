package android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.UiEffect
import android.ai.smartvisionaimlkitplayground.core.base.UiIntent
import android.ai.smartvisionaimlkitplayground.core.base.UiState
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.DigitalInkResult
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkPoint
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkRecognitionLanguage
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkStroke

data class DigitalInkUiState(
    val strokes: List<InkStroke> = emptyList(),
    val activeStroke: List<InkPoint> = emptyList(),
    val selectedLanguageTag: String = "en-US",
    val languages: List<InkRecognitionLanguage> = emptyList(),
    val writingAreaWidth: Float = 0f,
    val writingAreaHeight: Float = 0f,
    val result: MlKitResult<DigitalInkResult> = MlKitResult.Idle
) : UiState

sealed interface DigitalInkIntent : UiIntent {
    data class StartStroke(val point: InkPoint) : DigitalInkIntent
    data class ContinueStroke(val point: InkPoint) : DigitalInkIntent
    data object EndStroke : DigitalInkIntent
    data class UpdateWritingArea(val width: Float, val height: Float) : DigitalInkIntent
    data class SelectLanguage(val tag: String) : DigitalInkIntent
    data object RecognizeNow : DigitalInkIntent
    data object UndoStroke : DigitalInkIntent
    data object ClearCanvas : DigitalInkIntent
    data class CopyCandidate(val text: String) : DigitalInkIntent
}

sealed interface DigitalInkEffect : UiEffect {
    data class CopyToClipboard(val text: String) : DigitalInkEffect
    data class ShowMessage(val message: String) : DigitalInkEffect
}
