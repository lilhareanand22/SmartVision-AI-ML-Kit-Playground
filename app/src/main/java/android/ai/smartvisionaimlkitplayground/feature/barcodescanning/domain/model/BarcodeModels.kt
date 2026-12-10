package android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model

import android.graphics.Rect

/**
 * Supported barcode format filters for ML Kit Barcode Scanning.
 */
enum class BarcodeFormatFilter(val displayName: String) {
    ALL("All Formats"),
    QR_CODE("QR Code"),
    EAN_13("EAN-13"),
    EAN_8("EAN-8"),
    UPC_A("UPC-A"),
    CODE_128("Code 128"),
    PDF417("PDF417"),
    DATA_MATRIX("Data Matrix"),
    AZTEC("Aztec")
}

/**
 * Structured payload types extracted from decoded barcodes.
 */
sealed interface BarcodeValueType {
    data class Url(val title: String?, val url: String) : BarcodeValueType
    data class Wifi(val ssid: String, val password: String?, val encryptionType: String) : BarcodeValueType
    data class Email(val address: String, val subject: String?, val body: String?) : BarcodeValueType
    data class Phone(val number: String) : BarcodeValueType
    data class Sms(val phoneNumber: String, val message: String?) : BarcodeValueType
    data class Geo(val latitude: Double, val longitude: Double) : BarcodeValueType
    data class Contact(
        val name: String?,
        val organization: String?,
        val phones: List<String>,
        val emails: List<String>
    ) : BarcodeValueType
    data class CalendarEvent(
        val summary: String?,
        val location: String?,
        val start: String?
    ) : BarcodeValueType
    data class PlainText(val text: String) : BarcodeValueType
}

data class ScannedBarcode(
    val rawValue: String,
    val displayValue: String,
    val formatName: String,
    val valueType: BarcodeValueType,
    val boundingBox: Rect?
)

data class BarcodeScanResult(
    val barcodes: List<ScannedBarcode>,
    val timestampMillis: Long = System.currentTimeMillis()
)
