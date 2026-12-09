package android.ai.smartvisionaimlkitplayground.feature.home.model

import android.ai.smartvisionaimlkitplayground.navigation.Route
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class FeatureCategory(val label: String) {
    ALL("All"),
    VISION("Vision"),
    NATURAL_LANGUAGE("NLP"),
    DOCUMENT_AND_INK("Doc & Ink")
}

/**
 * Domain/UI model describing an ML Kit feature card on the Home Dashboard.
 */
data class FeatureItem(
    val id: String,
    val phase: Int,
    val title: String,
    val description: String,
    val category: FeatureCategory,
    val inputBadge: String,
    val apiCoordinate: String,
    val icon: ImageVector,
    val accentColor: Color,
    val route: Route
)
