package android.ai.smartvisionaimlkitplayground.core.permissions

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

object PermissionUtils {

    /**
     * Checks if a specific permission is currently granted.
     */
    fun isPermissionGranted(context: Context, permission: String): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Inspects the current state of a permission, resolving between Granted, Denied, or Rationale.
     */
    fun getPermissionState(activity: Activity, permission: String): PermissionState {
        return when {
            isPermissionGranted(activity, permission) -> PermissionState.Granted
            ActivityCompat.shouldShowRequestPermissionRationale(activity, permission) -> {
                PermissionState.Denied(shouldShowRationale = true)
            }
            else -> {
                PermissionState.Denied(shouldShowRationale = false)
            }
        }
    }

    /**
     * Returns the appropriate permission for reading gallery images based on Android API level.
     * Uses [Manifest.permission.READ_MEDIA_IMAGES] on Android 13+ (API 33),
     * and falls back to [Manifest.permission.READ_EXTERNAL_STORAGE] on older versions.
     */
    fun getMediaImagePermission(): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    /**
     * Opens the device Application Details Settings screen for this app so the user can
     * manually grant permissions that were permanently denied.
     */
    fun openAppSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }

    /**
     * Returns a human-friendly name for standard permissions.
     */
    fun getPermissionDisplayName(permission: String): String {
        return when (permission) {
            Manifest.permission.CAMERA -> "Camera"
            Manifest.permission.RECORD_AUDIO -> "Microphone"
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_EXTERNAL_STORAGE -> "Storage & Photos"
            else -> permission.substringAfterLast('.')
        }
    }

    /**
     * Returns the user-facing explanation for why this app requires the specified permission.
     */
    fun getPermissionRationaleDescription(permission: String): String {
        return when (permission) {
            Manifest.permission.CAMERA -> {
                "SmartVision AI requires Camera access to capture and stream live video frames " +
                    "for real-time computer vision analysis (Text, Faces, Barcodes, Poses, and Objects)."
            }
            Manifest.permission.RECORD_AUDIO -> {
                "SmartVision AI requires Microphone access for speech and audio recognition tasks."
            }
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_EXTERNAL_STORAGE -> {
                "SmartVision AI requires Photo & Storage access to select and analyze images from your gallery."
            }
            else -> "This permission is necessary for SmartVision AI ML features to function properly."
        }
    }
}
