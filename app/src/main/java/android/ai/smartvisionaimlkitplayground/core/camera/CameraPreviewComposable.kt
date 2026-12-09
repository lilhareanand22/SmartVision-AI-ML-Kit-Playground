package android.ai.smartvisionaimlkitplayground.core.camera

import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Reusable Jetpack Compose wrapper around CameraX [PreviewView].
 * Automatically binds the camera preview, optional [ImageAnalysis], and optional [ImageCapture]
 * to the current [LocalLifecycleOwner], and re-binds whenever [lensFacing] changes.
 */
@Composable
fun CameraPreviewComposable(
    cameraXManager: CameraXManager,
    modifier: Modifier = Modifier,
    lensFacing: Int = CameraSelector.LENS_FACING_BACK,
    enableImageCapture: Boolean = true,
    scaleType: PreviewView.ScaleType = PreviewView.ScaleType.FILL_CENTER,
    analyzerCallback: ImageAnalyzerCallback? = null,
    onCameraError: (Throwable) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val previewView = remember {
        PreviewView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            this.scaleType = scaleType
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    LaunchedEffect(lensFacing, analyzerCallback, enableImageCapture) {
        cameraXManager.bindCamera(
            lifecycleOwner = lifecycleOwner,
            previewView = previewView,
            lensFacing = lensFacing,
            enableImageCapture = enableImageCapture,
            analyzerCallback = analyzerCallback,
            onError = onCameraError
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraXManager.unbindAll()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
