package android.ai.smartvisionaimlkitplayground.feature.home

import android.ai.smartvisionaimlkitplayground.core.base.BaseViewModel
import android.ai.smartvisionaimlkitplayground.feature.home.model.FeatureCategory
import android.ai.smartvisionaimlkitplayground.feature.home.model.FeatureItem
import android.ai.smartvisionaimlkitplayground.navigation.Route
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Translate
import androidx.compose.ui.graphics.Color
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor() : BaseViewModel<HomeUiState, HomeIntent, HomeEffect>(
    initialState = HomeUiState(
        allFeatures = defaultFeatures,
        filteredFeatures = defaultFeatures
    )
) {

    override fun handleIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.SelectCategory -> applyFilter(
                category = intent.category,
                query = currentState.searchQuery
            )

            is HomeIntent.UpdateSearchQuery -> applyFilter(
                category = currentState.selectedCategory,
                query = intent.query
            )

            is HomeIntent.OpenFeature -> {
                sendEffect(HomeEffect.NavigateTo(intent.feature.route))
            }
        }
    }

    private fun applyFilter(category: FeatureCategory, query: String) {
        val trimmed = query.trim()
        val filtered = currentState.allFeatures.filter { item ->
            val matchesCategory = category == FeatureCategory.ALL || item.category == category
            val matchesQuery = trimmed.isEmpty() ||
                item.title.contains(trimmed, ignoreCase = true) ||
                item.description.contains(trimmed, ignoreCase = true) ||
                item.inputBadge.contains(trimmed, ignoreCase = true)
            matchesCategory && matchesQuery
        }
        setState {
            copy(
                selectedCategory = category,
                searchQuery = query,
                filteredFeatures = filtered
            )
        }
    }

    companion object {
        val defaultFeatures: List<FeatureItem> = listOf(
            FeatureItem(
                id = "text_recognition",
                phase = 1,
                title = "Text Recognition",
                description = "Extract Latin, Chinese, Devanagari, Japanese & Korean text",
                category = FeatureCategory.VISION,
                inputBadge = "Camera / Gallery",
                apiCoordinate = "com.google.mlkit:text-recognition",
                icon = Icons.Default.TextFields,
                accentColor = Color(0xFF2B59C3),
                route = Route.TextRecognition
            ),
            FeatureItem(
                id = "barcode_scanning",
                phase = 2,
                title = "Barcode Scanning",
                description = "Decode 1D/2D barcodes, QR codes, Wi-Fi & structured data",
                category = FeatureCategory.VISION,
                inputBadge = "Camera / Gallery",
                apiCoordinate = "com.google.mlkit:barcode-scanning",
                icon = Icons.Default.QrCodeScanner,
                accentColor = Color(0xFF006874),
                route = Route.BarcodeScanning
            ),
            FeatureItem(
                id = "face_detection",
                phase = 3,
                title = "Face Detection",
                description = "Detect faces, landmarks, contours & smile/eye probabilities",
                category = FeatureCategory.VISION,
                inputBadge = "Camera / Gallery",
                apiCoordinate = "com.google.mlkit:face-detection",
                icon = Icons.Default.Face,
                accentColor = Color(0xFF6B4FA2),
                route = Route.FaceDetection
            ),
            FeatureItem(
                id = "image_labeling",
                phase = 4,
                title = "Image Labeling",
                description = "Identify 400+ objects, scenes & activities with confidence",
                category = FeatureCategory.VISION,
                inputBadge = "Camera / Gallery",
                apiCoordinate = "com.google.mlkit:image-labeling",
                icon = Icons.AutoMirrored.Filled.Label,
                accentColor = Color(0xFF1B873F),
                route = Route.ImageLabeling
            ),
            FeatureItem(
                id = "object_detection",
                phase = 5,
                title = "Object Detection",
                description = "Detect & track up to 5 objects in real-time streams",
                category = FeatureCategory.VISION,
                inputBadge = "Live Stream",
                apiCoordinate = "com.google.mlkit:object-detection",
                icon = Icons.Default.Category,
                accentColor = Color(0xFFD97706),
                route = Route.ObjectDetection
            ),
            FeatureItem(
                id = "pose_detection",
                phase = 6,
                title = "Pose Detection",
                description = "Track 33 3D body joints & skeletons for fitness/form",
                category = FeatureCategory.VISION,
                inputBadge = "Live Stream",
                apiCoordinate = "com.google.mlkit:pose-detection",
                icon = Icons.Default.AccessibilityNew,
                accentColor = Color(0xFF0284C7),
                route = Route.PoseDetection
            ),
            FeatureItem(
                id = "selfie_segmentation",
                phase = 7,
                title = "Selfie Segmentation",
                description = "Separate foreground person from background in real time",
                category = FeatureCategory.VISION,
                inputBadge = "Live Stream",
                apiCoordinate = "com.google.mlkit:segmentation-selfie",
                icon = Icons.Default.AutoFixHigh,
                accentColor = Color(0xFF9333EA),
                route = Route.SelfieSegmentation
            ),
            FeatureItem(
                id = "language_id",
                phase = 8,
                title = "Language ID",
                description = "Detect BCP-47 language codes across 100+ languages",
                category = FeatureCategory.NATURAL_LANGUAGE,
                inputBadge = "Text Input",
                apiCoordinate = "com.google.mlkit:language-id",
                icon = Icons.Default.Language,
                accentColor = Color(0xFF0D9488),
                route = Route.LanguageIdentification
            ),
            FeatureItem(
                id = "translation",
                phase = 9,
                title = "On-Device Translation",
                description = "Translate offline between 50+ languages with model manager",
                category = FeatureCategory.NATURAL_LANGUAGE,
                inputBadge = "Text Input",
                apiCoordinate = "com.google.mlkit:translate",
                icon = Icons.Default.Translate,
                accentColor = Color(0xFF2563EB),
                route = Route.Translation
            ),
            FeatureItem(
                id = "smart_reply",
                phase = 10,
                title = "Smart Reply",
                description = "Generate contextual one-tap replies from chat history",
                category = FeatureCategory.NATURAL_LANGUAGE,
                inputBadge = "Conversation",
                apiCoordinate = "com.google.mlkit:smart-reply",
                icon = Icons.Default.ChatBubbleOutline,
                accentColor = Color(0xFF7C3AED),
                route = Route.SmartReply
            ),
            FeatureItem(
                id = "digital_ink",
                phase = 11,
                title = "Digital Ink Recognition",
                description = "Convert handwritten touch strokes into text & emojis",
                category = FeatureCategory.DOCUMENT_AND_INK,
                inputBadge = "Touch Canvas",
                apiCoordinate = "com.google.mlkit:digital-ink-recognition",
                icon = Icons.Default.Draw,
                accentColor = Color(0xFFDB2777),
                route = Route.DigitalInkRecognition
            ),
            FeatureItem(
                id = "document_scanner",
                phase = 12,
                title = "Document Scanner",
                description = "Auto edge crop, shadow removal & PDF/JPEG export",
                category = FeatureCategory.DOCUMENT_AND_INK,
                inputBadge = "Scanner UI",
                apiCoordinate = "com.google.android.gms:play-services-mlkit-document-scanner",
                icon = Icons.Default.DocumentScanner,
                accentColor = Color(0xFF059669),
                route = Route.DocumentScanner
            ),
            FeatureItem(
                id = "face_mesh",
                phase = 13,
                title = "Face Mesh Detection",
                description = "Detect 468 3D face mesh points & triangle topology",
                category = FeatureCategory.VISION,
                inputBadge = "Live Stream",
                apiCoordinate = "com.google.mlkit:face-mesh-detection",
                icon = Icons.Default.FaceRetouchingNatural,
                accentColor = Color(0xFFE11D48),
                route = Route.FaceMeshDetection
            ),
            FeatureItem(
                id = "entity_extraction",
                phase = 14,
                title = "Entity Extraction",
                description = "Extract dates, addresses, phones, flights, IBAN & currency",
                category = FeatureCategory.NATURAL_LANGUAGE,
                inputBadge = "Text Input",
                apiCoordinate = "com.google.mlkit:entity-extraction",
                icon = Icons.Default.FindInPage,
                accentColor = Color(0xFFEA580C),
                route = Route.EntityExtraction
            ),
            FeatureItem(
                id = "subject_segmentation",
                phase = 15,
                title = "Subject Segmentation",
                description = "Isolate multiple foreground subjects from backgrounds",
                category = FeatureCategory.VISION,
                inputBadge = "Camera / Gallery",
                apiCoordinate = "com.google.android.gms:play-services-mlkit-subject-segmentation",
                icon = Icons.Default.ContentCut,
                accentColor = Color(0xFF4F46E5),
                route = Route.SubjectSegmentation
            )
        )
    }
}
