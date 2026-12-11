package android.ai.smartvisionaimlkitplayground.feature.documentscanner.domain.model

enum class ScannerModeOption(val displayName: String, val description: String) {
    FULL(
        displayName = "Full (AI Clean)",
        description = "Auto-crop, perspective fix, filters, shadow & stain removal"
    ),
    BASE_WITH_FILTER(
        displayName = "Base + Filters",
        description = "Auto-crop, rotation, and image filters"
    ),
    BASE(
        displayName = "Base",
        description = "Basic crop and rotation without filters"
    )
}

data class ScannedPage(
    val pageNumber: Int,
    val imageUriString: String
)

data class ScannedDocumentResult(
    val pages: List<ScannedPage>,
    val pdfUriString: String?,
    val pdfPageCount: Int,
    val scannerMode: ScannerModeOption
)
