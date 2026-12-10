package android.ai.smartvisionaimlkitplayground.feature.facedetection

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.isSuccess
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.DetectedFace
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FaceContourGroup
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FaceDetectionResult
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FaceLandmarkPoint
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FacePerformanceMode
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.model.FacePoint
import android.ai.smartvisionaimlkitplayground.feature.facedetection.presentation.FaceDetectionUiState
import android.ai.smartvisionaimlkitplayground.feature.facedetection.presentation.FaceInputMode
import android.graphics.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FaceDetectionDomainTest {

    @Test
    fun `face detection result preserves expressions landmarks and contours`() {
        val face = DetectedFace(
            trackingId = 42,
            boundingBox = Rect(),
            headEulerAngleX = 2.5f,
            headEulerAngleY = -4.0f,
            headEulerAngleZ = 1.0f,
            smilingProbability = 0.92f,
            leftEyeOpenProbability = 0.99f,
            rightEyeOpenProbability = 0.98f,
            landmarks = listOf(FaceLandmarkPoint("Left Eye", FacePoint(100f, 120f))),
            contours = listOf(FaceContourGroup("Face Oval", listOf(FacePoint(50f, 50f), FacePoint(60f, 60f))))
        )
        val result = MlKitResult.Success(
            FaceDetectionResult(
                faces = listOf(face),
                performanceMode = FacePerformanceMode.ACCURATE
            )
        )

        assertTrue(result.isSuccess)
        assertEquals(42, result.data.faces.first().trackingId)
        assertEquals(0.92f, result.data.faces.first().smilingProbability)
        assertEquals(1, result.data.faces.first().landmarks.size)
        assertEquals(2, result.data.faces.first().contours.first().points.size)
    }

    @Test
    fun `default FaceDetectionUiState starts in live camera fast mode with overlays enabled`() {
        val state = FaceDetectionUiState()
        assertEquals(FaceInputMode.LIVE_CAMERA, state.inputMode)
        assertEquals(FacePerformanceMode.FAST, state.performanceMode)
        assertTrue(state.showLandmarks)
        assertTrue(state.showContours)
        assertFalse(state.result.isSuccess)
    }
}
