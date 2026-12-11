package android.ai.smartvisionaimlkitplayground.feature.home

import android.ai.smartvisionaimlkitplayground.feature.home.model.FeatureCategory
import android.ai.smartvisionaimlkitplayground.navigation.Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeViewModelTest {

    @Test
    fun `initial state contains all 15 ML Kit features`() {
        val viewModel = HomeViewModel()
        assertEquals(15, viewModel.currentState.allFeatures.size)
        assertEquals(15, viewModel.currentState.filteredFeatures.size)
        assertEquals(FeatureCategory.ALL, viewModel.currentState.selectedCategory)
    }

    @Test
    fun `category and search filters narrow feature list accurately`() {
        val viewModel = HomeViewModel()

        viewModel.sendIntent(HomeIntent.SelectCategory(FeatureCategory.NATURAL_LANGUAGE))
        assertTrue(
            viewModel.currentState.filteredFeatures.all {
                it.category == FeatureCategory.NATURAL_LANGUAGE
            }
        )
        assertEquals(4, viewModel.currentState.filteredFeatures.size)

        viewModel.sendIntent(HomeIntent.UpdateSearchQuery("Translate"))
        assertEquals(1, viewModel.currentState.filteredFeatures.size)
        assertEquals(Route.Translation, viewModel.currentState.filteredFeatures.first().route)
    }

    @Test
    fun `clearing search restores full category feature list`() {
        val viewModel = HomeViewModel()

        viewModel.sendIntent(HomeIntent.SelectCategory(FeatureCategory.VISION))
        val visionCount = viewModel.currentState.filteredFeatures.size
        assertEquals(9, visionCount)

        viewModel.sendIntent(HomeIntent.UpdateSearchQuery("Pose"))
        assertEquals(1, viewModel.currentState.filteredFeatures.size)

        viewModel.sendIntent(HomeIntent.UpdateSearchQuery(""))
        assertEquals(visionCount, viewModel.currentState.filteredFeatures.size)
    }
}
