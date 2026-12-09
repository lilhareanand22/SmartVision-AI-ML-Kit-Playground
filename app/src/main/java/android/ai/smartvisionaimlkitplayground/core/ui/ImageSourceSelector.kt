package android.ai.smartvisionaimlkitplayground.core.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/**
 * Available image input modes for Vision ML Kit features.
 */
enum class ImageSourceOption(
    val title: String,
    val subtitle: String,
    val icon: ImageVector
) {
    LIVE_CAMERA(
        title = "Live Camera Stream",
        subtitle = "Analyze frames continuously in real time",
        icon = Icons.Default.CameraAlt
    ),
    CAPTURE_PHOTO(
        title = "Capture Photo",
        subtitle = "Snap a high-resolution still image",
        icon = Icons.Default.PhotoCamera
    ),
    GALLERY(
        title = "Choose from Gallery",
        subtitle = "Pick an existing photo using Photo Picker",
        icon = Icons.Default.PhotoLibrary
    )
}

/**
 * Material 3 [ModalBottomSheet] allowing the user to switch between Live Camera,
 * Still Capture, and Gallery Photo Picker input modes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageSourceSelectorSheet(
    onOptionSelected: (ImageSourceOption) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    availableOptions: List<ImageSourceOption> = ImageSourceOption.entries
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Select Image Source",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            availableOptions.forEach { option ->
                ListItem(
                    headlineContent = { Text(text = option.title) },
                    supportingContent = { Text(text = option.subtitle) },
                    leadingContent = {
                        Icon(
                            imageVector = option.icon,
                            contentDescription = option.title,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    modifier = Modifier.clickable {
                        onOptionSelected(option)
                        onDismiss()
                    }
                )
            }
        }
    }
}
