package android.ai.smartvisionaimlkitplayground.feature.documentscanner.data

import android.ai.smartvisionaimlkitplayground.core.utils.awaitResult
import android.ai.smartvisionaimlkitplayground.feature.documentscanner.domain.model.ScannedDocumentResult
import android.ai.smartvisionaimlkitplayground.feature.documentscanner.domain.model.ScannedPage
import android.ai.smartvisionaimlkitplayground.feature.documentscanner.domain.model.ScannerModeOption
import android.app.Activity
import android.content.Intent
import android.content.IntentSender
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import javax.inject.Inject

/**
 * Configures Google Play Services' [GmsDocumentScanning] client and parses
 * returned JPEG page URIs and exported PDF metadata into domain models.
 */
class DocumentScannerClientFactory @Inject constructor() {

    suspend fun createStartScanIntent(
        activity: Activity,
        scannerMode: ScannerModeOption,
        pageLimit: Int,
        allowGalleryImport: Boolean
    ): IntentSender {
        val gmsMode = when (scannerMode) {
            ScannerModeOption.FULL -> GmsDocumentScannerOptions.SCANNER_MODE_FULL
            ScannerModeOption.BASE_WITH_FILTER -> GmsDocumentScannerOptions.SCANNER_MODE_BASE_WITH_FILTER
            ScannerModeOption.BASE -> GmsDocumentScannerOptions.SCANNER_MODE_BASE
        }

        val options = GmsDocumentScannerOptions.Builder()
            .setGalleryImportAllowed(allowGalleryImport)
            .setPageLimit(pageLimit.coerceIn(1, 20))
            .setResultFormats(
                GmsDocumentScannerOptions.RESULT_FORMAT_JPEG,
                GmsDocumentScannerOptions.RESULT_FORMAT_PDF
            )
            .setScannerMode(gmsMode)
            .build()

        val scanner = GmsDocumentScanning.getClient(options)
        return scanner.getStartScanIntent(activity).awaitResult()
    }

    fun parseActivityResult(
        data: Intent?,
        scannerMode: ScannerModeOption
    ): ScannedDocumentResult? {
        val gmsResult = GmsDocumentScanningResult.fromActivityResultIntent(data) ?: return null

        val pages = gmsResult.pages.orEmpty().mapIndexed { index, page ->
            ScannedPage(
                pageNumber = index + 1,
                imageUriString = page.imageUri.toString()
            )
        }

        val pdf = gmsResult.pdf
        return ScannedDocumentResult(
            pages = pages,
            pdfUriString = pdf?.uri?.toString(),
            pdfPageCount = pdf?.pageCount ?: pages.size,
            scannerMode = scannerMode
        )
    }
}
