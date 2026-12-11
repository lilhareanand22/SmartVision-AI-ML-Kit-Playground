package android.ai.smartvisionaimlkitplayground.feature.documentscanner.presentation

import android.ai.smartvisionaimlkitplayground.core.base.BaseViewModel
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.documentscanner.data.DocumentScannerClientFactory
import android.app.Activity
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DocumentScannerViewModel @Inject constructor(
    private val scannerClientFactory: DocumentScannerClientFactory
) : BaseViewModel<DocumentScannerUiState, DocumentScannerIntent, DocumentScannerEffect>(
    initialState = DocumentScannerUiState()
) {

    override fun handleIntent(intent: DocumentScannerIntent) {
        when (intent) {
            is DocumentScannerIntent.SelectScannerMode -> {
                setState { copy(scannerMode = intent.mode) }
            }

            is DocumentScannerIntent.UpdatePageLimit -> {
                setState { copy(pageLimit = intent.limit.coerceIn(1, 10)) }
            }

            is DocumentScannerIntent.SetGalleryImportAllowed -> {
                setState { copy(allowGalleryImport = intent.allowed) }
            }

            is DocumentScannerIntent.StartScan -> {
                launchScanner(intent.activity)
            }

            is DocumentScannerIntent.HandleActivityResult -> {
                if (intent.resultCode == Activity.RESULT_OK) {
                    val parsed = scannerClientFactory.parseActivityResult(
                        data = intent.data,
                        scannerMode = currentState.scannerMode
                    )
                    if (parsed != null) {
                        setState { copy(result = MlKitResult.Success(parsed)) }
                    } else {
                        setState {
                            copy(
                                result = MlKitResult.Error(
                                    IllegalStateException("Empty scanner result"),
                                    "Could not parse scanned document."
                                )
                            )
                        }
                    }
                } else {
                    setState { copy(result = MlKitResult.Idle) }
                    sendEffect(DocumentScannerEffect.ShowMessage("Document scan cancelled"))
                }
            }

            is DocumentScannerIntent.OpenPdf -> {
                sendEffect(DocumentScannerEffect.OpenPdfUri(intent.uriString))
            }

            is DocumentScannerIntent.SharePdf -> {
                sendEffect(DocumentScannerEffect.SharePdfUri(intent.uriString))
            }

            is DocumentScannerIntent.ClearResult -> {
                setState { copy(result = MlKitResult.Idle) }
            }
        }
    }

    private fun launchScanner(activity: Activity) {
        setState { copy(result = MlKitResult.Loading) }
        viewModelScope.launch {
            try {
                val intentSender = scannerClientFactory.createStartScanIntent(
                    activity = activity,
                    scannerMode = currentState.scannerMode,
                    pageLimit = currentState.pageLimit,
                    allowGalleryImport = currentState.allowGalleryImport
                )
                sendEffect(DocumentScannerEffect.LaunchScannerIntent(intentSender))
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                setState {
                    copy(
                        result = MlKitResult.Error(
                            exception = e,
                            message = e.localizedMessage ?: "Google Play Services Document Scanner unavailable."
                        )
                    )
                }
            }
        }
    }
}
