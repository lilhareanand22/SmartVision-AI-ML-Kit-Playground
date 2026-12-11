package android.ai.smartvisionaimlkitplayground.feature.entityextraction.presentation

import android.ai.smartvisionaimlkitplayground.core.base.BaseViewModel
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.usecase.ExtractEntitiesUseCase
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EntityExtractionViewModel @Inject constructor(
    private val extractEntitiesUseCase: ExtractEntitiesUseCase
) : BaseViewModel<EntityExtractionUiState, EntityExtractionIntent, EntityExtractionEffect>(
    initialState = EntityExtractionUiState()
) {

    override fun handleIntent(intent: EntityExtractionIntent) {
        when (intent) {
            is EntityExtractionIntent.UpdateInputText -> {
                setState { copy(inputText = intent.text) }
            }

            is EntityExtractionIntent.SelectSample -> {
                setState { copy(inputText = intent.sample.text) }
                extractEntities(intent.sample.text)
            }

            is EntityExtractionIntent.SelectTypeFilter -> {
                setState { copy(selectedFilter = intent.type) }
            }

            is EntityExtractionIntent.ExtractNow -> {
                val text = currentState.inputText.trim()
                if (text.isEmpty()) {
                    sendEffect(EntityExtractionEffect.ShowMessage("Enter text to extract entities."))
                } else {
                    extractEntities(text)
                }
            }

            is EntityExtractionIntent.OpenActionUri -> {
                sendEffect(EntityExtractionEffect.LaunchUri(intent.uriString))
            }

            is EntityExtractionIntent.CopyEntity -> {
                sendEffect(EntityExtractionEffect.CopyToClipboard(intent.text))
            }

            is EntityExtractionIntent.ClearInput -> {
                setState { copy(inputText = "", result = MlKitResult.Idle) }
            }
        }
    }

    private fun extractEntities(text: String) {
        setState { copy(result = MlKitResult.Loading) }
        viewModelScope.launch {
            val result = extractEntitiesUseCase(text)
            setState { copy(result = result) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        extractEntitiesUseCase.release()
    }
}
