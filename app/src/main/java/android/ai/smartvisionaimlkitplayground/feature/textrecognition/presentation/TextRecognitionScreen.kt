package android.ai.smartvisionaimlkitplayground.feature.textrecognition.presentation

import android.Manifest
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.getOrNull
import android.ai.smartvisionaimlkitplayground.core.camera.CameraPreviewComposable
import android.ai.smartvisionaimlkitplayground.core.camera.ImageAnalyzerCallback
import android.ai.smartvisionaimlkitplayground.core.camera.rememberGalleryBitmapPicker
import android.ai.smartvisionaimlkitplayground.core.permissions.PermissionGate
import android.ai.smartvisionaimlkitplayground.core.ui.ErrorDisplay
import android.ai.smartvisionaimlkitplayground.core.ui.LoadingIndicator
import android.ai.smartvisionaimlkitplayground.core.ui.OverlayBox
import android.ai.smartvisionaimlkitplayground.core.ui.ResultOverlay
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.RecognizedTextResult
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.TextScript
import android.ai.smartvisionaimlkitplayground.ui.theme.OverlayCyan
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextRecognitionScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TextRecognitionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isFlashEnabled by viewModel.cameraXManager.isFlashEnabled.collectAsStateWithLifecycle()
    val hasFlashUnit by viewModel.cameraXManager.hasFlashUnit.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val galleryPicker = rememberGalleryBitmapPicker(
        onBitmapLoaded = { bitmap ->
            viewModel.sendIntent(TextRecognitionIntent.AnalyzeBitmap(bitmap))
        },
        onError = { message ->
            // Handled via snackbar if needed
        }
    )

    val analyzerCallback = remember(viewModel) {
        ImageAnalyzerCallback { inputImage, frameInfo, onComplete ->
            viewModel.sendIntent(
                TextRecognitionIntent.AnalyzeLiveFrame(
                    inputImage = inputImage,
                    frameInfo = frameInfo,
                    onComplete = onComplete
                )
            )
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is TextRecognitionEffect.CopyToClipboard -> {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Recognized Text", effect.text))
                    snackbarHostState.showSnackbar("Copied ${effect.text.length} characters to clipboard")
                }

                is TextRecognitionEffect.ShowMessage -> {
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
                title = { Text(text = "Text Recognition (OCR)") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    if (uiState.inputMode == TextInputMode.LIVE_CAMERA) {
                        IconButton(
                            onClick = { viewModel.sendIntent(TextRecognitionIntent.ToggleBoundingBoxes) }
                        ) {
                            Icon(
                                imageVector = if (uiState.showBoundingBoxes) {
                                    Icons.Default.Visibility
                                } else {
                                    Icons.Default.VisibilityOff
                                },
                                contentDescription = "Toggle bounding boxes"
                            )
                        }
                    }
                    IconButton(
                        onClick = { viewModel.sendIntent(TextRecognitionIntent.CopyRecognizedText) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy text"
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
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                TextInputMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = TextInputMode.entries.size
                        ),
                        onClick = { viewModel.sendIntent(TextRecognitionIntent.SelectInputMode(mode)) },
                        selected = uiState.inputMode == mode
                    ) {
                        Text(text = mode.label)
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(TextScript.entries) { script ->
                    FilterChip(
                        selected = uiState.selectedScript == script,
                        onClick = { viewModel.sendIntent(TextRecognitionIntent.SelectScript(script)) },
                        label = { Text(text = script.displayName) }
                    )
                }
            }

            when (uiState.inputMode) {
                TextInputMode.LIVE_CAMERA -> {
                    LiveCameraOcrContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        analyzerCallback = analyzerCallback,
                        isFlashEnabled = isFlashEnabled,
                        hasFlashUnit = hasFlashUnit,
                        modifier = Modifier.weight(1f)
                    )
                }

                TextInputMode.GALLERY -> {
                    GalleryOcrContent(
                        uiState = uiState,
                        onPickImage = { galleryPicker.launch() },
                        onCopyText = { viewModel.sendIntent(TextRecognitionIntent.CopyRecognizedText) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveCameraOcrContent(
    uiState: TextRecognitionUiState,
    viewModel: TextRecognitionViewModel,
    analyzerCallback: ImageAnalyzerCallback,
    isFlashEnabled: Boolean,
    hasFlashUnit: Boolean,
    modifier: Modifier = Modifier
) {
    PermissionGate(
        permission = Manifest.permission.CAMERA,
        modifier = modifier
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            CameraPreviewComposable(
                cameraXManager = viewModel.cameraXManager,
                lensFacing = uiState.lensFacing,
                enableImageCapture = false,
                analyzerCallback = analyzerCallback,
                modifier = Modifier.fillMaxSize()
            )

            if (uiState.showBoundingBoxes) {
                val boxes = remember(uiState.result) {
                    uiState.result.getOrNull()?.blocks.orEmpty().mapNotNull { block ->
                        block.boundingBox?.let { rect ->
                            OverlayBox(
                                boundingBox = rect,
                                label = block.text.lineSequence().firstOrNull(),
                                color = OverlayCyan
                            )
                        }
                    }
                }
                ResultOverlay(
                    frameInfo = uiState.frameInfo,
                    boxes = boxes,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (hasFlashUnit) {
                    FilledTonalIconButton(
                        onClick = { viewModel.sendIntent(TextRecognitionIntent.ToggleFlash) },
                        modifier = Modifier.clip(CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isFlashEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = "Toggle flash"
                        )
                    }
                }

                FilledTonalIconButton(
                    onClick = { viewModel.sendIntent(TextRecognitionIntent.ToggleLensFacing) },
                    modifier = Modifier.clip(CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Cameraswitch,
                        contentDescription = "Switch camera"
                    )
                }
            }

            val recognizedText = uiState.result.getOrNull()?.fullText.orEmpty()
            ElevatedCard(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                )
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
                        Text(
                            text = "Recognized Text (${uiState.selectedScript.displayName})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val blockCount = uiState.result.getOrNull()?.blocks?.size ?: 0
                        Text(
                            text = "$blockCount blocks",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp, max = 120.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = recognizedText.ifBlank { "Point camera at text to recognize..." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (recognizedText.isBlank()) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GalleryOcrContent(
    uiState: TextRecognitionUiState,
    onPickImage: () -> Unit,
    onCopyText: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Button(
            onClick = onPickImage,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.PhotoLibrary,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(text = if (uiState.selectedBitmap == null) "Select Image from Gallery" else "Choose Another Image")
        }

        uiState.selectedBitmap?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Selected image for OCR",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 260.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.08f))
            )
        }

        when (val result = uiState.result) {
            is MlKitResult.Idle -> {
                Text(
                    text = "Pick an image to extract text using ML Kit ${uiState.selectedScript.displayName} OCR.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            is MlKitResult.Loading -> {
                LoadingIndicator(
                    message = "Extracting ${uiState.selectedScript.displayName} text...",
                    modifier = Modifier.height(160.dp)
                )
            }

            is MlKitResult.Error -> {
                ErrorDisplay(
                    message = result.message,
                    onRetry = onPickImage,
                    modifier = Modifier.height(200.dp)
                )
            }

            is MlKitResult.Success -> {
                GalleryTextResultCard(
                    result = result.data,
                    onCopyText = onCopyText
                )
            }
        }
    }
}

@Composable
private fun GalleryTextResultCard(
    result: RecognizedTextResult,
    onCopyText: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Extracted Text (${result.blocks.size} blocks)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onCopyText) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy extracted text"
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = result.fullText.ifBlank { "No text detected in this image." },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
