package android.ai.smartvisionaimlkitplayground.feature.languageid.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.UiEffect
import android.ai.smartvisionaimlkitplayground.core.base.UiIntent
import android.ai.smartvisionaimlkitplayground.core.base.UiState
import android.ai.smartvisionaimlkitplayground.feature.languageid.domain.model.LanguageIdResult
import android.ai.smartvisionaimlkitplayground.feature.languageid.domain.model.LanguageSample

data class LanguageIdUiState(
    val inputText: String = "",
    val confidenceThreshold: Float = 0.3f,
    val showAllCandidates: Boolean = true,
    val samples: List<LanguageSample> = defaultSamples,
    val result: MlKitResult<LanguageIdResult> = MlKitResult.Idle
) : UiState {
    companion object {
        val defaultSamples = listOf(
            LanguageSample("English", "Machine learning on mobile devices is fast and private."),
            LanguageSample("Hindi", "स्मार्टफोन पर कृत्रिम बुद्धिमत्ता बहुत तेज़ है।"),
            LanguageSample("Japanese", "スマートフォンでの機械学習はとても便利です。"),
            LanguageSample("Spanish", "La inteligencia artificial en el dispositivo protege tu privacidad."),
            LanguageSample("French", "L'apprentissage automatique fonctionne hors ligne sur Android."),
            LanguageSample("Korean", "온디바이스 머신러닝은 빠르고 안전합니다."),
            LanguageSample("Arabic", "الذكاء الاصطناعي على الجهاز سريع وآمن للغاية.")
        )
    }
}

sealed interface LanguageIdIntent : UiIntent {
    data class UpdateInputText(val text: String) : LanguageIdIntent
    data class UpdateConfidenceThreshold(val threshold: Float) : LanguageIdIntent
    data object ToggleShowAllCandidates : LanguageIdIntent
    data class SelectSample(val sample: LanguageSample) : LanguageIdIntent
    data object ClearInput : LanguageIdIntent
}

sealed interface LanguageIdEffect : UiEffect
