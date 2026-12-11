package android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model

import kotlin.math.abs
import kotlin.math.atan2

/**
 * Pure Kotlin state machine that calculates knee flexion angle (Hip -> Knee -> Ankle)
 * and counts squat repetitions with hysteresis to prevent jitter double-counting.
 */
class SquatRepCounter {

    var repCount: Int = 0
        private set

    var isSquatting: Boolean = false
        private set

    fun update(landmarks: Map<Int, PoseLandmarkData>): Float? {
        val hip = landmarks[LEFT_HIP] ?: landmarks[RIGHT_HIP]
        val knee = landmarks[LEFT_KNEE] ?: landmarks[RIGHT_KNEE]
        val ankle = landmarks[LEFT_ANKLE] ?: landmarks[RIGHT_ANKLE]

        if (hip == null || knee == null || ankle == null) return null
        if (hip.inFrameLikelihood < MIN_LIKELIHOOD ||
            knee.inFrameLikelihood < MIN_LIKELIHOOD ||
            ankle.inFrameLikelihood < MIN_LIKELIHOOD
        ) {
            return null
        }

        val angle = calculateAngle(hip, knee, ankle)
        if (!isSquatting && angle < SQUAT_DOWN_ANGLE_THRESHOLD) {
            isSquatting = true
        } else if (isSquatting && angle > STAND_UP_ANGLE_THRESHOLD) {
            isSquatting = false
            repCount += 1
        }
        return angle
    }

    fun reset() {
        repCount = 0
        isSquatting = false
    }

    companion object {
        const val LEFT_HIP = 23
        const val RIGHT_HIP = 24
        const val LEFT_KNEE = 25
        const val RIGHT_KNEE = 26
        const val LEFT_ANKLE = 27
        const val RIGHT_ANKLE = 28

        private const val MIN_LIKELIHOOD = 0.5f
        private const val SQUAT_DOWN_ANGLE_THRESHOLD = 105f
        private const val STAND_UP_ANGLE_THRESHOLD = 155f

        /**
         * Computes the interior angle (0..180 degrees) at [mid] formed by [first]-[mid]-[last].
         */
        fun calculateAngle(
            first: PoseLandmarkData,
            mid: PoseLandmarkData,
            last: PoseLandmarkData
        ): Float {
            val radians = atan2((last.y - mid.y).toDouble(), (last.x - mid.x).toDouble()) -
                atan2((first.y - mid.y).toDouble(), (first.x - mid.x).toDouble())
            var degrees = abs(Math.toDegrees(radians)).toFloat()
            if (degrees > 180f) {
                degrees = 360f - degrees
            }
            return degrees
        }
    }
}
