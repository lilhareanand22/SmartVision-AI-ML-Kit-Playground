package android.ai.smartvisionaimlkitplayground.feature.entityextraction.data.processor

import android.ai.smartvisionaimlkitplayground.core.utils.awaitResult
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.model.EntityExtractionResult
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.model.ExtractedEntityInfo
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.model.ExtractedEntityType
import android.net.Uri
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.entityextraction.DateTimeEntity
import com.google.mlkit.nl.entityextraction.Entity
import com.google.mlkit.nl.entityextraction.EntityExtraction
import com.google.mlkit.nl.entityextraction.EntityExtractionParams
import com.google.mlkit.nl.entityextraction.EntityExtractor
import com.google.mlkit.nl.entityextraction.EntityExtractorOptions
import com.google.mlkit.nl.entityextraction.FlightNumberEntity
import com.google.mlkit.nl.entityextraction.IbanEntity
import com.google.mlkit.nl.entityextraction.IsbnEntity
import com.google.mlkit.nl.entityextraction.MoneyEntity
import com.google.mlkit.nl.entityextraction.PaymentCardEntity
import com.google.mlkit.nl.entityextraction.TrackingNumberEntity
import java.text.DateFormat
import java.util.Date
import javax.inject.Inject

/**
 * Wraps Google ML Kit's [EntityExtractor] to extract structured entities
 * (dates, flights, money, IBAN, ISBN, tracking numbers, phones, emails, URLs, addresses)
 * completely on-device.
 */
class EntityExtractionProcessor @Inject constructor() {

    private var extractor: EntityExtractor? = null

    suspend fun extract(text: String): EntityExtractionResult {
        val client = getOrCreateExtractor()
        client.downloadModelIfNeeded(DownloadConditions.Builder().build()).awaitResult()

        val params = EntityExtractionParams.Builder(text).build()
        val annotations = client.annotate(params).awaitResult()

        val entities = annotations.flatMap { annotation ->
            annotation.entities.map { entity ->
                mapEntity(
                    annotatedText = annotation.annotatedText,
                    start = annotation.start,
                    end = annotation.end,
                    entity = entity
                )
            }
        }

        return EntityExtractionResult(
            sourceText = text,
            entities = entities
        )
    }

    private fun getOrCreateExtractor(): EntityExtractor {
        return extractor ?: synchronized(this) {
            extractor ?: EntityExtraction.getClient(
                EntityExtractorOptions.Builder(EntityExtractorOptions.ENGLISH).build()
            ).also { extractor = it }
        }
    }

    fun close() {
        runCatching { extractor?.close() }
        extractor = null
    }

    private fun mapEntity(
        annotatedText: String,
        start: Int,
        end: Int,
        entity: Entity
    ): ExtractedEntityInfo {
        return when (entity) {
            is DateTimeEntity -> {
                val formatted = DateFormat.getDateTimeInstance(
                    DateFormat.MEDIUM,
                    DateFormat.SHORT
                ).format(Date(entity.timestampMillis))
                ExtractedEntityInfo(
                    annotatedText = annotatedText,
                    start = start,
                    end = end,
                    type = ExtractedEntityType.DATE_TIME,
                    typeLabel = "Date / Time",
                    details = "Parsed: $formatted"
                )
            }

            is FlightNumberEntity -> ExtractedEntityInfo(
                annotatedText = annotatedText,
                start = start,
                end = end,
                type = ExtractedEntityType.FLIGHT_NUMBER,
                typeLabel = "Flight Number",
                details = "Airline: ${entity.airlineCode} • Flight #${entity.flightNumber}"
            )

            is MoneyEntity -> ExtractedEntityInfo(
                annotatedText = annotatedText,
                start = start,
                end = end,
                type = ExtractedEntityType.MONEY,
                typeLabel = "Money / Currency",
                details = "${entity.unnormalizedCurrency} ${entity.integerPart}.${entity.fractionalPart}"
            )

            is TrackingNumberEntity -> ExtractedEntityInfo(
                annotatedText = annotatedText,
                start = start,
                end = end,
                type = ExtractedEntityType.TRACKING_NUMBER,
                typeLabel = "Tracking Number",
                details = "Carrier code #${entity.parcelCarrier} • ${entity.parcelTrackingNumber}"
            )

            is IbanEntity -> ExtractedEntityInfo(
                annotatedText = annotatedText,
                start = start,
                end = end,
                type = ExtractedEntityType.IBAN,
                typeLabel = "IBAN",
                details = "Country: ${entity.ibanCountryCode} • ${entity.iban}"
            )

            is IsbnEntity -> ExtractedEntityInfo(
                annotatedText = annotatedText,
                start = start,
                end = end,
                type = ExtractedEntityType.ISBN,
                typeLabel = "ISBN",
                details = "Book ISBN: ${entity.isbn}"
            )

            is PaymentCardEntity -> ExtractedEntityInfo(
                annotatedText = annotatedText,
                start = start,
                end = end,
                type = ExtractedEntityType.PAYMENT_CARD,
                typeLabel = "Payment Card",
                details = "Network #${entity.paymentCardNetwork} • ${entity.paymentCardNumber}"
            )

            else -> when (entity.type) {
                Entity.TYPE_PHONE -> ExtractedEntityInfo(
                    annotatedText = annotatedText,
                    start = start,
                    end = end,
                    type = ExtractedEntityType.PHONE,
                    typeLabel = "Phone Number",
                    details = "Tap to dial $annotatedText",
                    actionUri = "tel:${annotatedText.trim()}"
                )

                Entity.TYPE_EMAIL -> ExtractedEntityInfo(
                    annotatedText = annotatedText,
                    start = start,
                    end = end,
                    type = ExtractedEntityType.EMAIL,
                    typeLabel = "Email",
                    details = "Tap to email $annotatedText",
                    actionUri = "mailto:${annotatedText.trim()}"
                )

                Entity.TYPE_URL -> {
                    val normalizedUrl = if (annotatedText.startsWith("http", ignoreCase = true)) {
                        annotatedText.trim()
                    } else {
                        "https://${annotatedText.trim()}"
                    }
                    ExtractedEntityInfo(
                        annotatedText = annotatedText,
                        start = start,
                        end = end,
                        type = ExtractedEntityType.URL,
                        typeLabel = "URL",
                        details = "Tap to open $normalizedUrl",
                        actionUri = normalizedUrl
                    )
                }

                Entity.TYPE_ADDRESS -> ExtractedEntityInfo(
                    annotatedText = annotatedText,
                    start = start,
                    end = end,
                    type = ExtractedEntityType.ADDRESS,
                    typeLabel = "Address",
                    details = "Tap to view on Maps",
                    actionUri = "geo:0,0?q=${Uri.encode(annotatedText)}"
                )

                else -> ExtractedEntityInfo(
                    annotatedText = annotatedText,
                    start = start,
                    end = end,
                    type = ExtractedEntityType.OTHER,
                    typeLabel = "Entity",
                    details = annotatedText
                )
            }
        }
    }
}
