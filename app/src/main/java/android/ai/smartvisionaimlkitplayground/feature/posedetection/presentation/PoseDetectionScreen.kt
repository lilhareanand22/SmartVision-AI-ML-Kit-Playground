package android.ai.smartvisionaimlkitplayground.feature.posedetection.presentation

import android.Manifest
import android.ai.smartvisionaimlkitplayground.core.base.getOrNull
import android.ai.smartvisionaimlkitplayground.core.camera.CameraPreviewComposable
import android.ai.smartvisionaimlkitplayground.core.camera.ImageAnalyzerCallback
import android.ai.smartvisionaimlkitplayground.core.permissions.PermissionGate
import android.ai.smartvisionaimlkitplayground.core.ui.OverlayPoint
import android.ai.smartvisionaimlkitplayground.core.ui.ResultOverlay
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model.PoseLandmarkData
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model.PoseModelMode
import android.ai.smartvisionaimlkitplayground.ui.theme.OverlayAmber
import android.ai.smartvisionaimlkitplayground.ui.theme.OverlayCyan
import android.ai.smartvisionaimlkitplayground.ui.theme.OverlayGreen
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.mlkit.vision.pose.PoseLandmark
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PoseDetectionScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PoseDetectionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isFlashEnabled by viewModel.cameraXManager.isFlashEnabled.collectAsStateWithLifecycle()
    val hasFlashUnit by viewModel.cameraXManager.hasFlashUnit.collectAsStateWithLifecycle()

    val analyzerCallback = remember(viewModel) {
        ImageAnalyzerCallback { inputImage, frameInfo, onComplete ->
            viewModel.sendIntent(
                PoseDetectionIntent.AnalyzeLiveFrame(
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
                title = { Text(text = "Pose Detection") },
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PoseModelMode.entries.forEach { mode ->
                    FilterChip(
                        selected = uiState.modelMode == mode,
                        onClick = { viewModel.sendIntent(PoseDetectionIntent.SelectModelMode(mode)) },
                        label = { Text(text = mode.displayName) }
                    )
                }
                FilterChip(
                    selected = uiState.showSkeleton,
                    onClick = { viewModel.sendIntent(PoseDetectionIntent.ToggleSkeleton) },
                    label = { Text(text = "Skeleton") }
                )
            }

            PermissionGate(
                permission = Manifest.permission.CAMERA,
                modifier = Modifier.weight(1f)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    CameraPreviewComposable(
                        cameraXManager = viewModel.cameraXManager,
                        lensFacing = uiState.lensFacing,
                        enableImageCapture = false,
                        analyzerCallback = analyzerCallback,
                        modifier = Modifier.fillMaxSize()
                    )

                    val landmarks = uiState.result.getOrNull()?.landmarks.orEmpty()
                    val jointPoints = remember(landmarks, uiState.showSkeleton) {
                        if (!uiState.showSkeleton) {
                            emptyList()
                        } else {
                            landmarks.values
                                .filter { it.inFrameLikelihood >= 0.5f }
                                .map { landmark ->
                                    OverlayPoint(
                                        x = landmark.x,
                                        y = landmark.y,
                                        color = OverlayAmber,
                                        radiusDp = 4f
                                    )
                                }
                        }
                    }

                    ResultOverlay(
                        frameInfo = uiState.frameInfo,
                        points = jointPoints,
                        customDraw = if (uiState.showSkeleton) {
                            { mapper ->
                                poseConnections.forEach { (startType, endType, color) ->
                                    val start = landmarks[startType]
                                    val end = landmarks[endType]
                                    if (start != null && end != null &&
                                        start.inFrameLikelihood >= 0.5f &&
                                        end.inFrameLikelihood >= 0.5f
                                    ) {
                                        drawLine(
                                            color = color,
                                            start = mapper.mapPoint(start.x, start.y),
                                            end = mapper.mapPoint(end.x, end.y),
                                            strokeWidth = 3.dp.toPx()
                                        )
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
                                onClick = { viewModel.sendIntent(PoseDetectionIntent.ToggleFlash) },
                                modifier = Modifier.clip(CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (isFlashEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                    contentDescription = "Toggle flash"
                                )
                            }
                        }
                        FilledTonalIconButton(
                            onClick = { viewModel.sendIntent(PoseDetectionIntent.ToggleLensFacing) },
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
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Squat Rep Counter",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TextButton(
                                    onClick = { viewModel.sendIntent(PoseDetectionIntent.ResetSquatCounter) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Reset"
                                    )
                                    Text(text = "Reset")
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                PoseStat(label = "Reps", value = "${uiState.squatCount}")
                                PoseStat(
                                    label = "State",
                                    value = if (uiState.isSquatting) "Squatting" else "Standing"
                                )
                                PoseStat(
                                    label = "Knee Angle",
                                    value = uiState.kneeAngleDegrees?.let { "${it.roundToInt()}°" } ?: "--"
                                )
                                val avgLikelihood = uiState.result.getOrNull()?.averageLikelihood ?: 0f
                                PoseStat(
                                    label = "Confidence",
                                    value = "${(avgLikelihood * 100).roundToInt()}%"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PoseStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

private data class BoneConnection(
    val start: Int,
    val end: Int,
    val color: Color
)

private val poseConnections = listOf(
    // Torso
    BoneConnection(PoseLandmark.LEFT_SHOULDER, PoseLandmark.RIGHT_SHOULDER, OverlayAmber),
    BoneConnection(PoseLandmark.LEFT_HIP, PoseLandmark.RIGHT_HIP, OverlayAmber),
    BoneConnection(PoseLandmark.LEFT_SHOULDER, PoseLandmark.LEFT_HIP, OverlayCyan),
    BoneConnection(PoseLandmark.RIGHT_SHOULDER, PoseLandmark.RIGHT_HIP, OverlayGreen),
    // Left Arm
    BoneConnection(PoseLandmark.LEFT_SHOULDER, PoseLandmark.LEFT_ELBOW, OverlayCyan),
    BoneConnection(PoseLandmark.LEFT_ELBOW, PoseLandmark.LEFT_WRIST, OverlayCyan),
    // Right Arm
    BoneConnection(PoseLandmark.RIGHT_SHOULDER, PoseLandmark.RIGHT_ELBOW, OverlayGreen),
    BoneConnection(PoseLandmark.RIGHT_ELBOW, PoseLandmark.RIGHT_WRIST, OverlayGreen),
    // Left Leg
    BoneConnection(PoseLandmark.LEFT_HIP, PoseLandmark.LEFT_KNEE, OverlayCyan),
    BoneConnection(PoseLandmark.LEFT_KNEE, PoseLandmark.LEFT_ANKLE, OverlayCyan),
    BoneConnection(PoseLandmark.LEFT_ANKLE, PoseLandmark.LEFT_HEEL, OverlayCyan),
    BoneConnection(PoseLandmark.LEFT_HEEL, PoseLandmark.LEFT_FOOT_INDEX, OverlayCyan),
    // Right Leg
    BoneConnection(PoseLandmark.RIGHT_HIP, PoseLandmark.RIGHT_KNEE, OverlayGreen),
    BoneConnection(PoseLandmark.RIGHT_KNEE, PoseLandmark.RIGHT_ANKLE, OverlayGreen),
    BoneConnection(PoseLandmark.RIGHT_ANKLE, PoseLandmark.RIGHT_HEEL, OverlayGreen),
    BoneConnection(PoseLandmark.RIGHT_HEEL, PoseLandmark.RIGHT_FOOT_INDEX, OverlayGreen)
)
