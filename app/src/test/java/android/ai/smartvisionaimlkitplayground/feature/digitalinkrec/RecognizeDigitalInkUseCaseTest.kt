package android.ai.smartvisionaimlkitplayground.feature.digitalinkrec

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.DigitalInkResult
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkCandidate
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkPoint
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkRecognitionLanguage
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.model.InkStroke
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.repository.DigitalInkRepository
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.usecase.RecognizeDigitalInkUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecognizeDigitalInkUseCaseTest {

    @Test
    fun `empty strokes returns Idle without calling repository`() = runBlocking {
        val fakeRepo = FakeDigitalInkRepository()
        val useCase = RecognizeDigitalInkUseCase(fakeRepo)

        val result = useCase(emptyList(), "en-US")
        assertTrue(result is MlKitResult.Idle)
        assertEquals(0, fakeRepo.recognizeCalls)
    }

    @Test
    fun `non-empty strokes delegates recognition with writing area and release`() = runBlocking {
        val fakeRepo = FakeDigitalInkRepository()
        val useCase = RecognizeDigitalInkUseCase(fakeRepo)

        val strokes = listOf(
            InkStroke(
                listOf(
                    InkPoint(10f, 20f, 1000L),
                    InkPoint(50f, 60f, 1020L)
                )
            )
        )

        val result = useCase(strokes, "en-US", 800f, 600f)
        assertTrue(result is MlKitResult.Success)
        val data = (result as MlKitResult.Success).data
        assertEquals("Hello", data.candidates.first().text)
        assertEquals(800f, fakeRepo.lastWidth, 0.1f)

        useCase.release()
        assertTrue(fakeRepo.closed)
    }

    private class FakeDigitalInkRepository : DigitalInkRepository {
        var recognizeCalls = 0
        var lastWidth = 0f
        var closed = false

        override suspend fun getSupportedLanguages(): List<InkRecognitionLanguage> = listOf(
            InkRecognitionLanguage("en-US", "English (US)", isDownloaded = true)
        )

        override suspend fun recognize(
            strokes: List<InkStroke>,
            languageTag: String,
            writingAreaWidth: Float,
            writingAreaHeight: Float
        ): MlKitResult<DigitalInkResult> {
            recognizeCalls++
            lastWidth = writingAreaWidth
            return MlKitResult.Success(
                DigitalInkResult(
                    candidates = listOf(InkCandidate("Hello", 0.95f), InkCandidate("Hallo", 0.4f)),
                    languageTag = languageTag
                )
            )
        }

        override fun close() {
            closed = true
        }
    }
}
