package android.ai.smartvisionaimlkitplayground.feature.translation.presentation

import android.ai.smartvisionaimlkitplayground.core.base.BaseViewModel
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.getOrNull
import android.ai.smartvisionaimlkitplayground.feature.languageid.domain.usecase.IdentifyLanguageUseCase
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.usecase.TranslateTextUseCase
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TranslationViewModel @Inject constructor(
    private val translateTextUseCase: TranslateTextUseCase,
    private val identifyLanguageUseCase: IdentifyLanguageUseCase
) : BaseViewModel<TranslationUiState, TranslationIntent, TranslationEffect>(
    initialState = TranslationUiState()
) {
    init {
        refreshSupportedLanguages()
    }

    override fun handleIntent(intent: TranslationIntent) {
        when (intent) {
            is TranslationIntent.UpdateInputText -> {
                setState { copy(inputText = intent.text, detectedSourceLabel = null) }
            }

            is TranslationIntent.SelectSourceLanguage -> {
                setState { copy(sourceLanguageCode = intent.code, autoDetectSource = false) }
            }

            is TranslationIntent.SelectTargetLanguage -> {
                setState { copy(targetLanguageCode = intent.code) }
            }

            is TranslationIntent.SwapLanguages -> {
                val src = currentState.sourceLanguageCode
                val tgt = currentState.targetLanguageCode
                val previousOutput = currentState.result.getOrNull()?.translatedText
                setState {
                    copy(
                        sourceLanguageCode = tgt,
                        targetLanguageCode = src,
                        autoDetectSource = false,
                        inputText = previousOutput ?: inputText,
                        result = MlKitResult.Idle
                    )
                }
            }

            is TranslationIntent.ToggleAutoDetect -> {
                setState { copy(autoDetectSource = !autoDetectSource, detectedSourceLabel = null) }
            }

            is TranslationIntent.TranslateNow -> {
                performTranslation()
            }

            is TranslationIntent.DownloadModel -> {
                manageModelDownload(intent.code)
            }

            is TranslationIntent.DeleteModel -> {
                manageModelDelete(intent.code)
            }

            is TranslationIntent.CopyTranslation -> {
                val translated = currentState.result.getOrNull()?.translatedText.orEmpty()
                if (translated.isBlank()) {
                    sendEffect(TranslationEffect.ShowMessage("No translated text to copy."))
                } else {
                    sendEffect(TranslationEffect.CopyToClipboard(translated))
                }
            }

            is TranslationIntent.ClearInput -> {
                setState { copy(inputText = "", detectedSourceLabel = null, result = MlKitResult.Idle) }
            }
        }
    }

    private fun refreshSupportedLanguages() {
        viewModelScope.launch {
            val languages = translateTextUseCase.getSupportedLanguages()
            setState { copy(availableLanguages = languages) }
        }
    }

    private fun performTranslation() {
        val text = currentState.inputText.trim()
        if (text.isEmpty()) {
            sendEffect(TranslationEffect.ShowMessage("Enter text to translate."))
            return
        }

        setState { copy(result = MlKitResult.Loading) }
        viewModelScope.launch {
            var sourceCode = currentState.sourceLanguageCode
            var detectedLabel: String? = null

            if (currentState.autoDetectSource) {
                val idResult = identifyLanguageUseCase(text, confidenceThreshold = 0.35f)
                val primary = idResult.getOrNull()?.primaryLanguage
                if (primary != null && currentState.availableLanguages.any { it.code == primary.languageCode }) {
                    sourceCode = primary.languageCode
                    detectedLabel = "Auto-detected: ${primary.displayName}"
                }
            }

            val translationResult = translateTextUseCase(
                text = text,
                sourceCode = sourceCode,
                targetCode = currentState.targetLanguageCode
            )
            setState {
                copy(
                    sourceLanguageCode = sourceCode,
                    detectedSourceLabel = detectedLabel,
                    result = translationResult
                )
            }
            refreshSupportedLanguages()
        }
    }

    private fun manageModelDownload(code: String) {
        setState { copy(busyModelCode = code) }
        viewModelScope.launch {
            when (val res = translateTextUseCase.downloadModel(code)) {
                is MlKitResult.Success -> {
                    refreshSupportedLanguages()
                    sendEffect(TranslationEffect.ShowMessage("Downloaded '$code' offline model"))
                }
                is MlKitResult.Error -> {
                    sendEffect(TranslationEffect.ShowMessage(res.message))
                }
                else -> Unit
            }
            setState { copy(busyModelCode = null) }
        }
    }

    private fun manageModelDelete(code: String) {
        setState { copy(busyModelCode = code) }
        viewModelScope.launch {
            when (val res = translateTextUseCase.deleteModel(code)) {
                is MlKitResult.Success -> {
                    refreshSupportedLanguages()
                    sendEffect(TranslationEffect.ShowMessage("Deleted '$code' model"))
                }
                is MlKitResult.Error -> {
                    sendEffect(TranslationEffect.ShowMessage(res.message))
                }
                else -> Unit
            }
            setState { copy(busyModelCode = null) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        translateTextUseCase.release()
        identifyLanguageUseCase.release()
    }
}
