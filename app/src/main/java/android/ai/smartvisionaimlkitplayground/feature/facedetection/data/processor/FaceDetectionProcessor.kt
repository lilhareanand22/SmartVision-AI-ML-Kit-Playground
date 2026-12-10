package android.ai.smartvisionaimlkitplayground.feature.facedetection.data.processor

import android.ai.smartvisionaimlkitplayground.core.utils.awaitResult
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.DetectedFace
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FaceContourGroup
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FaceDetectionResult
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FaceLandmarkPoint
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FacePerformanceMode
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FacePoint
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceContour
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * Wraps Google ML Kit's [FaceDetector] with cached Fast/Accurate detectors,
 * extracting landmarks, 133-point contours, head Euler angles, and expression probabilities.
 */
class FaceDetectionProcessor @Inject constructor() {

    private val detectors = ConcurrentHashMap<FacePerformanceMode, FaceDetector>()

    suspend fun process(
        inputImage: InputImage,
        performanceMode: FacePerformanceMode
    ): FaceDetectionResult {
        val detector = getOrCreateDetector(performanceMode)
        val faces = detector.process(inputImage).awaitResult()
        return FaceDetectionResult(
            faces = faces.map { it.toDomain() },
            performanceMode = performanceMode
        )
    }

    private fun getOrCreateDetector(mode: FacePerformanceMode): FaceDetector {
        return detectors.getOrPut(mode) {
            val mlKitMode = when (mode) {
                FacePerformanceMode.FAST -> FaceDetectorOptions.PERFORMANCE_MODE_FAST
                FacePerformanceMode.ACCURATE -> FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE
            }
            val options = FaceDetectorOptions.Builder()
                .setPerformanceMode(mlKitMode)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .setMinFaceSize(0.15f)
                .enableTracking()
                .build()
            FaceDetection.getClient(options)
        }
    }

    fun close() {
        detectors.values.forEach { detector ->
            runCatching { detector.close() }
        }
        detectors.clear()
    }

    private fun Face.toDomain(): DetectedFace {
        val landmarks = landmarkTypes.mapNotNull { type ->
            getLandmark(type)?.let { landmark ->
                FaceLandmarkPoint(
                    label = type.toLandmarkName(),
                    position = FacePoint(landmark.position.x, landmark.position.y)
                )
            }
        }

        val contours = contourTypes.mapNotNull { type ->
            getContour(type)?.let { contour ->
                FaceContourGroup(
                    label = type.toContourName(),
                    points = contour.points.map { FacePoint(it.x, it.y) }
                )
            }
        }

        return DetectedFace(
            trackingId = trackingId,
            boundingBox = boundingBox,
            headEulerAngleX = headEulerAngleX,
            headEulerAngleY = headEulerAngleY,
            headEulerAngleZ = headEulerAngleZ,
            smilingProbability = smilingProbability,
            leftEyeOpenProbability = leftEyeOpenProbability,
            rightEyeOpenProbability = rightEyeOpenProbability,
            landmarks = landmarks,
            contours = contours
        )
    }

    private fun Int.toLandmarkName(): String = when (this) {
        FaceLandmark.LEFT_EYE -> "Left Eye"
        FaceLandmark.RIGHT_EYE -> "Right Eye"
        FaceLandmark.NOSE_BASE -> "Nose Base"
        FaceLandmark.MOUTH_LEFT -> "Mouth Left"
        FaceLandmark.MOUTH_RIGHT -> "Mouth Right"
        FaceLandmark.MOUTH_BOTTOM -> "Mouth Bottom"
        FaceLandmark.LEFT_EAR -> "Left Ear"
        FaceLandmark.RIGHT_EAR -> "Right Ear"
        FaceLandmark.LEFT_CHEEK -> "Left Cheek"
        FaceLandmark.RIGHT_CHEEK -> "Right Cheek"
        else -> "Landmark"
    }

    private fun Int.toContourName(): String = when (this) {
        FaceContour.FACE -> "Face Oval"
        FaceContour.LEFT_EYEBROW_TOP -> "Left Eyebrow Top"
        FaceContour.LEFT_EYEBROW_BOTTOM -> "Left Eyebrow Bottom"
        FaceContour.RIGHT_EYEBROW_TOP -> "Right Eyebrow Top"
        FaceContour.RIGHT_EYEBROW_BOTTOM -> "Right Eyebrow Bottom"
        FaceContour.LEFT_EYE -> "Left Eye"
        FaceContour.RIGHT_EYE -> "Right Eye"
        FaceContour.UPPER_LIP_TOP -> "Upper Lip Top"
        FaceContour.UPPER_LIP_BOTTOM -> "Upper Lip Bottom"
        FaceContour.LOWER_LIP_TOP -> "Lower Lip Top"
        FaceContour.LOWER_LIP_BOTTOM -> "Lower Lip Bottom"
        FaceContour.NOSE_BRIDGE -> "Nose Bridge"
        FaceContour.NOSE_BOTTOM -> "Nose Bottom"
        FaceContour.LEFT_CHEEK -> "Left Cheek"
        FaceContour.RIGHT_CHEEK -> "Right Cheek"
        else -> "Contour"
    }

    companion object {
        private val landmarkTypes = listOf(
            FaceLandmark.LEFT_EYE,
            FaceLandmark.RIGHT_EYE,
            FaceLandmark.NOSE_BASE,
            FaceLandmark.MOUTH_LEFT,
            FaceLandmark.MOUTH_RIGHT,
            FaceLandmark.MOUTH_BOTTOM,
            FaceLandmark.LEFT_EAR,
            FaceLandmark.RIGHT_EAR,
            FaceLandmark.LEFT_CHEEK,
            FaceLandmark.RIGHT_CHEEK
        )

        private val contourTypes = listOf(
            FaceContour.FACE,
            FaceContour.LEFT_EYEBROW_TOP,
            FaceContour.LEFT_EYEBROW_BOTTOM,
            FaceContour.RIGHT_EYEBROW_TOP,
            FaceContour.RIGHT_EYEBROW_BOTTOM,
            FaceContour.LEFT_EYE,
            FaceContour.RIGHT_EYE,
            FaceContour.UPPER_LIP_TOP,
            FaceContour.UPPER_LIP_BOTTOM,
            FaceContour.LOWER_LIP_TOP,
            FaceContour.LOWER_LIP_BOTTOM,
            FaceContour.NOSE_BRIDGE,
            FaceContour.NOSE_BOTTOM,
            FaceContour.LEFT_CHEEK,
            FaceContour.RIGHT_CHEEK
        )
    }
}
