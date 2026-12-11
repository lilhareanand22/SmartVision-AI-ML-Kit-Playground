package android.ai.smartvisionaimlkitplayground.feature.languageid.domain.model

data class IdentifiedLanguageInfo(
    val languageCode: String,
    val displayName: String,
    val confidence: Float
)

data class LanguageIdResult(
    val inputText: String,
    val primaryLanguage: IdentifiedLanguageInfo?,
    val possibleLanguages: List<IdentifiedLanguageInfo>,
    val confidenceThreshold: Float
)

data class LanguageSample(
    val label: String,
    val text: String
)
