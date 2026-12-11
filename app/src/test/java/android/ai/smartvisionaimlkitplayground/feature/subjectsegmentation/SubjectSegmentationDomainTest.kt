package android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.isSuccess
import android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.domain.model.SegmentedSubject
import android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.domain.model.SubjectSegmentationResult
import android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.presentation.SubjectInputMode
import android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.presentation.SubjectSegmentationUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SubjectSegmentationDomainTest {

    @Test
    fun `subject segmentation result preserves subject count and bounds`() {
        val subjects = listOf(
            SegmentedSubject(index = 0, startX = 20, startY = 40, width = 120, height = 200, cutoutBitmap = null),
            SegmentedSubject(index = 1, startX = 180, startY = 60, width = 90, height = 150, cutoutBitmap = null)
        )
        val result = MlKitResult.Success(
            SubjectSegmentationResult(
                foregroundCutout = null,
                subjects = subjects
            )
        )

        assertTrue(result.isSuccess)
        assertEquals(2, result.data.subjectCount)
        assertEquals(120, result.data.subjects.first().width)
        assertEquals(180, result.data.subjects[1].startX)
    }

    @Test
    fun `default SubjectSegmentationUiState starts in gallery mode with combined cutout`() {
        val state = SubjectSegmentationUiState()
        assertEquals(SubjectInputMode.GALLERY, state.inputMode)
        assertNull(state.selectedSubjectIndex)
        assertFalse(state.result.isSuccess)
    }
}
