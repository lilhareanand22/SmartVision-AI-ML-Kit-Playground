package android.ai.smartvisionaimlkitplayground.feature.documentscanner

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.isSuccess
import android.ai.smartvisionaimlkitplayground.feature.documentscanner.domain.model.ScannedDocumentResult
import android.ai.smartvisionaimlkitplayground.feature.documentscanner.domain.model.ScannedPage
import android.ai.smartvisionaimlkitplayground.feature.documentscanner.domain.model.ScannerModeOption
import android.ai.smartvisionaimlkitplayground.feature.documentscanner.presentation.DocumentScannerUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DocumentScannerDomainTest {

    @Test
    fun `scanned document result preserves pages pdfUri and scannerMode`() {
        val doc = ScannedDocumentResult(
            pages = listOf(
                ScannedPage(1, "content://page/1"),
                ScannedPage(2, "content://page/2")
            ),
            pdfUriString = "content://doc.pdf",
            pdfPageCount = 2,
            scannerMode = ScannerModeOption.FULL
        )
        val result = MlKitResult.Success(doc)

        assertTrue(result.isSuccess)
        assertEquals(2, result.data.pages.size)
        assertEquals("content://doc.pdf", result.data.pdfUriString)
        assertEquals(ScannerModeOption.FULL, result.data.scannerMode)
    }

    @Test
    fun `default DocumentScannerUiState starts in FULL mode with 5 page limit and gallery allowed`() {
        val state = DocumentScannerUiState()
        assertEquals(ScannerModeOption.FULL, state.scannerMode)
        assertEquals(5, state.pageLimit)
        assertTrue(state.allowGalleryImport)
        assertFalse(state.result.isSuccess)
    }
}
