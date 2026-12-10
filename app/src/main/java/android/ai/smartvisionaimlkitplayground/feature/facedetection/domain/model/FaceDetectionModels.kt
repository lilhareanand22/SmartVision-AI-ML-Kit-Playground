package android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model

import android.graphics.Rect

enum class FacePerformanceMode(val displayName: String) {
    FAST("Fast (Real-Time)"),
    ACCURATE("Accurate")
}

data class FacePoint(
    val x: Float,
    val y: Float
)

data class FaceLandmarkPoint(
    val label: String,
    val position: FacePoint
)

data class FaceContourGroup(
    val label: String,
    val points: List<FacePoint>
)

data class DetectedFace(
    val trackingId: Int?,
    val boundingBox: Rect,
    val headEulerAngleX: Float,
    val headEulerAngleY: Float,
    val headEulerAngleZ: Float,
    val smilingProbability: Float?,
    val leftEyeOpenProbability: Float?,
    val rightEyeOpenProbability: Float?,
    val landmarks: List<FaceLandmarkPoint>,
    val contours: List<FaceContourGroup>
)

data class FaceDetectionResult(
    val faces: List<DetectedFace>,
    val performanceMode: FacePerformanceMode
)
