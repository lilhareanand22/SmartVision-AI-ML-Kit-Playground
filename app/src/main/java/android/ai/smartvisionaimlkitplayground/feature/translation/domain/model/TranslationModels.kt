package android.ai.smartvisionaimlkitplayground.feature.translation.domain.model

data class TranslationLanguage(
    val code: String,
    val displayName: String,
    val isDownloaded: Boolean = false
)

data class TranslationResult(
    val sourceText: String,
    val translatedText: String,
    val sourceLanguageCode: String,
    val targetLanguageCode: String
)
