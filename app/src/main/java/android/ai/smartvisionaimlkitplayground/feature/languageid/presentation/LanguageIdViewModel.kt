package android.ai.smartvisionaimlkitplayground.feature.languageid.presentation

import android.ai.smartvisionaimlkitplayground.core.base.BaseViewModel
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.languageid.domain.usecase.IdentifyLanguageUseCase
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LanguageIdViewModel @Inject constructor(
    private val identifyLanguageUseCase: IdentifyLanguageUseCase
) : BaseViewModel<LanguageIdUiState, LanguageIdIntent, LanguageIdEffect>(
    initialState = LanguageIdUiState()
) {
    private var identificationJob: Job? = null

    override fun handleIntent(intent: LanguageIdIntent) {
        when (intent) {
            is LanguageIdIntent.UpdateInputText -> {
                setState { copy(inputText = intent.text) }
                triggerIdentification(intent.text, currentState.confidenceThreshold, debounceMs = 150L)
            }

            is LanguageIdIntent.UpdateConfidenceThreshold -> {
                val clamped = intent.threshold.coerceIn(0.05f, 0.95f)
                setState { copy(confidenceThreshold = clamped) }
                triggerIdentification(currentState.inputText, clamped, debounceMs = 0L)
            }

            is LanguageIdIntent.ToggleShowAllCandidates -> {
                setState { copy(showAllCandidates = !showAllCandidates) }
            }

            is LanguageIdIntent.SelectSample -> {
                setState { copy(inputText = intent.sample.text) }
                triggerIdentification(intent.sample.text, currentState.confidenceThreshold, debounceMs = 0L)
            }

            is LanguageIdIntent.ClearInput -> {
                identificationJob?.cancel()
                setState { copy(inputText = "", result = MlKitResult.Idle) }
            }
        }
    }

    private fun triggerIdentification(
        text: String,
        threshold: Float,
        debounceMs: Long
    ) {
        identificationJob?.cancel()
        if (text.isBlank()) {
            setState { copy(result = MlKitResult.Idle) }
            return
        }

        identificationJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)
            val result = identifyLanguageUseCase(text, threshold)
            setState { copy(result = result) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        identifyLanguageUseCase.release()
    }
}
