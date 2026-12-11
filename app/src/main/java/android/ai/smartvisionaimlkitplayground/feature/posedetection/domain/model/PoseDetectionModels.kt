package android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model

enum class PoseModelMode(val displayName: String) {
    BASE_FAST("Base (Fast)"),
    ACCURATE("Accurate")
}

data class PoseLandmarkData(
    val type: Int,
    val name: String,
    val x: Float,
    val y: Float,
    val z: Float,
    val inFrameLikelihood: Float
)

data class PoseDetectionResult(
    val landmarks: Map<Int, PoseLandmarkData>,
    val modelMode: PoseModelMode
) {
    val averageLikelihood: Float
        get() = if (landmarks.isEmpty()) 0f else {
            landmarks.values.map { it.inFrameLikelihood }.average().toFloat()
        }
}
