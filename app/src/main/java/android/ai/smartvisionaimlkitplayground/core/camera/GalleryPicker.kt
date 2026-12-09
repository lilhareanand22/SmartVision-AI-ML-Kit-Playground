package android.ai.smartvisionaimlkitplayground.core.camera

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import android.ai.smartvisionaimlkitplayground.core.utils.BitmapUtils
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Wrapper around the system Photo Picker launcher for picking images from the gallery
 * without requiring runtime storage permissions.
 */
class GalleryPickerLauncher(
    private val launchAction: () -> Unit
) {
    fun launch() {
        launchAction()
    }
}

/**
 * Remembers a [GalleryPickerLauncher] that returns the selected image [Uri].
 */
@Composable
fun rememberGalleryUriPicker(
    onImageSelected: (Uri) -> Unit,
    onCancelled: () -> Unit = {}
): GalleryPickerLauncher {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onImageSelected(uri)
        } else {
            onCancelled()
        }
    }

    return remember(launcher) {
        GalleryPickerLauncher {
            launcher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }
}

/**
 * Remembers a [GalleryPickerLauncher] that decodes the selected image into an upright,
 * scaled [Bitmap] off the main thread.
 */
@Composable
fun rememberGalleryBitmapPicker(
    maxDimension: Int = 1920,
    onBitmapLoaded: (Bitmap) -> Unit,
    onError: (String) -> Unit = {},
    onCancelled: () -> Unit = {}
): GalleryPickerLauncher {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    return rememberGalleryUriPicker(
        onImageSelected = { uri ->
            scope.launch {
                val bitmap = withContext(Dispatchers.IO) {
                    BitmapUtils.uriToBitmap(context, uri, maxDimension)
                }
                if (bitmap != null) {
                    onBitmapLoaded(bitmap)
                } else {
                    onError("Unable to decode selected image.")
                }
            }
        },
        onCancelled = onCancelled
    )
}

/**
 * Utility functions for loading gallery URIs into [InputImage] or [Bitmap]
 * from repositories or ViewModels.
 */
object GalleryPicker {
    fun loadInputImage(context: Context, uri: Uri): InputImage? {
        return BitmapUtils.uriToInputImage(context, uri)
    }

    fun loadBitmap(context: Context, uri: Uri, maxDimension: Int = 1920): Bitmap? {
        return BitmapUtils.uriToBitmap(context, uri, maxDimension)
    }
}
