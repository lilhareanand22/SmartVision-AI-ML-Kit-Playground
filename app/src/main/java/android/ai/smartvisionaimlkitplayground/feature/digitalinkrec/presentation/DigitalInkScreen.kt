package android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.ui.ErrorDisplay
import android.ai.smartvisionaimlkitplayground.core.ui.LoadingIndicator
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkPoint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalInkScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DigitalInkViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is DigitalInkEffect.CopyToClipboard -> {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Digital Ink", effect.text))
                    snackbarHostState.showSnackbar("Copied \"${effect.text}\"")
                }

                is DigitalInkEffect.ShowMessage -> {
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
                title = { Text(text = "Digital Ink Recognition") },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LazyRow(
                contentPadding = PaddingValues(0.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.languages, key = { it.languageTag }) { lang ->
                    FilterChip(
                        selected = uiState.selectedLanguageTag == lang.languageTag,
                        onClick = { viewModel.sendIntent(DigitalInkIntent.SelectLanguage(lang.languageTag)) },
                        label = {
                            Text(
                                text = if (lang.isDownloaded) "${lang.displayName} ✓" else lang.displayName
                            )
                        }
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    val strokeColor = MaterialTheme.colorScheme.primary
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .onSizeChanged { size ->
                                viewModel.sendIntent(
                                    DigitalInkIntent.UpdateWritingArea(
                                        width = size.width.toFloat(),
                                        height = size.height.toFloat()
                                    )
                                )
                            }
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        viewModel.sendIntent(
                                            DigitalInkIntent.StartStroke(
                                                InkPoint(offset.x, offset.y, System.currentTimeMillis())
                                            )
                                        )
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        viewModel.sendIntent(
                                            DigitalInkIntent.ContinueStroke(
                                                InkPoint(
                                                    change.position.x,
                                                    change.position.y,
                                                    System.currentTimeMillis()
                                                )
                                            )
                                        )
                                    },
                                    onDragEnd = {
                                        viewModel.sendIntent(DigitalInkIntent.EndStroke)
                                    },
                                    onDragCancel = {
                                        viewModel.sendIntent(DigitalInkIntent.EndStroke)
                                    }
                                )
                            }
                    ) {
                        val allStrokes = uiState.strokes.map { it.points } +
                            if (uiState.activeStroke.isNotEmpty()) listOf(uiState.activeStroke) else emptyList()

                        allStrokes.forEach { points ->
                            if (points.isNotEmpty()) {
                                val path = Path().apply {
                                    moveTo(points.first().x, points.first().y)
                                    for (i in 1 until points.size) {
                                        lineTo(points[i].x, points[i].y)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = strokeColor,
                                    style = Stroke(
                                        width = 5.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }
                    }

                    if (uiState.strokes.isEmpty() && uiState.activeStroke.isEmpty()) {
                        Row(
                            modifier = Modifier.align(Alignment.Center),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Draw,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Write text, emojis, or draw shapes here...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.sendIntent(DigitalInkIntent.UndoStroke) },
                    enabled = uiState.strokes.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Undo,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(text = "Undo")
                }

                OutlinedButton(
                    onClick = { viewModel.sendIntent(DigitalInkIntent.ClearCanvas) },
                    enabled = uiState.strokes.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(text = "Clear")
                }

                Button(
                    onClick = { viewModel.sendIntent(DigitalInkIntent.RecognizeNow) },
                    enabled = uiState.strokes.isNotEmpty(),
                    modifier = Modifier.weight(1.3f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(text = "Recognize")
                }
            }

            when (val result = uiState.result) {
                is MlKitResult.Idle -> Unit
                is MlKitResult.Loading -> {
                    LoadingIndicator(
                        message = "Preparing ink model & recognizing...",
                        modifier = Modifier.height(120.dp)
                    )
                }

                is MlKitResult.Error -> {
                    ErrorDisplay(
                        message = result.message,
                        onRetry = { viewModel.sendIntent(DigitalInkIntent.RecognizeNow) },
                        modifier = Modifier.height(140.dp)
                    )
                }

                is MlKitResult.Success -> {
                    val candidates = result.data.candidates
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            val topText = candidates.firstOrNull()?.text.orEmpty()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = topText.ifBlank { "No match found" },
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (topText.isNotBlank()) {
                                    IconButton(
                                        onClick = { viewModel.sendIntent(DigitalInkIntent.CopyCandidate(topText)) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy result"
                                        )
                                    }
                                }
                            }

                            if (candidates.size > 1) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Alternatives (tap to copy)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(candidates.drop(1).take(6)) { candidate ->
                                        AssistChip(
                                            onClick = {
                                                viewModel.sendIntent(DigitalInkIntent.CopyCandidate(candidate.text))
                                            },
                                            label = { Text(text = candidate.text) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
