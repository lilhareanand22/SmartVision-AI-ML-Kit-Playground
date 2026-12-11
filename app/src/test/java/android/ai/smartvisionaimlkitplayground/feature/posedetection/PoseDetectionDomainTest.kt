package android.ai.smartvisionaimlkitplayground.feature.posedetection

import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model.PoseLandmarkData
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.model.SquatRepCounter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PoseDetectionDomainTest {

    @Test
    fun `calculateAngle computes 90 degrees for perpendicular joints`() {
        val hip = joint(SquatRepCounter.LEFT_HIP, 0f, 0f)
        val knee = joint(SquatRepCounter.LEFT_KNEE, 0f, 100f)
        val ankle = joint(SquatRepCounter.LEFT_ANKLE, 100f, 100f)

        val angle = SquatRepCounter.calculateAngle(hip, knee, ankle)
        assertEquals(90f, angle, 0.5f)
    }

    @Test
    fun `squat rep counter increments on full down and up cycle`() {
        val counter = SquatRepCounter()

        // 1. Standing (180 degrees)
        counter.update(poseMap(hipY = 0f, kneeY = 100f, ankleX = 0f, ankleY = 200f))
        assertFalse(counter.isSquatting)
        assertEquals(0, counter.repCount)

        // 2. Squatting (90 degrees)
        counter.update(poseMap(hipY = 0f, kneeY = 100f, ankleX = 100f, ankleY = 100f))
        assertTrue(counter.isSquatting)
        assertEquals(0, counter.repCount)

        // 3. Standing back up (180 degrees)
        counter.update(poseMap(hipY = 0f, kneeY = 100f, ankleX = 0f, ankleY = 200f))
        assertFalse(counter.isSquatting)
        assertEquals(1, counter.repCount)

        // 4. Reset clears state
        counter.reset()
        assertEquals(0, counter.repCount)
    }

    private fun poseMap(
        hipY: Float,
        kneeY: Float,
        ankleX: Float,
        ankleY: Float
    ): Map<Int, PoseLandmarkData> = mapOf(
        SquatRepCounter.LEFT_HIP to joint(SquatRepCounter.LEFT_HIP, 0f, hipY),
        SquatRepCounter.LEFT_KNEE to joint(SquatRepCounter.LEFT_KNEE, 0f, kneeY),
        SquatRepCounter.LEFT_ANKLE to joint(SquatRepCounter.LEFT_ANKLE, ankleX, ankleY)
    )

    private fun joint(type: Int, x: Float, y: Float) = PoseLandmarkData(
        type = type,
        name = "Joint $type",
        x = x,
        y = y,
        z = 0f,
        inFrameLikelihood = 0.99f
    )
}
