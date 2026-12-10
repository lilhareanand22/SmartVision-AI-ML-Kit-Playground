package android.ai.smartvisionaimlkitplayground.feature.barcodescanning

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.isSuccess
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.BarcodeFormatFilter
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.BarcodeScanResult
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.BarcodeValueType
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.ScannedBarcode
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.presentation.BarcodeInputMode
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.presentation.BarcodeScanningUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BarcodeScanningDomainTest {

    @Test
    fun `barcode format filters cover 1D and 2D formats`() {
        assertEquals(9, BarcodeFormatFilter.entries.size)
        assertEquals("All Formats", BarcodeFormatFilter.ALL.displayName)
        assertEquals("QR Code", BarcodeFormatFilter.QR_CODE.displayName)
        assertEquals("EAN-13", BarcodeFormatFilter.EAN_13.displayName)
        assertEquals("PDF417", BarcodeFormatFilter.PDF417.displayName)
    }

    @Test
    fun `structured barcode payloads preserve parsed fields`() {
        val wifiBarcode = ScannedBarcode(
            rawValue = "WIFI:T:WPA;S:SmartVisionNet;P:secret123;;",
            displayValue = "SmartVisionNet",
            formatName = "QR Code",
            valueType = BarcodeValueType.Wifi(
                ssid = "SmartVisionNet",
                password = "secret123",
                encryptionType = "WPA/WPA2"
            ),
            boundingBox = null
        )
        val result = MlKitResult.Success(BarcodeScanResult(listOf(wifiBarcode)))

        assertTrue(result.isSuccess)
        val payload = result.data.barcodes.first().valueType as BarcodeValueType.Wifi
        assertEquals("SmartVisionNet", payload.ssid)
        assertEquals("WPA/WPA2", payload.encryptionType)
    }

    @Test
    fun `default BarcodeScanningUiState starts in live camera all-formats mode`() {
        val state = BarcodeScanningUiState()
        assertEquals(BarcodeInputMode.LIVE_CAMERA, state.inputMode)
        assertEquals(BarcodeFormatFilter.ALL, state.selectedFormat)
        assertTrue(state.showBoundingBoxes)
        assertTrue(state.scanHistory.isEmpty())
        assertFalse(state.result.isSuccess)
    }
}
