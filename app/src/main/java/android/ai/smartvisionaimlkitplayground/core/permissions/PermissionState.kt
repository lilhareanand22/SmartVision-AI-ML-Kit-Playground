package android.ai.smartvisionaimlkitplayground.core.permissions

/**
 * Sealed hierarchy representing the state of an individual runtime permission.
 */
sealed interface PermissionState {

    /**
     * The permission has been explicitly granted by the user.
     */
    data object Granted : PermissionState

    /**
     * The permission is currently denied, but can still be requested via system dialog.
     * @property shouldShowRationale Whether the system suggests explaining why the permission is needed.
     */
    data class Denied(val shouldShowRationale: Boolean) : PermissionState

    /**
     * The user selected "Don't ask again" or OS policy denies requests.
     * The app must redirect the user to Application Details Settings to grant it manually.
     */
    data object PermanentlyDenied : PermissionState
}

/**
 * Holds states for multiple permissions requested concurrently.
 */
data class MultiplePermissionsState(
    val permissions: Map<String, PermissionState>
) {
    /**
     * True if every requested permission is [PermissionState.Granted].
     */
    val allGranted: Boolean
        get() = permissions.values.all { it is PermissionState.Granted }

    /**
     * True if at least one permission suggests showing a rationale dialog.
     */
    val shouldShowRationale: Boolean
        get() = permissions.values.any { it is PermissionState.Denied && it.shouldShowRationale }

    /**
     * True if any requested permission is permanently denied.
     */
    val hasPermanentlyDenied: Boolean
        get() = permissions.values.any { it is PermissionState.PermanentlyDenied }

    /**
     * List of permission identifiers that are not yet granted.
     */
    val ungrantedPermissions: List<String>
        get() = permissions.filter { it.value !is PermissionState.Granted }.keys.toList()
}
