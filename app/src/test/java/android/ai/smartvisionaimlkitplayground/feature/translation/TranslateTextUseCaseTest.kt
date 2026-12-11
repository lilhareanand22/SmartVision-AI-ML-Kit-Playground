package android.ai.smartvisionaimlkitplayground.feature.translation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.model.TranslationLanguage
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.model.TranslationResult
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.repository.TranslationRepository
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.usecase.TranslateTextUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslateTextUseCaseTest {

    @Test
    fun `blank input returns Idle without invoking repository`() = runBlocking {
        val fakeRepo = FakeTranslationRepository()
        val useCase = TranslateTextUseCase(fakeRepo)

        val result = useCase("  ", "en", "es")
        assertTrue(result is MlKitResult.Idle)
        assertEquals(0, fakeRepo.translateCalls)
    }

    @Test
    fun `non-blank input delegates translation and model management to repository`() = runBlocking {
        val fakeRepo = FakeTranslationRepository()
        val useCase = TranslateTextUseCase(fakeRepo)

        val result = useCase("Hello", "en", "es")
        assertTrue(result is MlKitResult.Success)
        assertEquals("Hola", (result as MlKitResult.Success).data.translatedText)

        assertTrue(useCase.downloadModel("es") is MlKitResult.Success)
        assertEquals(1, fakeRepo.downloadedModels.size)

        assertTrue(useCase.deleteModel("es") is MlKitResult.Success)
        assertEquals(0, fakeRepo.downloadedModels.size)

        useCase.release()
        assertTrue(fakeRepo.closed)
    }

    private class FakeTranslationRepository : TranslationRepository {
        var translateCalls = 0
        var closed = false
        val downloadedModels = mutableSetOf<String>()

        override suspend fun getSupportedLanguages(): List<TranslationLanguage> = listOf(
            TranslationLanguage("en", "English", isDownloaded = true),
            TranslationLanguage("es", "Spanish", isDownloaded = "es" in downloadedModels)
        )

        override suspend fun downloadModel(languageCode: String): MlKitResult<Unit> {
            downloadedModels.add(languageCode)
            return MlKitResult.Success(Unit)
        }

        override suspend fun deleteModel(languageCode: String): MlKitResult<Unit> {
            downloadedModels.remove(languageCode)
            return MlKitResult.Success(Unit)
        }

        override suspend fun translate(
            text: String,
            sourceCode: String,
            targetCode: String
        ): MlKitResult<TranslationResult> {
            translateCalls++
            return MlKitResult.Success(
                TranslationResult(
                    sourceText = text,
                    translatedText = "Hola",
                    sourceLanguageCode = sourceCode,
                    targetLanguageCode = targetCode
                )
            )
        }

        override fun close() {
            closed = true
        }
    }
}
