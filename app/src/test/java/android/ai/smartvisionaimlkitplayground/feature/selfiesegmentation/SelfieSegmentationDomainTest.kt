package android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation

import android.ai.smartvisionaimlkitplayground.core.base.isSuccess
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationEffectMode
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationMode
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.presentation.SelfieInputMode
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.presentation.SelfieSegmentationUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SelfieSegmentationDomainTest {

    @Test
    fun `all segmentation modes and effect modes have display names`() {
        assertEquals(2, SegmentationMode.entries.size)
        assertEquals(4, SegmentationEffectMode.entries.size)
        assertEquals("Stream Mode", SegmentationMode.STREAM.displayName)
        assertEquals("Green Screen", SegmentationEffectMode.GREEN_SCREEN.displayName)
    }

    @Test
    fun `default SelfieSegmentationUiState starts in live camera mask overlay mode`() {
        val state = SelfieSegmentationUiState()
        assertEquals(SelfieInputMode.LIVE_CAMERA, state.inputMode)
        assertEquals(SegmentationEffectMode.MASK_OVERLAY, state.effectMode)
        assertFalse(state.result.isSuccess)
    }
}
