package android.ai.smartvisionaimlkitplayground.feature.barcodescanning.data.processor

import android.ai.smartvisionaimlkitplayground.core.utils.awaitResult
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.BarcodeFormatFilter
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.BarcodeScanResult
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.BarcodeValueType
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.ScannedBarcode
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * Wraps Google ML Kit's [BarcodeScanner] with cached format-specific clients
 * and structured payload mapping (URL, Wi-Fi, Contact, Email, Phone, SMS, Geo, Calendar).
 */
class BarcodeScanningProcessor @Inject constructor() {

    private val scanners = ConcurrentHashMap<BarcodeFormatFilter, BarcodeScanner>()

    suspend fun process(
        inputImage: InputImage,
        formatFilter: BarcodeFormatFilter
    ): BarcodeScanResult {
        val scanner = getOrCreateScanner(formatFilter)
        val barcodes = scanner.process(inputImage).awaitResult()
        return BarcodeScanResult(
            barcodes = barcodes.map { it.toDomain() }
        )
    }

    private fun getOrCreateScanner(filter: BarcodeFormatFilter): BarcodeScanner {
        return scanners.getOrPut(filter) {
            val format = when (filter) {
                BarcodeFormatFilter.ALL -> Barcode.FORMAT_ALL_FORMATS
                BarcodeFormatFilter.QR_CODE -> Barcode.FORMAT_QR_CODE
                BarcodeFormatFilter.EAN_13 -> Barcode.FORMAT_EAN_13
                BarcodeFormatFilter.EAN_8 -> Barcode.FORMAT_EAN_8
                BarcodeFormatFilter.UPC_A -> Barcode.FORMAT_UPC_A
                BarcodeFormatFilter.CODE_128 -> Barcode.FORMAT_CODE_128
                BarcodeFormatFilter.PDF417 -> Barcode.FORMAT_PDF417
                BarcodeFormatFilter.DATA_MATRIX -> Barcode.FORMAT_DATA_MATRIX
                BarcodeFormatFilter.AZTEC -> Barcode.FORMAT_AZTEC
            }
            val options = BarcodeScannerOptions.Builder()
                .setBarcodeFormats(format)
                .build()
            BarcodeScanning.getClient(options)
        }
    }

    fun close() {
        scanners.values.forEach { scanner ->
            runCatching { scanner.close() }
        }
        scanners.clear()
    }

    private fun Barcode.toDomain(): ScannedBarcode {
        val raw = rawValue.orEmpty()
        val display = displayValue ?: raw
        return ScannedBarcode(
            rawValue = raw,
            displayValue = display,
            formatName = format.toFormatName(),
            valueType = parseValueType(raw),
            boundingBox = boundingBox
        )
    }

    private fun Barcode.parseValueType(fallbackText: String): BarcodeValueType {
        return when (valueType) {
            Barcode.TYPE_URL -> BarcodeValueType.Url(
                title = url?.title,
                url = url?.url ?: fallbackText
            )

            Barcode.TYPE_WIFI -> BarcodeValueType.Wifi(
                ssid = wifi?.ssid.orEmpty(),
                password = wifi?.password,
                encryptionType = when (wifi?.encryptionType) {
                    Barcode.WiFi.TYPE_OPEN -> "Open"
                    Barcode.WiFi.TYPE_WPA -> "WPA/WPA2"
                    Barcode.WiFi.TYPE_WEP -> "WEP"
                    else -> "Unknown"
                }
            )

            Barcode.TYPE_EMAIL -> BarcodeValueType.Email(
                address = email?.address ?: fallbackText,
                subject = email?.subject,
                body = email?.body
            )

            Barcode.TYPE_PHONE -> BarcodeValueType.Phone(
                number = phone?.number ?: fallbackText
            )

            Barcode.TYPE_SMS -> BarcodeValueType.Sms(
                phoneNumber = sms?.phoneNumber.orEmpty(),
                message = sms?.message
            )

            Barcode.TYPE_GEO -> BarcodeValueType.Geo(
                latitude = geoPoint?.lat ?: 0.0,
                longitude = geoPoint?.lng ?: 0.0
            )

            Barcode.TYPE_CONTACT_INFO -> BarcodeValueType.Contact(
                name = contactInfo?.name?.formattedName,
                organization = contactInfo?.organization,
                phones = contactInfo?.phones?.mapNotNull { it.number }.orEmpty(),
                emails = contactInfo?.emails?.mapNotNull { it.address }.orEmpty()
            )

            Barcode.TYPE_CALENDAR_EVENT -> BarcodeValueType.CalendarEvent(
                summary = calendarEvent?.summary,
                location = calendarEvent?.location,
                start = calendarEvent?.start?.rawValue
            )

            else -> BarcodeValueType.PlainText(fallbackText)
        }
    }

    private fun Int.toFormatName(): String = when (this) {
        Barcode.FORMAT_QR_CODE -> "QR Code"
        Barcode.FORMAT_EAN_13 -> "EAN-13"
        Barcode.FORMAT_EAN_8 -> "EAN-8"
        Barcode.FORMAT_UPC_A -> "UPC-A"
        Barcode.FORMAT_UPC_E -> "UPC-E"
        Barcode.FORMAT_CODE_128 -> "Code 128"
        Barcode.FORMAT_CODE_39 -> "Code 39"
        Barcode.FORMAT_CODE_93 -> "Code 93"
        Barcode.FORMAT_CODABAR -> "Codabar"
        Barcode.FORMAT_ITF -> "ITF"
        Barcode.FORMAT_DATA_MATRIX -> "Data Matrix"
        Barcode.FORMAT_PDF417 -> "PDF417"
        Barcode.FORMAT_AZTEC -> "Aztec"
        else -> "Unknown"
    }
}
