package android.ai.smartvisionaimlkitplayground.feature.facedetection.presentation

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
import android.ai.smartvisionaimlkitplayground.core.ui.OverlayPoint
import android.ai.smartvisionaimlkitplayground.core.ui.ResultOverlay
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.DetectedFace
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FacePerformanceMode
import android.ai.smartvisionaimlkitplayground.ui.theme.OverlayAmber
import android.ai.smartvisionaimlkitplayground.ui.theme.OverlayCyan
import android.ai.smartvisionaimlkitplayground.ui.theme.OverlayGreen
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
import androidx.compose.material.icons.filled.Face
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaceDetectionScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FaceDetectionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isFlashEnabled by viewModel.cameraXManager.isFlashEnabled.collectAsStateWithLifecycle()
    val hasFlashUnit by viewModel.cameraXManager.hasFlashUnit.collectAsStateWithLifecycle()

    val galleryPicker = rememberGalleryBitmapPicker(
        onBitmapLoaded = { bitmap ->
            viewModel.sendIntent(FaceDetectionIntent.AnalyzeBitmap(bitmap))
        }
    )

    val analyzerCallback = remember(viewModel) {
        ImageAnalyzerCallback { inputImage, frameInfo, onComplete ->
            viewModel.sendIntent(
                FaceDetectionIntent.AnalyzeLiveFrame(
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
                title = { Text(text = "Face Detection") },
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
                FaceInputMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = FaceInputMode.entries.size
                        ),
                        onClick = { viewModel.sendIntent(FaceDetectionIntent.SelectInputMode(mode)) },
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
                FacePerformanceMode.entries.forEach { mode ->
                    FilterChip(
                        selected = uiState.performanceMode == mode,
                        onClick = { viewModel.sendIntent(FaceDetectionIntent.SelectPerformanceMode(mode)) },
                        label = { Text(text = mode.displayName) }
                    )
                }

                if (uiState.inputMode == FaceInputMode.LIVE_CAMERA) {
                    FilterChip(
                        selected = uiState.showLandmarks,
                        onClick = { viewModel.sendIntent(FaceDetectionIntent.ToggleLandmarks) },
                        label = { Text(text = "Landmarks") }
                    )
                    FilterChip(
                        selected = uiState.showContours,
                        onClick = { viewModel.sendIntent(FaceDetectionIntent.ToggleContours) },
                        label = { Text(text = "Contours") }
                    )
                }
            }

            when (uiState.inputMode) {
                FaceInputMode.LIVE_CAMERA -> {
                    LiveFaceCameraContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        analyzerCallback = analyzerCallback,
                        isFlashEnabled = isFlashEnabled,
                        hasFlashUnit = hasFlashUnit,
                        modifier = Modifier.weight(1f)
                    )
                }

                FaceInputMode.GALLERY -> {
                    GalleryFaceContent(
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
private fun LiveFaceCameraContent(
    uiState: FaceDetectionUiState,
    viewModel: FaceDetectionViewModel,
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

            val faces = uiState.result.getOrNull()?.faces.orEmpty()
            val boxes = remember(faces) {
                faces.mapIndexed { index, face ->
                    val label = buildString {
                        append(face.trackingId?.let { "Face #$it" } ?: "Face ${index + 1}")
                        face.smilingProbability?.let {
                            append(" • ${(it * 100).roundToInt()}% smile")
                        }
                    }
                    OverlayBox(
                        boundingBox = face.boundingBox,
                        label = label,
                        color = OverlayCyan
                    )
                }
            }

            val landmarkPoints = remember(faces, uiState.showLandmarks) {
                if (!uiState.showLandmarks) {
                    emptyList()
                } else {
                    faces.flatMap { face ->
                        face.landmarks.map { landmark ->
                            OverlayPoint(
                                x = landmark.position.x,
                                y = landmark.position.y,
                                color = OverlayAmber,
                                radiusDp = 3.5f
                            )
                        }
                    }
                }
            }

            ResultOverlay(
                frameInfo = uiState.frameInfo,
                boxes = boxes,
                points = landmarkPoints,
                customDraw = if (uiState.showContours) {
                    { mapper ->
                        faces.forEach { face ->
                            face.contours.forEach { contour ->
                                if (contour.points.size >= 2) {
                                    val path = Path()
                                    contour.points.forEachIndexed { idx, pt ->
                                        val mapped = mapper.mapPoint(pt.x, pt.y)
                                        if (idx == 0) {
                                            path.moveTo(mapped.x, mapped.y)
                                        } else {
                                            path.lineTo(mapped.x, mapped.y)
                                        }
                                    }
                                    drawPath(
                                        path = path,
                                        color = OverlayGreen,
                                        style = Stroke(width = 1.5.dp.toPx())
                                    )
                                }
                            }
                        }
                    }
                } else {
                    null
                },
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
                        onClick = { viewModel.sendIntent(FaceDetectionIntent.ToggleFlash) },
                        modifier = Modifier.clip(CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isFlashEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = "Toggle flash"
                        )
                    }
                }
                FilledTonalIconButton(
                    onClick = { viewModel.sendIntent(FaceDetectionIntent.ToggleLensFacing) },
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
                val primaryFace = faces.firstOrNull()
                if (primaryFace != null) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${faces.size} Face(s) Detected",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Yaw ${primaryFace.headEulerAngleY.roundToInt()}° • Pitch ${primaryFace.headEulerAngleX.roundToInt()}°",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        FaceMetricsRow(face = primaryFace)
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Face,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Align face in camera view for landmarks & expressions...",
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
private fun FaceMetricsRow(face: DetectedFace) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        MetricBadge(label = "Smile", value = face.smilingProbability)
        MetricBadge(label = "Left Eye", value = face.leftEyeOpenProbability)
        MetricBadge(label = "Right Eye", value = face.rightEyeOpenProbability)
    }
}

@Composable
private fun MetricBadge(label: String, value: Float?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value?.let { "${(it * 100).roundToInt()}%" } ?: "N/A",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun GalleryFaceContent(
    uiState: FaceDetectionUiState,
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
            Text(text = if (uiState.selectedBitmap == null) "Select Portrait Image" else "Choose Another Image")
        }

        uiState.selectedBitmap?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Selected face image",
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
                    text = "Pick a photo to detect faces, landmarks, contours, and expression probabilities.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            is MlKitResult.Loading -> {
                LoadingIndicator(
                    message = "Detecting faces (${uiState.performanceMode.displayName})...",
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
                val faces = result.data.faces
                if (faces.isEmpty()) {
                    Text(
                        text = "No faces detected in this image.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    faces.forEachIndexed { index, face ->
                        val items = listOfNotNull(
                            face.smilingProbability?.let {
                                AnalysisItem(title = "Smiling Probability", confidence = it)
                            },
                            face.leftEyeOpenProbability?.let {
                                AnalysisItem(title = "Left Eye Open", confidence = it)
                            },
                            face.rightEyeOpenProbability?.let {
                                AnalysisItem(title = "Right Eye Open", confidence = it)
                            },
                            AnalysisItem(
                                title = "Head Pose",
                                subtitle = "Pitch ${face.headEulerAngleX.roundToInt()}° • Yaw ${face.headEulerAngleY.roundToInt()}° • Roll ${face.headEulerAngleZ.roundToInt()}°"
                            ),
                            AnalysisItem(
                                title = "Geometry",
                                subtitle = "${face.landmarks.size} landmarks • ${face.contours.sumOf { it.points.size }} contour points"
                            )
                        )
                        AnalysisResultCard(
                            header = "Face #${face.trackingId ?: (index + 1)}",
                            items = items
                        )
                    }
                }
            }
        }
    }
}
