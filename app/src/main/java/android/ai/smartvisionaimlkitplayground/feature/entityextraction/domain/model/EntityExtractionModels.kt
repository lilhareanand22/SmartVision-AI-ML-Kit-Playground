package android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.model

enum class ExtractedEntityType(val label: String) {
    ALL("All"),
    DATE_TIME("Date / Time"),
    PHONE("Phone"),
    EMAIL("Email"),
    URL("URL"),
    ADDRESS("Address"),
    FLIGHT_NUMBER("Flight"),
    MONEY("Money"),
    IBAN("IBAN"),
    ISBN("ISBN"),
    TRACKING_NUMBER("Tracking"),
    PAYMENT_CARD("Card"),
    OTHER("Other")
}

data class ExtractedEntityInfo(
    val annotatedText: String,
    val start: Int,
    val end: Int,
    val type: ExtractedEntityType,
    val typeLabel: String,
    val details: String,
    val actionUri: String? = null
)

data class EntityExtractionResult(
    val sourceText: String,
    val entities: List<ExtractedEntityInfo>
)
