package android.ai.smartvisionaimlkitplayground.feature.translation.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.UiEffect
import android.ai.smartvisionaimlkitplayground.core.base.UiIntent
import android.ai.smartvisionaimlkitplayground.core.base.UiState
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.model.TranslationLanguage
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.model.TranslationResult

data class TranslationUiState(
    val inputText: String = "",
    val sourceLanguageCode: String = "en",
    val targetLanguageCode: String = "es",
    val availableLanguages: List<TranslationLanguage> = emptyList(),
    val autoDetectSource: Boolean = false,
    val detectedSourceLabel: String? = null,
    val busyModelCode: String? = null,
    val result: MlKitResult<TranslationResult> = MlKitResult.Idle
) : UiState {
    val downloadedLanguages: List<TranslationLanguage>
        get() = availableLanguages.filter { it.isDownloaded }
}

sealed interface TranslationIntent : UiIntent {
    data class UpdateInputText(val text: String) : TranslationIntent
    data class SelectSourceLanguage(val code: String) : TranslationIntent
    data class SelectTargetLanguage(val code: String) : TranslationIntent
    data object SwapLanguages : TranslationIntent
    data object ToggleAutoDetect : TranslationIntent
    data object TranslateNow : TranslationIntent
    data class DownloadModel(val code: String) : TranslationIntent
    data class DeleteModel(val code: String) : TranslationIntent
    data object CopyTranslation : TranslationIntent
    data object ClearInput : TranslationIntent
}

sealed interface TranslationEffect : UiEffect {
    data class CopyToClipboard(val text: String) : TranslationEffect
    data class ShowMessage(val message: String) : TranslationEffect
}
