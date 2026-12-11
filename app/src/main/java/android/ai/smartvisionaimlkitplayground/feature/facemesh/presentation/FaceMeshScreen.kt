package android.ai.smartvisionaimlkitplayground.feature.facemesh.presentation

import android.Manifest
import android.ai.smartvisionaimlkitplayground.core.base.getOrNull
import android.ai.smartvisionaimlkitplayground.core.camera.CameraPreviewComposable
import android.ai.smartvisionaimlkitplayground.core.camera.ImageAnalyzerCallback
import android.ai.smartvisionaimlkitplayground.core.permissions.PermissionGate
import android.ai.smartvisionaimlkitplayground.core.ui.OverlayBox
import android.ai.smartvisionaimlkitplayground.core.ui.ResultOverlay
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.FaceMeshUseCaseMode
import android.ai.smartvisionaimlkitplayground.ui.theme.OverlayAmber
import android.ai.smartvisionaimlkitplayground.ui.theme.OverlayCyan
import android.ai.smartvisionaimlkitplayground.ui.theme.OverlayGreen
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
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
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaceMeshScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FaceMeshViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isFlashEnabled by viewModel.cameraXManager.isFlashEnabled.collectAsStateWithLifecycle()
    val hasFlashUnit by viewModel.cameraXManager.hasFlashUnit.collectAsStateWithLifecycle()

    val analyzerCallback = remember(viewModel) {
        ImageAnalyzerCallback { inputImage, frameInfo, onComplete ->
            viewModel.sendIntent(
                FaceMeshIntent.AnalyzeLiveFrame(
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
                title = { Text(text = "Face Mesh (468 3D Pts)") },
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
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(FaceMeshUseCaseMode.entries) { mode ->
                    FilterChip(
                        selected = uiState.mode == mode,
                        onClick = { viewModel.sendIntent(FaceMeshIntent.SelectMode(mode)) },
                        label = { Text(text = mode.displayName) }
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.showTriangles,
                        onClick = { viewModel.sendIntent(FaceMeshIntent.ToggleTriangles) },
                        label = { Text(text = "Triangles") }
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.showPoints,
                        onClick = { viewModel.sendIntent(FaceMeshIntent.TogglePoints) },
                        label = { Text(text = "Vertices") }
                    )
                }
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

                    val meshes = uiState.result.getOrNull()?.meshes.orEmpty()
                    val boxes = remember(meshes) {
                        meshes.mapIndexed { index, mesh ->
                            OverlayBox(
                                boundingBox = mesh.boundingBox,
                                label = "Mesh #${index + 1} (${mesh.points.size} pts)",
                                color = OverlayCyan
                            )
                        }
                    }

                    ResultOverlay(
                        frameInfo = uiState.frameInfo,
                        boxes = boxes,
                        customDraw = { mapper ->
                            meshes.forEach { mesh ->
                                val pointsByIndex = mesh.points.associateBy { it.index }
                                val mappedOffsets = mesh.points.map { mapper.mapPoint(it.x, it.y) }

                                if (uiState.showTriangles && mesh.triangles.isNotEmpty()) {
                                    val triangleColor = OverlayGreen.copy(alpha = 0.45f)
                                    val strokePx = 0.9.dp.toPx()
                                    mesh.triangles.forEach { tri ->
                                        val p1 = pointsByIndex[tri.index1]
                                        val p2 = pointsByIndex[tri.index2]
                                        val p3 = pointsByIndex[tri.index3]
                                        if (p1 != null && p2 != null && p3 != null) {
                                            val o1 = mapper.mapPoint(p1.x, p1.y)
                                            val o2 = mapper.mapPoint(p2.x, p2.y)
                                            val o3 = mapper.mapPoint(p3.x, p3.y)
                                            drawLine(triangleColor, o1, o2, strokeWidth = strokePx)
                                            drawLine(triangleColor, o2, o3, strokeWidth = strokePx)
                                            drawLine(triangleColor, o3, o1, strokeWidth = strokePx)
                                        }
                                    }
                                }

                                if (uiState.showPoints && mappedOffsets.isNotEmpty()) {
                                    drawPoints(
                                        points = mappedOffsets,
                                        pointMode = PointMode.Points,
                                        color = OverlayAmber,
                                        strokeWidth = 3.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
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
                                onClick = { viewModel.sendIntent(FaceMeshIntent.ToggleFlash) },
                                modifier = Modifier.clip(CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (isFlashEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                    contentDescription = "Toggle flash"
                                )
                            }
                        }
                        FilledTonalIconButton(
                            onClick = { viewModel.sendIntent(FaceMeshIntent.ToggleLensFacing) },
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
                        val firstMesh = meshes.firstOrNull()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${meshes.size} Face Mesh(es)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = uiState.mode.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = firstMesh?.let { "${it.points.size} pts • ${it.triangles.size} tris" } ?: "--",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
