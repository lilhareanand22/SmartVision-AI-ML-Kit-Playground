package android.ai.smartvisionaimlkitplayground.feature.home

import android.ai.smartvisionaimlkitplayground.core.base.UiEffect
import android.ai.smartvisionaimlkitplayground.core.base.UiIntent
import android.ai.smartvisionaimlkitplayground.core.base.UiState
import android.ai.smartvisionaimlkitplayground.feature.home.model.FeatureCategory
import android.ai.smartvisionaimlkitplayground.feature.home.model.FeatureItem
import android.ai.smartvisionaimlkitplayground.navigation.Route

data class HomeUiState(
    val allFeatures: List<FeatureItem> = emptyList(),
    val filteredFeatures: List<FeatureItem> = emptyList(),
    val selectedCategory: FeatureCategory = FeatureCategory.ALL,
    val searchQuery: String = ""
) : UiState

sealed interface HomeIntent : UiIntent {
    data class SelectCategory(val category: FeatureCategory) : HomeIntent
    data class UpdateSearchQuery(val query: String) : HomeIntent
    data class OpenFeature(val feature: FeatureItem) : HomeIntent
}

sealed interface HomeEffect : UiEffect {
    data class NavigateTo(val route: Route) : HomeEffect
}
