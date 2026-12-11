package android.ai.smartvisionaimlkitplayground.feature.imagelabeling

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.isSuccess
import android.ai.smartvisionaimlkitplayground.feature.imagelabeling.domain.model.DetectedLabel
import android.ai.smartvisionaimlkitplayground.feature.imagelabeling.domain.model.ImageLabelingResult
import android.ai.smartvisionaimlkitplayground.feature.imagelabeling.presentation.ImageLabelingUiState
import android.ai.smartvisionaimlkitplayground.feature.imagelabeling.presentation.LabelInputMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageLabelingDomainTest {

    @Test
    fun `image labeling result preserves labels and confidence threshold`() {
        val labels = listOf(
            DetectedLabel(text = "Dog", confidence = 0.94f, index = 12),
            DetectedLabel(text = "Pet", confidence = 0.87f, index = 45)
        )
        val result = MlKitResult.Success(
            ImageLabelingResult(
                labels = labels,
                confidenceThreshold = 0.5f
            )
        )

        assertTrue(result.isSuccess)
        assertEquals(2, result.data.labels.size)
        assertEquals("Dog", result.data.labels.first().text)
        assertEquals(0.94f, result.data.labels.first().confidence, 0.001f)
    }

    @Test
    fun `default ImageLabelingUiState starts in live camera mode with 50 percent threshold`() {
        val state = ImageLabelingUiState()
        assertEquals(LabelInputMode.LIVE_CAMERA, state.inputMode)
        assertEquals(0.5f, state.confidenceThreshold, 0.001f)
        assertFalse(state.result.isSuccess)
    }
}
