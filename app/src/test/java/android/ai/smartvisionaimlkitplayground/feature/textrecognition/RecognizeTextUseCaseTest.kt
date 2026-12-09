package android.ai.smartvisionaimlkitplayground.feature.textrecognition

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.getOrNull
import android.ai.smartvisionaimlkitplayground.core.base.isSuccess
import android.ai.smartvisionaimlkitplayground.core.base.map
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.RecognizedTextBlock
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.RecognizedTextElement
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.RecognizedTextLine
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.RecognizedTextResult
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.model.TextScript
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.presentation.TextInputMode
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.presentation.TextRecognitionUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TextRecognitionDomainTest {

    @Test
    fun `all five ML Kit text scripts have display names`() {
        assertEquals(5, TextScript.entries.size)
        assertEquals("Latin", TextScript.LATIN.displayName)
        assertEquals("Chinese", TextScript.CHINESE.displayName)
        assertEquals("Devanagari", TextScript.DEVANAGARI.displayName)
        assertEquals("Japanese", TextScript.JAPANESE.displayName)
        assertEquals("Korean", TextScript.KOREAN.displayName)
    }

    @Test
    fun `recognized text hierarchy preserves blocks lines and elements`() {
        val element = RecognizedTextElement(
            text = "SmartVision",
            boundingBox = null,
            confidence = 0.98f
        )
        val line = RecognizedTextLine(
            text = "SmartVision AI",
            boundingBox = null,
            confidence = 0.96f,
            recognizedLanguage = "en",
            elements = listOf(element)
        )
        val block = RecognizedTextBlock(
            text = "SmartVision AI",
            boundingBox = null,
            recognizedLanguage = "en",
            lines = listOf(line)
        )
        val result = RecognizedTextResult(
            fullText = "SmartVision AI",
            blocks = listOf(block),
            script = TextScript.LATIN
        )

        val wrapped: MlKitResult<RecognizedTextResult> = MlKitResult.Success(result)
        assertTrue(wrapped.isSuccess)
        assertEquals("SmartVision AI", wrapped.getOrNull()?.fullText)
        assertEquals(1, wrapped.map { it.blocks.size }.getOrNull())
        assertEquals("SmartVision", result.blocks.first().lines.first().elements.first().text)
    }

    @Test
    fun `default TextRecognitionUiState starts in live camera Latin mode`() {
        val state = TextRecognitionUiState()
        assertEquals(TextInputMode.LIVE_CAMERA, state.inputMode)
        assertEquals(TextScript.LATIN, state.selectedScript)
        assertTrue(state.showBoundingBoxes)
        assertFalse(state.result.isSuccess)
    }
}
