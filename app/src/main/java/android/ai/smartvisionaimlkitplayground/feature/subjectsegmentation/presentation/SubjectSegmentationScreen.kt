package android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.presentation

import android.Manifest
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.camera.CameraPreviewComposable
import android.ai.smartvisionaimlkitplayground.core.camera.rememberGalleryBitmapPicker
import android.ai.smartvisionaimlkitplayground.core.permissions.PermissionGate
import android.ai.smartvisionaimlkitplayground.core.ui.ErrorDisplay
import android.ai.smartvisionaimlkitplayground.core.ui.LoadingIndicator
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectSegmentationScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SubjectSegmentationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val galleryPicker = rememberGalleryBitmapPicker(
        onBitmapLoaded = { bitmap ->
            viewModel.sendIntent(SubjectSegmentationIntent.AnalyzeBitmap(bitmap))
        }
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Subject Segmentation") },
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
                SubjectInputMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = SubjectInputMode.entries.size
                        ),
                        onClick = { viewModel.sendIntent(SubjectSegmentationIntent.SelectInputMode(mode)) },
                        selected = uiState.inputMode == mode
                    ) {
                        Text(text = mode.label)
                    }
                }
            }

            when (uiState.inputMode) {
                SubjectInputMode.GALLERY -> {
                    GallerySubjectContent(
                        uiState = uiState,
                        onPickImage = { galleryPicker.launch() },
                        onSelectSubject = { viewModel.sendIntent(SubjectSegmentationIntent.SelectSubjectIndex(it)) },
                        modifier = Modifier.weight(1f)
                    )
                }

                SubjectInputMode.CAMERA_CAPTURE -> {
                    CaptureSubjectContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CaptureSubjectContent(
    uiState: SubjectSegmentationUiState,
    viewModel: SubjectSegmentationViewModel,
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
                enableImageCapture = true,
                modifier = Modifier.fillMaxSize()
            )

            FilledTonalIconButton(
                onClick = { viewModel.sendIntent(SubjectSegmentationIntent.ToggleLensFacing) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .clip(CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Cameraswitch,
                    contentDescription = "Switch camera"
                )
            }

            Button(
                onClick = { viewModel.sendIntent(SubjectSegmentationIntent.CapturePhotoAndSegment) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(text = "Capture & Segment Subjects")
            }
        }
    }
}

@Composable
private fun GallerySubjectContent(
    uiState: SubjectSegmentationUiState,
    onPickImage: () -> Unit,
    onSelectSubject: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
            Text(text = if (uiState.selectedBitmap == null) "Select Photo to Segment" else "Choose Another Photo")
        }

        when (val result = uiState.result) {
            is MlKitResult.Idle -> {
                Text(
                    text = "Pick or capture a photo with people, pets, or products to isolate multiple foreground subjects from the background.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            is MlKitResult.Loading -> {
                LoadingIndicator(
                    message = "Segmenting foreground subjects...",
                    modifier = Modifier.height(160.dp)
                )
            }

            is MlKitResult.Error -> {
                uiState.selectedBitmap?.let { bitmap ->
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Original photo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
                ErrorDisplay(
                    message = result.message,
                    onRetry = onPickImage,
                    modifier = Modifier.height(180.dp)
                )
            }

            is MlKitResult.Success -> {
                val data = result.data
                val displayCutout = if (uiState.selectedSubjectIndex != null) {
                    data.subjects.getOrNull(uiState.selectedSubjectIndex)?.cutoutBitmap
                        ?: data.foregroundCutout
                } else {
                    data.foregroundCutout
                }

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (uiState.selectedSubjectIndex != null) {
                                "Isolated Subject #${uiState.selectedSubjectIndex + 1}"
                            } else {
                                "Combined Foreground (${data.subjectCount} subject(s))"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 180.dp, max = 280.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1F2937)),
                            contentAlignment = Alignment.Center
                        ) {
                            val bmp = displayCutout ?: uiState.selectedBitmap
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Segmented cutout",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                if (data.subjects.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(0.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = uiState.selectedSubjectIndex == null,
                                onClick = { onSelectSubject(null) },
                                label = { Text(text = "All (${data.subjectCount})") }
                            )
                        }
                        items(data.subjects, key = { it.index }) { subject ->
                            FilterChip(
                                selected = uiState.selectedSubjectIndex == subject.index,
                                onClick = { onSelectSubject(subject.index) },
                                label = { Text(text = "Subject #${subject.index + 1}") }
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(data.subjects, key = { it.index }) { subject ->
                            val isSelected = uiState.selectedSubjectIndex == subject.index
                            ElevatedCard(
                                onClick = { onSelectSubject(subject.index) },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.elevatedCardColors(
                                    containerColor = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                ),
                                modifier = Modifier.width(120.dp)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    subject.cutoutBitmap?.let { cutout ->
                                        Image(
                                            bitmap = cutout.asImageBitmap(),
                                            contentDescription = "Subject ${subject.index + 1}",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(90.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFF1F2937))
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Subject #${subject.index + 1}",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    Text(
                                        text = "${subject.width}×${subject.height}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
