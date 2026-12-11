package android.ai.smartvisionaimlkitplayground.feature.posedetection.data.processor

import android.ai.smartvisionaimlkitplayground.core.utils.awaitResult
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model.PoseDetectionResult
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model.PoseLandmarkData
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model.PoseModelMode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseDetector
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.accurate.AccuratePoseDetectorOptions
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * Wraps Google ML Kit's [PoseDetector] supporting both Base (Fast) and Accurate
 * 33-landmark 3D pose estimation models in streaming mode.
 */
class PoseDetectionProcessor @Inject constructor() {

    private val detectors = ConcurrentHashMap<PoseModelMode, PoseDetector>()

    suspend fun process(
        inputImage: InputImage,
        modelMode: PoseModelMode
    ): PoseDetectionResult {
        val detector = getOrCreateDetector(modelMode)
        val pose = detector.process(inputImage).awaitResult()
        return pose.toDomain(modelMode)
    }

    private fun getOrCreateDetector(mode: PoseModelMode): PoseDetector {
        return detectors.getOrPut(mode) {
            when (mode) {
                PoseModelMode.BASE_FAST -> {
                    val options = PoseDetectorOptions.Builder()
                        .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
                        .build()
                    PoseDetection.getClient(options)
                }

                PoseModelMode.ACCURATE -> {
                    val options = AccuratePoseDetectorOptions.Builder()
                        .setDetectorMode(AccuratePoseDetectorOptions.STREAM_MODE)
                        .build()
                    PoseDetection.getClient(options)
                }
            }
        }
    }

    fun close() {
        detectors.values.forEach { detector ->
            runCatching { detector.close() }
        }
        detectors.clear()
    }

    private fun Pose.toDomain(mode: PoseModelMode): PoseDetectionResult {
        val mapped = allPoseLandmarks.associate { landmark ->
            landmark.landmarkType to PoseLandmarkData(
                type = landmark.landmarkType,
                name = landmark.landmarkType.toLandmarkName(),
                x = landmark.position3D.x,
                y = landmark.position3D.y,
                z = landmark.position3D.z,
                inFrameLikelihood = landmark.inFrameLikelihood
            )
        }
        return PoseDetectionResult(landmarks = mapped, modelMode = mode)
    }

    private fun Int.toLandmarkName(): String = when (this) {
        PoseLandmark.NOSE -> "Nose"
        PoseLandmark.LEFT_SHOULDER -> "Left Shoulder"
        PoseLandmark.RIGHT_SHOULDER -> "Right Shoulder"
        PoseLandmark.LEFT_ELBOW -> "Left Elbow"
        PoseLandmark.RIGHT_ELBOW -> "Right Elbow"
        PoseLandmark.LEFT_WRIST -> "Left Wrist"
        PoseLandmark.RIGHT_WRIST -> "Right Wrist"
        PoseLandmark.LEFT_HIP -> "Left Hip"
        PoseLandmark.RIGHT_HIP -> "Right Hip"
        PoseLandmark.LEFT_KNEE -> "Left Knee"
        PoseLandmark.RIGHT_KNEE -> "Right Knee"
        PoseLandmark.LEFT_ANKLE -> "Left Ankle"
        PoseLandmark.RIGHT_ANKLE -> "Right Ankle"
        else -> "Joint #$this"
    }
}
