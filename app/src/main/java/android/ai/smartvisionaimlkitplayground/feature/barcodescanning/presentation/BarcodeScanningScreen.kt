package android.ai.smartvisionaimlkitplayground.feature.barcodescanning.presentation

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
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.BarcodeFormatFilter
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.BarcodeValueType
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.ScannedBarcode
import android.ai.smartvisionaimlkitplayground.ui.theme.OverlayGreen
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AssistChip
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarcodeScanningScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BarcodeScanningViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isFlashEnabled by viewModel.cameraXManager.isFlashEnabled.collectAsStateWithLifecycle()
    val hasFlashUnit by viewModel.cameraXManager.hasFlashUnit.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val galleryPicker = rememberGalleryBitmapPicker(
        onBitmapLoaded = { bitmap ->
            viewModel.sendIntent(BarcodeScanningIntent.AnalyzeBitmap(bitmap))
        }
    )

    val analyzerCallback = remember(viewModel) {
        ImageAnalyzerCallback { inputImage, frameInfo, onComplete ->
            viewModel.sendIntent(
                BarcodeScanningIntent.AnalyzeLiveFrame(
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
                is BarcodeScanningEffect.CopyToClipboard -> {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Barcode Value", effect.text))
                    snackbarHostState.showSnackbar("Copied to clipboard")
                }

                is BarcodeScanningEffect.LaunchUri -> {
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

                is BarcodeScanningEffect.ShowMessage -> {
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
                title = { Text(text = "Barcode Scanning") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    if (uiState.inputMode == BarcodeInputMode.LIVE_CAMERA) {
                        IconButton(
                            onClick = { viewModel.sendIntent(BarcodeScanningIntent.ToggleBoundingBoxes) }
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
                    if (uiState.scanHistory.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.sendIntent(BarcodeScanningIntent.ClearHistory) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Clear scan history"
                            )
                        }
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
                BarcodeInputMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = BarcodeInputMode.entries.size
                        ),
                        onClick = { viewModel.sendIntent(BarcodeScanningIntent.SelectInputMode(mode)) },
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
                items(BarcodeFormatFilter.entries) { format ->
                    FilterChip(
                        selected = uiState.selectedFormat == format,
                        onClick = { viewModel.sendIntent(BarcodeScanningIntent.SelectFormat(format)) },
                        label = { Text(text = format.displayName) }
                    )
                }
            }

            when (uiState.inputMode) {
                BarcodeInputMode.LIVE_CAMERA -> {
                    LiveBarcodeCameraContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        analyzerCallback = analyzerCallback,
                        isFlashEnabled = isFlashEnabled,
                        hasFlashUnit = hasFlashUnit,
                        modifier = Modifier.weight(1f)
                    )
                }

                BarcodeInputMode.GALLERY -> {
                    GalleryBarcodeContent(
                        uiState = uiState,
                        onPickImage = { galleryPicker.launch() },
                        onCopy = { viewModel.sendIntent(BarcodeScanningIntent.CopyRawValue(it)) },
                        onOpenUri = { viewModel.sendIntent(BarcodeScanningIntent.OpenActionUri(it)) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveBarcodeCameraContent(
    uiState: BarcodeScanningUiState,
    viewModel: BarcodeScanningViewModel,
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
                    uiState.result.getOrNull()?.barcodes.orEmpty().mapNotNull { barcode ->
                        barcode.boundingBox?.let { rect ->
                            OverlayBox(
                                boundingBox = rect,
                                label = "${barcode.formatName}: ${barcode.displayValue.take(24)}",
                                color = OverlayGreen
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
                        onClick = { viewModel.sendIntent(BarcodeScanningIntent.ToggleFlash) },
                        modifier = Modifier.clip(CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isFlashEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = "Toggle flash"
                        )
                    }
                }
                FilledTonalIconButton(
                    onClick = { viewModel.sendIntent(BarcodeScanningIntent.ToggleLensFacing) },
                    modifier = Modifier.clip(CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Cameraswitch,
                        contentDescription = "Switch camera"
                    )
                }
            }

            val latestBarcode = uiState.result.getOrNull()?.barcodes?.firstOrNull()
                ?: uiState.scanHistory.firstOrNull()

            ElevatedCard(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                )
            ) {
                if (latestBarcode != null) {
                    BarcodeItemContent(
                        barcode = latestBarcode,
                        onCopy = { viewModel.sendIntent(BarcodeScanningIntent.CopyRawValue(it)) },
                        onOpenUri = { viewModel.sendIntent(BarcodeScanningIntent.OpenActionUri(it)) },
                        modifier = Modifier.padding(14.dp)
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
                            imageVector = Icons.Default.QrCode2,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Point camera at any 1D/2D barcode or QR code...",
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
private fun GalleryBarcodeContent(
    uiState: BarcodeScanningUiState,
    onPickImage: () -> Unit,
    onCopy: (String) -> Unit,
    onOpenUri: (String) -> Unit,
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
            Text(text = if (uiState.selectedBitmap == null) "Select Barcode Image" else "Choose Another Image")
        }

        uiState.selectedBitmap?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Selected barcode image",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 240.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.08f))
            )
        }

        when (val result = uiState.result) {
            is MlKitResult.Idle -> {
                Text(
                    text = "Pick an image containing QR codes or product barcodes to decode structured payloads.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            is MlKitResult.Loading -> {
                LoadingIndicator(
                    message = "Scanning barcodes...",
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
                if (result.data.barcodes.isEmpty()) {
                    Text(
                        text = "No barcodes found for filter: ${uiState.selectedFormat.displayName}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    result.data.barcodes.forEach { barcode ->
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            BarcodeItemContent(
                                barcode = barcode,
                                onCopy = onCopy,
                                onOpenUri = onOpenUri,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        }

        if (uiState.scanHistory.isNotEmpty()) {
            Text(
                text = "Recent Scans (${uiState.scanHistory.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            uiState.scanHistory.take(5).forEach { item ->
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    BarcodeItemContent(
                        barcode = item,
                        onCopy = onCopy,
                        onOpenUri = onOpenUri,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BarcodeItemContent(
    barcode: ScannedBarcode,
    onCopy: (String) -> Unit,
    onOpenUri: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = barcode.formatName,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            IconButton(
                onClick = { onCopy(barcode.rawValue) },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy value",
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = barcode.displayValue.ifBlank { barcode.rawValue },
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(6.dp))

        BarcodeStructuredActions(
            valueType = barcode.valueType,
            onCopy = onCopy,
            onOpenUri = onOpenUri
        )
    }
}

@Composable
private fun BarcodeStructuredActions(
    valueType: BarcodeValueType,
    onCopy: (String) -> Unit,
    onOpenUri: (String) -> Unit
) {
    when (valueType) {
        is BarcodeValueType.Url -> {
            AssistChip(
                onClick = { onOpenUri(valueType.url) },
                label = { Text(text = valueType.title?.takeIf { it.isNotBlank() } ?: "Open URL") },
                leadingIcon = {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            )
        }

        is BarcodeValueType.Wifi -> {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { onCopy(valueType.password ?: valueType.ssid) },
                    label = { Text(text = "Wi-Fi: ${valueType.ssid} (${valueType.encryptionType})") },
                    leadingIcon = {
                        Icon(Icons.Default.Wifi, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                )
            }
        }

        is BarcodeValueType.Phone -> {
            AssistChip(
                onClick = { onOpenUri("tel:${valueType.number}") },
                label = { Text(text = "Call ${valueType.number}") },
                leadingIcon = {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            )
        }

        is BarcodeValueType.Email -> {
            AssistChip(
                onClick = { onOpenUri("mailto:${valueType.address}") },
                label = { Text(text = "Email ${valueType.address}") },
                leadingIcon = {
                    Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            )
        }

        is BarcodeValueType.Geo -> {
            AssistChip(
                onClick = { onOpenUri("geo:${valueType.latitude},${valueType.longitude}") },
                label = { Text(text = "Open Map (${valueType.latitude}, ${valueType.longitude})") },
                leadingIcon = {
                    Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            )
        }

        is BarcodeValueType.Contact -> {
            Text(
                text = listOfNotNull(valueType.name, valueType.organization)
                    .joinToString(" • ")
                    .ifBlank { "Contact Card" },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        is BarcodeValueType.CalendarEvent -> {
            Text(
                text = valueType.summary ?: "Calendar Event",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        is BarcodeValueType.Sms -> {
            AssistChip(
                onClick = { onOpenUri("smsto:${valueType.phoneNumber}") },
                label = { Text(text = "SMS ${valueType.phoneNumber}") }
            )
        }

        is BarcodeValueType.PlainText -> {
            Text(
                text = "Plain Text",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
