package android.ai.smartvisionaimlkitplayground.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe Compose Navigation routes powered by Kotlinx Serialization.
 * Covers the Home Dashboard and all 15 ML Kit feature screens.
 */
sealed interface Route {

    @Serializable
    data object Home : Route

    @Serializable
    data object TextRecognition : Route

    @Serializable
    data object BarcodeScanning : Route

    @Serializable
    data object FaceDetection : Route

    @Serializable
    data object ImageLabeling : Route

    @Serializable
    data object ObjectDetection : Route

    @Serializable
    data object PoseDetection : Route

    @Serializable
    data object SelfieSegmentation : Route

    @Serializable
    data object LanguageIdentification : Route

    @Serializable
    data object Translation : Route

    @Serializable
    data object SmartReply : Route

    @Serializable
    data object DigitalInkRecognition : Route

    @Serializable
    data object DocumentScanner : Route

    @Serializable
    data object FaceMeshDetection : Route

    @Serializable
    data object EntityExtraction : Route

    @Serializable
    data object SubjectSegmentation : Route
}
