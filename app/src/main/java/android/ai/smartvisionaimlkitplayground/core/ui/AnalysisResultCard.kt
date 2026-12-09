package android.ai.smartvisionaimlkitplayground.core.ui

import android.ai.smartvisionaimlkitplayground.ui.theme.ConfidenceHigh
import android.ai.smartvisionaimlkitplayground.ui.theme.ConfidenceLow
import android.ai.smartvisionaimlkitplayground.ui.theme.ConfidenceMedium
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Represents a single scored ML Kit prediction item (e.g., Image Label, Language ID, Entity).
 */
data class AnalysisItem(
    val title: String,
    val subtitle: String? = null,
    val confidence: Float? = null
)

/**
 * Reusable card to display structured ML Kit analysis results with optional
 * animated confidence progress bars.
 */
@Composable
fun AnalysisResultCard(
    header: String,
    items: List<AnalysisItem>,
    modifier: Modifier = Modifier,
    emptyMessage: String = "No results detected."
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = header,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (items.isEmpty()) {
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items.forEach { item ->
                        AnalysisResultRow(item = item)
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalysisResultRow(item: AnalysisItem) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!item.subtitle.isNullOrBlank()) {
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (item.confidence != null) {
                val clamped = item.confidence.coerceIn(0f, 1f)
                val percentage = (clamped * 100).roundToInt()
                Text(
                    text = "$percentage%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = confidenceColor(clamped)
                )
            }
        }

        if (item.confidence != null) {
            val clamped = item.confidence.coerceIn(0f, 1f)
            val animatedProgress by animateFloatAsState(
                targetValue = clamped,
                label = "confidence_progress"
            )
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = confidenceColor(clamped),
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

private fun confidenceColor(confidence: Float): Color {
    return when {
        confidence >= 0.75f -> ConfidenceHigh
        confidence >= 0.45f -> ConfidenceMedium
        else -> ConfidenceLow
    }
}
