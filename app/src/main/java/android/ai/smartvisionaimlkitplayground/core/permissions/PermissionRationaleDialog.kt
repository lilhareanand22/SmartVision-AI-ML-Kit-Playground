package android.ai.smartvisionaimlkitplayground.core.permissions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Material 3 Alert Dialog that displays an educational rationale explaining
 * why an ML Kit feature requires specific runtime permissions.
 *
 * @param permission The Android permission string (e.g. Manifest.permission.CAMERA).
 * @param isPermanentlyDenied If true, directs the user to App Settings.
 * @param onConfirm Callback when user clicks to grant or open settings.
 * @param onDismiss Callback when user cancels or dismisses the dialog.
 */
@Composable
fun PermissionRationaleDialog(
    permission: String,
    isPermanentlyDenied: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayName = PermissionUtils.getPermissionDisplayName(permission)
    val description = PermissionUtils.getPermissionRationaleDescription(permission)
    val icon = getPermissionIcon(permission)

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = displayName,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = if (isPermanentlyDenied) {
                    "$displayName Permission Needed"
                } else {
                    "Enable $displayName Access"
                },
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Text(
                text = if (isPermanentlyDenied) {
                    "$description\n\nSince this permission was previously denied, " +
                        "please tap 'Open Settings' to grant it in App Permissions."
                } else {
                    description
                },
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = if (isPermanentlyDenied) "Open Settings" else "Grant Permission")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Not Now")
            }
        },
        modifier = modifier
    )
}

/**
 * Resolves appropriate icon for common permissions.
 */
private fun getPermissionIcon(permission: String): ImageVector {
    return when (permission) {
        android.Manifest.permission.CAMERA -> Icons.Default.CameraAlt
        android.Manifest.permission.RECORD_AUDIO -> Icons.Default.Mic
        android.Manifest.permission.READ_MEDIA_IMAGES,
        android.Manifest.permission.READ_EXTERNAL_STORAGE -> Icons.Default.PhotoLibrary
        else -> Icons.Default.Security
    }
}
