package android.ai.smartvisionaimlkitplayground.core.permissions

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Controller class managing runtime permission state, system request launchers,
 * and rationale dialog flows.
 */
class PermissionController(
    val permission: String,
    val initialGranted: Boolean,
    private val requestLauncher: () -> Unit,
    private val openSettings: () -> Unit
) {
    var state by mutableStateOf<PermissionState>(
        if (initialGranted) PermissionState.Granted else PermissionState.Denied(shouldShowRationale = false)
    )
        internal set

    var showRationaleDialog by mutableStateOf(false)
        internal set

    val isGranted: Boolean
        get() = state is PermissionState.Granted

    fun request() {
        requestLauncher()
    }

    fun openApplicationSettings() {
        openSettings()
    }
}

/**
 * Remembers and observes an individual [PermissionController] in Compose.
 * Automatically synchronizes state when returning to the app from App Settings via [Lifecycle.Event.ON_RESUME].
 */
@Composable
fun rememberPermissionController(
    permission: String,
    onPermissionResult: (Boolean) -> Unit = {}
): PermissionController {
    val context = LocalContext.current
    val activity = context as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current

    var state by remember(permission) {
        mutableStateOf(
            if (PermissionUtils.isPermissionGranted(context, permission)) {
                PermissionState.Granted
            } else {
                activity?.let { PermissionUtils.getPermissionState(it, permission) }
                    ?: PermissionState.Denied(shouldShowRationale = false)
            }
        )
    }

    var showRationaleDialog by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            state = PermissionState.Granted
            showRationaleDialog = false
        } else {
            val shouldShowRationale = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(it, permission)
            } ?: false

            state = if (!shouldShowRationale) {
                // User clicked "Don't ask again" or OS policy denies
                PermissionState.PermanentlyDenied
            } else {
                PermissionState.Denied(shouldShowRationale = true)
            }
            showRationaleDialog = true
        }
        onPermissionResult(isGranted)
    }

    // Re-check permission when app returns to foreground from App Settings
    DisposableEffect(lifecycleOwner, permission) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (PermissionUtils.isPermissionGranted(context, permission)) {
                    state = PermissionState.Granted
                    showRationaleDialog = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val controller = remember(permission) {
        PermissionController(
            permission = permission,
            initialGranted = state is PermissionState.Granted,
            requestLauncher = { launcher.launch(permission) },
            openSettings = { PermissionUtils.openAppSettings(context) }
        )
    }

    controller.state = state
    controller.showRationaleDialog = showRationaleDialog

    return controller
}

/**
 * Composable wrapper that conditionally gates UI content behind a required runtime permission.
 *
 * - If granted: Renders [content].
 * - If denied/rationale: Renders an educational fallback screen with request / settings actions.
 */
@Composable
fun PermissionGate(
    permission: String,
    modifier: Modifier = Modifier,
    rationaleTitle: String = "${PermissionUtils.getPermissionDisplayName(permission)} Permission Required",
    rationaleMessage: String = PermissionUtils.getPermissionRationaleDescription(permission),
    content: @Composable () -> Unit
) {
    val controller = rememberPermissionController(permission)

    if (controller.isGranted) {
        content()
    } else {
        PermissionDeniedFallback(
            controller = controller,
            title = rationaleTitle,
            message = rationaleMessage,
            modifier = modifier
        )
    }

    if (controller.showRationaleDialog) {
        PermissionRationaleDialog(
            permission = permission,
            isPermanentlyDenied = controller.state is PermissionState.PermanentlyDenied,
            onConfirm = {
                controller.showRationaleDialog = false
                if (controller.state is PermissionState.PermanentlyDenied) {
                    controller.openApplicationSettings()
                } else {
                    controller.request()
                }
            },
            onDismiss = {
                controller.showRationaleDialog = false
            }
        )
    }
}

/**
 * Modern fallback screen displayed when permission is not granted.
 */
@Composable
fun PermissionDeniedFallback(
    controller: PermissionController,
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "Permission Locked",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (controller.state is PermissionState.PermanentlyDenied) {
            Button(onClick = { controller.openApplicationSettings() }) {
                Text(text = "Open App Settings")
            }
        } else {
            Button(onClick = { controller.request() }) {
                Text(text = "Grant Permission")
            }
        }
    }
}
