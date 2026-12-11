package android.ai.smartvisionaimlkitplayground.feature.documentscanner.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.UiEffect
import android.ai.smartvisionaimlkitplayground.core.base.UiIntent
import android.ai.smartvisionaimlkitplayground.core.base.UiState
import android.ai.smartvisionaimlkitplayground.feature.documentscanner.domain.model.ScannedDocumentResult
import android.ai.smartvisionaimlkitplayground.feature.documentscanner.domain.model.ScannerModeOption
import android.app.Activity
import android.content.Intent
import android.content.IntentSender

data class DocumentScannerUiState(
    val scannerMode: ScannerModeOption = ScannerModeOption.FULL,
    val pageLimit: Int = 5,
    val allowGalleryImport: Boolean = true,
    val result: MlKitResult<ScannedDocumentResult> = MlKitResult.Idle
) : UiState

sealed interface DocumentScannerIntent : UiIntent {
    data class SelectScannerMode(val mode: ScannerModeOption) : DocumentScannerIntent
    data class UpdatePageLimit(val limit: Int) : DocumentScannerIntent
    data class SetGalleryImportAllowed(val allowed: Boolean) : DocumentScannerIntent
    data class StartScan(val activity: Activity) : DocumentScannerIntent
    data class HandleActivityResult(val resultCode: Int, val data: Intent?) : DocumentScannerIntent
    data class SharePdf(val uriString: String) : DocumentScannerIntent
    data class OpenPdf(val uriString: String) : DocumentScannerIntent
    data object ClearResult : DocumentScannerIntent
}

sealed interface DocumentScannerEffect : UiEffect {
    data class LaunchScannerIntent(val intentSender: IntentSender) : DocumentScannerEffect
    data class OpenPdfUri(val uriString: String) : DocumentScannerEffect
    data class SharePdfUri(val uriString: String) : DocumentScannerEffect
    data class ShowMessage(val message: String) : DocumentScannerEffect
}
