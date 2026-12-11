package android.ai.smartvisionaimlkitplayground.feature.objectdetection

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.isSuccess
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.model.DetectedObjectInfo
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.model.ObjectDetectionConfig
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.model.ObjectDetectionResult
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.model.ObjectLabel
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.presentation.ObjectDetectionUiState
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.presentation.ObjectInputMode
import android.graphics.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ObjectDetectionDomainTest {

    @Test
    fun `object detection result preserves trackingId labels and config`() {
        val obj = DetectedObjectInfo(
            trackingId = 7,
            boundingBox = Rect(),
            labels = listOf(ObjectLabel(text = "Food", confidence = 0.89f, index = 1))
        )
        val config = ObjectDetectionConfig(
            isStreamMode = true,
            enableMultipleObjects = true,
            enableClassification = true
        )
        val result = MlKitResult.Success(ObjectDetectionResult(listOf(obj), config))

        assertTrue(result.isSuccess)
        assertEquals(7, result.data.objects.first().trackingId)
        assertEquals("Food", result.data.objects.first().labels.first().text)
        assertTrue(result.data.config.isStreamMode)
    }

    @Test
    fun `default ObjectDetectionUiState enables multi-object and classification in live mode`() {
        val state = ObjectDetectionUiState()
        assertEquals(ObjectInputMode.LIVE_CAMERA, state.inputMode)
        assertTrue(state.enableMultipleObjects)
        assertTrue(state.enableClassification)
        assertFalse(state.result.isSuccess)
    }
}
