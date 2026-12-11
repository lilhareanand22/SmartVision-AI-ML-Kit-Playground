package android.ai.smartvisionaimlkitplayground.feature.entityextraction.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.ui.ErrorDisplay
import android.ai.smartvisionaimlkitplayground.core.ui.LoadingIndicator
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.model.ExtractedEntityInfo
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.model.ExtractedEntityType
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntityExtractionScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntityExtractionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is EntityExtractionEffect.LaunchUri -> {
                    val launched = runCatching {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(effect.uriString)).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    }.isSuccess
                    if (!launched) {
                        snackbarHostState.showSnackbar("No app found to handle: ${effect.uriString}")
                    }
                }

                is EntityExtractionEffect.CopyToClipboard -> {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Entity", effect.text))
                    snackbarHostState.showSnackbar("Copied \"${effect.text}\"")
                }

                is EntityExtractionEffect.ShowMessage -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = "Entity Extraction") },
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
                onValueChange = { viewModel.sendIntent(EntityExtractionIntent.UpdateInputText(it)) },
                label = { Text(text = "Text to analyze") },
                placeholder = { Text(text = "Paste an email, itinerary, invoice, or address...") },
                trailingIcon = {
                    if (uiState.inputText.isNotEmpty()) {
                        IconButton(onClick = { viewModel.sendIntent(EntityExtractionIntent.ClearInput) }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            LazyRow(
                contentPadding = PaddingValues(0.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.samples) { sample ->
                    AssistChip(
                        onClick = { viewModel.sendIntent(EntityExtractionIntent.SelectSample(sample)) },
                        label = { Text(text = sample.label) }
                    )
                }
            }

            Button(
                onClick = { viewModel.sendIntent(EntityExtractionIntent.ExtractNow) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.FindInPage,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(text = "Extract Entities")
            }

            when (val result = uiState.result) {
                is MlKitResult.Idle -> {
                    Text(
                        text = "Tap Extract Entities (or pick a sample) to detect dates, phones, emails, URLs, addresses, flights, money, IBAN, ISBN, and tracking numbers.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                is MlKitResult.Loading -> {
                    LoadingIndicator(
                        message = "Preparing entity model & extracting...",
                        modifier = Modifier.height(140.dp)
                    )
                }

                is MlKitResult.Error -> {
                    ErrorDisplay(
                        message = result.message,
                        onRetry = { viewModel.sendIntent(EntityExtractionIntent.ExtractNow) },
                        modifier = Modifier.height(180.dp)
                    )
                }

                is MlKitResult.Success -> {
                    val allEntities = result.data.entities
                    HighlightedTextCard(
                        sourceText = result.data.sourceText,
                        entities = allEntities
                    )

                    val presentTypes = listOf(ExtractedEntityType.ALL) +
                        allEntities.map { it.type }.distinct()

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(presentTypes) { type ->
                            FilterChip(
                                selected = uiState.selectedFilter == type,
                                onClick = { viewModel.sendIntent(EntityExtractionIntent.SelectTypeFilter(type)) },
                                label = { Text(text = type.label) }
                            )
                        }
                    }

                    val filtered = if (uiState.selectedFilter == ExtractedEntityType.ALL) {
                        allEntities
                    } else {
                        allEntities.filter { it.type == uiState.selectedFilter }
                    }

                    if (filtered.isEmpty()) {
                        Text(
                            text = "No entities matched.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        filtered.forEach { entity ->
                            EntityResultCard(
                                entity = entity,
                                onActionClick = { uri ->
                                    viewModel.sendIntent(EntityExtractionIntent.OpenActionUri(uri))
                                },
                                onCopy = {
                                    viewModel.sendIntent(EntityExtractionIntent.CopyEntity(entity.annotatedText))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HighlightedTextCard(
    sourceText: String,
    entities: List<ExtractedEntityInfo>
) {
    val highlightBg = MaterialTheme.colorScheme.primaryContainer
    val highlightFg = MaterialTheme.colorScheme.onPrimaryContainer

    val annotated = remember(sourceText, entities, highlightBg, highlightFg) {
        buildAnnotatedString {
            append(sourceText)
            entities.forEach { entity ->
                val start = entity.start.coerceIn(0, sourceText.length)
                val end = entity.end.coerceIn(start, sourceText.length)
                if (start < end) {
                    addStyle(
                        style = SpanStyle(
                            background = highlightBg,
                            color = highlightFg,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = TextDecoration.Underline
                        ),
                        start = start,
                        end = end
                    )
                }
            }
        }
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Highlighted Entities (${entities.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = annotated,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun EntityResultCard(
    entity: ExtractedEntityInfo,
    onActionClick: (String) -> Unit,
    onCopy: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = entity.typeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy entity",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = entity.annotatedText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = entity.details,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            entity.actionUri?.let { uri ->
                Spacer(modifier = Modifier.height(6.dp))
                AssistChip(
                    onClick = { onActionClick(uri) },
                    label = { Text(text = "Open Action") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }
    }
}
