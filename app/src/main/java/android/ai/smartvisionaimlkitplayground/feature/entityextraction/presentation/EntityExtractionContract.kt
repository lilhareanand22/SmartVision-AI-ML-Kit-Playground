package android.ai.smartvisionaimlkitplayground.feature.entityextraction.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.UiEffect
import android.ai.smartvisionaimlkitplayground.core.base.UiIntent
import android.ai.smartvisionaimlkitplayground.core.base.UiState
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.model.EntityExtractionResult
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.model.ExtractedEntityType

data class EntitySample(
    val label: String,
    val text: String
)

data class EntityExtractionUiState(
    val inputText: String = defaultSamples.first().text,
    val selectedFilter: ExtractedEntityType = ExtractedEntityType.ALL,
    val samples: List<EntitySample> = defaultSamples,
    val result: MlKitResult<EntityExtractionResult> = MlKitResult.Idle
) : UiState {
    companion object {
        val defaultSamples = listOf(
            EntitySample(
                label = "Travel Itinerary",
                text = "Flight AA102 departs tomorrow at 9:30 AM. Hotel check-in at 1600 Amphitheatre Pkwy, Mountain View, CA. Call +1-650-253-0000 or visit https://example.com."
            ),
            EntitySample(
                label = "Invoice & Finance",
                text = "Invoice total: $249.99. Wire to IBAN DE89370400440532013000 or contact billing@smartvision.dev."
            ),
            EntitySample(
                label = "Shipping & Books",
                text = "Order tracking 1Z999AA10123456784 shipped! Book ISBN 978-0-13-468599-1 arrives Friday."
            )
        )
    }
}

sealed interface EntityExtractionIntent : UiIntent {
    data class UpdateInputText(val text: String) : EntityExtractionIntent
    data class SelectSample(val sample: EntitySample) : EntityExtractionIntent
    data class SelectTypeFilter(val type: ExtractedEntityType) : EntityExtractionIntent
    data object ExtractNow : EntityExtractionIntent
    data class OpenActionUri(val uriString: String) : EntityExtractionIntent
    data class CopyEntity(val text: String) : EntityExtractionIntent
    data object ClearInput : EntityExtractionIntent
}

sealed interface EntityExtractionEffect : UiEffect {
    data class LaunchUri(val uriString: String) : EntityExtractionEffect
    data class CopyToClipboard(val text: String) : EntityExtractionEffect
    data class ShowMessage(val message: String) : EntityExtractionEffect
}
