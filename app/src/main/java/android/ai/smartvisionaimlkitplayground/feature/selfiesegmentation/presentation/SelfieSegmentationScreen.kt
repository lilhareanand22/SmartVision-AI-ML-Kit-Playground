package android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.presentation

import android.Manifest
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.getOrNull
import android.ai.smartvisionaimlkitplayground.core.camera.CameraPreviewComposable
import android.ai.smartvisionaimlkitplayground.core.camera.ImageAnalyzerCallback
import android.ai.smartvisionaimlkitplayground.core.camera.rememberGalleryBitmapPicker
import android.ai.smartvisionaimlkitplayground.core.permissions.PermissionGate
import android.ai.smartvisionaimlkitplayground.core.ui.ErrorDisplay
import android.ai.smartvisionaimlkitplayground.core.ui.LoadingIndicator
import android.ai.smartvisionaimlkitplayground.core.ui.ResultOverlay
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationEffectMode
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
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelfieSegmentationScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SelfieSegmentationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isFlashEnabled by viewModel.cameraXManager.isFlashEnabled.collectAsStateWithLifecycle()
    val hasFlashUnit by viewModel.cameraXManager.hasFlashUnit.collectAsStateWithLifecycle()

    val galleryPicker = rememberGalleryBitmapPicker(
        onBitmapLoaded = { bitmap ->
            viewModel.sendIntent(SelfieSegmentationIntent.AnalyzeBitmap(bitmap))
        }
    )

    val analyzerCallback = remember(viewModel) {
        ImageAnalyzerCallback { inputImage, frameInfo, onComplete ->
            viewModel.sendIntent(
                SelfieSegmentationIntent.AnalyzeLiveFrame(
                    inputImage = inputImage,
                    frameInfo = frameInfo,
                    onComplete = onComplete
                )
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Selfie Segmentation") },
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
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                SelfieInputMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = SelfieInputMode.entries.size
                        ),
                        onClick = { viewModel.sendIntent(SelfieSegmentationIntent.SelectInputMode(mode)) },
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
                items(SegmentationEffectMode.entries) { effect ->
                    FilterChip(
                        selected = uiState.effectMode == effect,
                        onClick = { viewModel.sendIntent(SelfieSegmentationIntent.SelectEffectMode(effect)) },
                        label = { Text(text = effect.displayName) }
                    )
                }
            }

            when (uiState.inputMode) {
                SelfieInputMode.LIVE_CAMERA -> {
                    LiveSelfieSegmentationContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        analyzerCallback = analyzerCallback,
                        isFlashEnabled = isFlashEnabled,
                        hasFlashUnit = hasFlashUnit,
                        modifier = Modifier.weight(1f)
                    )
                }

                SelfieInputMode.GALLERY -> {
                    GallerySelfieSegmentationContent(
                        uiState = uiState,
                        onPickImage = { galleryPicker.launch() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveSelfieSegmentationContent(
    uiState: SelfieSegmentationUiState,
    viewModel: SelfieSegmentationViewModel,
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

            val maskResult = uiState.result.getOrNull()
            val frameInfo = uiState.frameInfo
            if (maskResult != null && frameInfo != null) {
                val imageBitmap = remember(maskResult) { maskResult.maskBitmap.asImageBitmap() }
                ResultOverlay(
                    frameInfo = frameInfo,
                    customDraw = { mapper ->
                        val topLeft = mapper.mapPoint(0f, 0f)
                        val bottomRight = mapper.mapPoint(
                            frameInfo.rotatedWidth.toFloat(),
                            frameInfo.rotatedHeight.toFloat()
                        )
                        val left = minOf(topLeft.x, bottomRight.x).roundToInt()
                        val top = minOf(topLeft.y, bottomRight.y).roundToInt()
                        val width = kotlin.math.abs(bottomRight.x - topLeft.x).roundToInt().coerceAtLeast(1)
                        val height = kotlin.math.abs(bottomRight.y - topLeft.y).roundToInt().coerceAtLeast(1)

                        if (frameInfo.isFrontCamera) {
                            withTransform({
                                scale(scaleX = -1f, scaleY = 1f, pivot = center)
                            }) {
                                drawImage(
                                    image = imageBitmap,
                                    dstOffset = IntOffset(left, top),
                                    dstSize = IntSize(width, height)
                                )
                            }
                        } else {
                            drawImage(
                                image = imageBitmap,
                                dstOffset = IntOffset(left, top),
                                dstSize = IntSize(width, height)
                            )
                        }
                    },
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
                        onClick = { viewModel.sendIntent(SelfieSegmentationIntent.ToggleFlash) },
                        modifier = Modifier.clip(CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isFlashEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = "Toggle flash"
                        )
                    }
                }
                FilledTonalIconButton(
                    onClick = { viewModel.sendIntent(SelfieSegmentationIntent.ToggleLensFacing) },
                    modifier = Modifier.clip(CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Cameraswitch,
                        contentDescription = "Switch camera"
                    )
                }
            }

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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = uiState.effectMode.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = maskResult?.let { "Mask ${it.maskWidth}×${it.maskHeight}" }
                                ?: "Initializing stream segmentation...",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = maskResult?.let { "${(it.foregroundRatio * 100).roundToInt()}% FG" } ?: "--",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun GallerySelfieSegmentationContent(
    uiState: SelfieSegmentationUiState,
    onPickImage: () -> Unit,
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
            Text(text = if (uiState.selectedBitmap == null) "Select Selfie / Portrait" else "Choose Another Image")
        }

        uiState.selectedBitmap?.let { bitmap ->
            val maskResult = uiState.result.getOrNull()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Selected portrait",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth()
                )
                if (maskResult != null) {
                    Image(
                        bitmap = maskResult.maskBitmap.asImageBitmap(),
                        contentDescription = "Segmentation mask overlay",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.matchParentSize()
                    )
                }
            }
        }

        when (val result = uiState.result) {
            is MlKitResult.Idle -> {
                Text(
                    text = "Pick a photo to segment the person from the background using Single-Image mode.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            is MlKitResult.Loading -> {
                LoadingIndicator(
                    message = "Generating segmentation mask...",
                    modifier = Modifier.height(140.dp)
                )
            }

            is MlKitResult.Error -> {
                ErrorDisplay(
                    message = result.message,
                    onRetry = onPickImage,
                    modifier = Modifier.height(180.dp)
                )
            }

            is MlKitResult.Success -> {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Segmentation Complete",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Mask size: ${result.data.maskWidth}×${result.data.maskHeight}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${(result.data.foregroundRatio * 100).roundToInt()}% Person",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
