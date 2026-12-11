package android.ai.smartvisionaimlkitplayground.feature.objectdetection.presentation

import android.Manifest
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.getOrNull
import android.ai.smartvisionaimlkitplayground.core.camera.CameraPreviewComposable
import android.ai.smartvisionaimlkitplayground.core.camera.ImageAnalyzerCallback
import android.ai.smartvisionaimlkitplayground.core.camera.rememberGalleryBitmapPicker
import android.ai.smartvisionaimlkitplayground.core.permissions.PermissionGate
import android.ai.smartvisionaimlkitplayground.core.ui.AnalysisItem
import android.ai.smartvisionaimlkitplayground.core.ui.AnalysisResultCard
import android.ai.smartvisionaimlkitplayground.core.ui.ErrorDisplay
import android.ai.smartvisionaimlkitplayground.core.ui.LoadingIndicator
import android.ai.smartvisionaimlkitplayground.core.ui.OverlayBox
import android.ai.smartvisionaimlkitplayground.core.ui.ResultOverlay
import android.ai.smartvisionaimlkitplayground.ui.theme.OverlayAmber
import android.ai.smartvisionaimlkitplayground.ui.theme.OverlayCyan
import android.ai.smartvisionaimlkitplayground.ui.theme.OverlayGreen
import android.ai.smartvisionaimlkitplayground.ui.theme.OverlayMagenta
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Category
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObjectDetectionScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ObjectDetectionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isFlashEnabled by viewModel.cameraXManager.isFlashEnabled.collectAsStateWithLifecycle()
    val hasFlashUnit by viewModel.cameraXManager.hasFlashUnit.collectAsStateWithLifecycle()

    val galleryPicker = rememberGalleryBitmapPicker(
        onBitmapLoaded = { bitmap ->
            viewModel.sendIntent(ObjectDetectionIntent.AnalyzeBitmap(bitmap))
        }
    )

    val analyzerCallback = remember(viewModel) {
        ImageAnalyzerCallback { inputImage, frameInfo, onComplete ->
            viewModel.sendIntent(
                ObjectDetectionIntent.AnalyzeLiveFrame(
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
                title = { Text(text = "Object Detection & Tracking") },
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
                ObjectInputMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = ObjectInputMode.entries.size
                        ),
                        onClick = { viewModel.sendIntent(ObjectDetectionIntent.SelectInputMode(mode)) },
                        selected = uiState.inputMode == mode
                    ) {
                        Text(text = mode.label)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.enableMultipleObjects,
                    onClick = { viewModel.sendIntent(ObjectDetectionIntent.ToggleMultipleObjects) },
                    label = { Text(text = if (uiState.enableMultipleObjects) "Multi-Object (Max 5)" else "Single Object") }
                )
                FilterChip(
                    selected = uiState.enableClassification,
                    onClick = { viewModel.sendIntent(ObjectDetectionIntent.ToggleClassification) },
                    label = { Text(text = "Classification") }
                )
            }

            when (uiState.inputMode) {
                ObjectInputMode.LIVE_CAMERA -> {
                    LiveObjectCameraContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        analyzerCallback = analyzerCallback,
                        isFlashEnabled = isFlashEnabled,
                        hasFlashUnit = hasFlashUnit,
                        modifier = Modifier.weight(1f)
                    )
                }

                ObjectInputMode.GALLERY -> {
                    GalleryObjectContent(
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
private fun LiveObjectCameraContent(
    uiState: ObjectDetectionUiState,
    viewModel: ObjectDetectionViewModel,
    analyzerCallback: ImageAnalyzerCallback,
    isFlashEnabled: Boolean,
    hasFlashUnit: Boolean,
    modifier: Modifier = Modifier
) {
    val boxColors = remember { listOf(OverlayAmber, OverlayCyan, OverlayGreen, OverlayMagenta) }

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

            val objects = uiState.result.getOrNull()?.objects.orEmpty()
            val boxes = remember(objects) {
                objects.mapIndexed { index, obj ->
                    val idPrefix = obj.trackingId?.let { "#$it" } ?: "Obj ${index + 1}"
                    val topLabel = obj.labels.firstOrNull()?.let {
                        "${it.text} (${(it.confidence * 100).roundToInt()}%)"
                    } ?: "Unclassified"
                    OverlayBox(
                        boundingBox = obj.boundingBox,
                        label = "$idPrefix • $topLabel",
                        color = boxColors[(obj.trackingId ?: index).mod(boxColors.size)]
                    )
                }
            }

            ResultOverlay(
                frameInfo = uiState.frameInfo,
                boxes = boxes,
                modifier = Modifier.fillMaxSize()
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (hasFlashUnit) {
                    FilledTonalIconButton(
                        onClick = { viewModel.sendIntent(ObjectDetectionIntent.ToggleFlash) },
                        modifier = Modifier.clip(CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isFlashEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = "Toggle flash"
                        )
                    }
                }
                FilledTonalIconButton(
                    onClick = { viewModel.sendIntent(ObjectDetectionIntent.ToggleLensFacing) },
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
                if (objects.isNotEmpty()) {
                    val items = objects.mapIndexed { index, obj ->
                        val top = obj.labels.firstOrNull()
                        AnalysisItem(
                            title = obj.trackingId?.let { "Tracked Object #$it" } ?: "Object ${index + 1}",
                            subtitle = top?.text ?: "Classification disabled or unknown",
                            confidence = top?.confidence
                        )
                    }
                    AnalysisResultCard(
                        header = "Tracked Objects (${objects.size})",
                        items = items
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Category,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Point camera at objects to detect and track in real time...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GalleryObjectContent(
    uiState: ObjectDetectionUiState,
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
            Text(text = if (uiState.selectedBitmap == null) "Select Image for Object Detection" else "Choose Another Image")
        }

        uiState.selectedBitmap?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Selected image for object detection",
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
                    text = "Pick an image to detect bounding boxes and coarse categories (Fashion, Food, Home Goods, Places, Plants).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            is MlKitResult.Loading -> {
                LoadingIndicator(
                    message = "Detecting objects...",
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
                val objects = result.data.objects
                if (objects.isEmpty()) {
                    Text(
                        text = "No prominent objects detected in this image.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    objects.forEachIndexed { index, obj ->
                        val labelItems = if (obj.labels.isNotEmpty()) {
                            obj.labels.map { label ->
                                AnalysisItem(
                                    title = label.text,
                                    subtitle = "Index #${label.index}",
                                    confidence = label.confidence
                                )
                            }
                        } else {
                            listOf(
                                AnalysisItem(
                                    title = "Bounding Box",
                                    subtitle = obj.boundingBox.toShortString()
                                )
                            )
                        }
                        AnalysisResultCard(
                            header = "Object ${index + 1} (${obj.boundingBox.width()}×${obj.boundingBox.height()} px)",
                            items = labelItems
                        )
                    }
                }
            }
        }
    }
}
