package android.ai.smartvisionaimlkitplayground.feature.languageid.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.ui.AnalysisItem
import android.ai.smartvisionaimlkitplayground.core.ui.AnalysisResultCard
import android.ai.smartvisionaimlkitplayground.core.ui.ErrorDisplay
import android.ai.smartvisionaimlkitplayground.core.ui.LoadingIndicator
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageIdScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LanguageIdViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Language Identification") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = uiState.inputText,
                onValueChange = { viewModel.sendIntent(LanguageIdIntent.UpdateInputText(it)) },
                label = { Text(text = "Enter text in any language") },
                placeholder = { Text(text = "Type or tap a sample phrase below...") },
                trailingIcon = {
                    if (uiState.inputText.isNotEmpty()) {
                        IconButton(onClick = { viewModel.sendIntent(LanguageIdIntent.ClearInput) }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Quick Samples",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 0.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.samples) { sample ->
                    AssistChip(
                        onClick = { viewModel.sendIntent(LanguageIdIntent.SelectSample(sample)) },
                        label = { Text(text = sample.label) }
                    )
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Minimum Confidence",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${(uiState.confidenceThreshold * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = uiState.confidenceThreshold,
                    onValueChange = { viewModel.sendIntent(LanguageIdIntent.UpdateConfidenceThreshold(it)) },
                    valueRange = 0.05f..0.95f
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !uiState.showAllCandidates,
                    onClick = {
                        if (uiState.showAllCandidates) {
                            viewModel.sendIntent(LanguageIdIntent.ToggleShowAllCandidates)
                        }
                    },
                    label = { Text(text = "Top Match Only") }
                )
                FilterChip(
                    selected = uiState.showAllCandidates,
                    onClick = {
                        if (!uiState.showAllCandidates) {
                            viewModel.sendIntent(LanguageIdIntent.ToggleShowAllCandidates)
                        }
                    },
                    label = { Text(text = "All Possible Languages") }
                )
            }

            when (val result = uiState.result) {
                is MlKitResult.Idle -> {
                    Text(
                        text = "Start typing or tap a sample to detect BCP-47 language codes offline across 100+ languages.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                is MlKitResult.Loading -> {
                    LoadingIndicator(
                        message = "Identifying language...",
                        modifier = Modifier.height(120.dp)
                    )
                }

                is MlKitResult.Error -> {
                    ErrorDisplay(
                        message = result.message,
                        modifier = Modifier.height(160.dp)
                    )
                }

                is MlKitResult.Success -> {
                    val languages = if (uiState.showAllCandidates) {
                        result.data.possibleLanguages
                    } else {
                        listOfNotNull(result.data.primaryLanguage)
                    }

                    val items = languages.map { lang ->
                        AnalysisItem(
                            title = lang.displayName,
                            subtitle = "BCP-47: ${lang.languageCode}",
                            confidence = lang.confidence
                        )
                    }

                    AnalysisResultCard(
                        header = if (uiState.showAllCandidates) {
                            "Possible Languages (${items.size})"
                        } else {
                            "Primary Language"
                        },
                        items = items,
                        emptyMessage = "Undetermined (\"und\") at >= ${(uiState.confidenceThreshold * 100).roundToInt()}% confidence."
                    )
                }
            }
        }
    }
}
