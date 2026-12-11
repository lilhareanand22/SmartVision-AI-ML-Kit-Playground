package android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.presentation

import android.ai.smartvisionaimlkitplayground.core.base.BaseViewModel
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkStroke
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.usecase.RecognizeDigitalInkUseCase
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DigitalInkViewModel @Inject constructor(
    private val recognizeDigitalInkUseCase: RecognizeDigitalInkUseCase
) : BaseViewModel<DigitalInkUiState, DigitalInkIntent, DigitalInkEffect>(
    initialState = DigitalInkUiState()
) {
    init {
        loadLanguages()
    }

    override fun handleIntent(intent: DigitalInkIntent) {
        when (intent) {
            is DigitalInkIntent.StartStroke -> {
                setState { copy(activeStroke = listOf(intent.point)) }
            }

            is DigitalInkIntent.ContinueStroke -> {
                setState { copy(activeStroke = activeStroke + intent.point) }
            }

            is DigitalInkIntent.EndStroke -> {
                val active = currentState.activeStroke
                if (active.isNotEmpty()) {
                    setState {
                        copy(
                            strokes = strokes + InkStroke(active),
                            activeStroke = emptyList()
                        )
                    }
                }
            }

            is DigitalInkIntent.UpdateWritingArea -> {
                setState {
                    copy(
                        writingAreaWidth = intent.width,
                        writingAreaHeight = intent.height
                    )
                }
            }

            is DigitalInkIntent.SelectLanguage -> {
                setState { copy(selectedLanguageTag = intent.tag) }
                if (currentState.strokes.isNotEmpty()) {
                    recognizeCurrentStrokes(intent.tag)
                }
            }

            is DigitalInkIntent.RecognizeNow -> {
                if (currentState.strokes.isEmpty()) {
                    sendEffect(DigitalInkEffect.ShowMessage("Draw something on the canvas first."))
                } else {
                    recognizeCurrentStrokes(currentState.selectedLanguageTag)
                }
            }

            is DigitalInkIntent.UndoStroke -> {
                if (currentState.strokes.isNotEmpty()) {
                    val updated = currentState.strokes.dropLast(1)
                    setState {
                        copy(
                            strokes = updated,
                            result = if (updated.isEmpty()) MlKitResult.Idle else result
                        )
                    }
                }
            }

            is DigitalInkIntent.ClearCanvas -> {
                setState {
                    copy(
                        strokes = emptyList(),
                        activeStroke = emptyList(),
                        result = MlKitResult.Idle
                    )
                }
            }

            is DigitalInkIntent.CopyCandidate -> {
                sendEffect(DigitalInkEffect.CopyToClipboard(intent.text))
            }
        }
    }

    private fun loadLanguages() {
        viewModelScope.launch {
            val languages = recognizeDigitalInkUseCase.getSupportedLanguages()
            setState { copy(languages = languages) }
        }
    }

    private fun recognizeCurrentStrokes(languageTag: String) {
        val strokes = currentState.strokes
        val width = currentState.writingAreaWidth
        val height = currentState.writingAreaHeight

        setState { copy(result = MlKitResult.Loading) }
        viewModelScope.launch {
            val result = recognizeDigitalInkUseCase(
                strokes = strokes,
                languageTag = languageTag,
                writingAreaWidth = width,
                writingAreaHeight = height
            )
            setState { copy(result = result) }
            loadLanguages()
        }
    }

    override fun onCleared() {
        super.onCleared()
        recognizeDigitalInkUseCase.release()
    }
}
