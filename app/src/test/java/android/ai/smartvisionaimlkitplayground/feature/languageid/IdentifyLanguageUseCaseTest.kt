package android.ai.smartvisionaimlkitplayground.feature.languageid

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.languageid.domain.model.IdentifiedLanguageInfo
import android.ai.smartvisionaimlkitplayground.feature.languageid.domain.model.LanguageIdResult
import android.ai.smartvisionaimlkitplayground.feature.languageid.domain.repository.LanguageIdRepository
import android.ai.smartvisionaimlkitplayground.feature.languageid.domain.usecase.IdentifyLanguageUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IdentifyLanguageUseCaseTest {

    @Test
    fun `blank text returns Idle without calling repository`() = runBlocking {
        val fakeRepo = FakeLanguageIdRepository()
        val useCase = IdentifyLanguageUseCase(fakeRepo)

        val result = useCase("   ")
        assertTrue(result is MlKitResult.Idle)
        assertEquals(0, fakeRepo.callCount)
    }

    @Test
    fun `non-blank text delegates to repository and returns identified language`() = runBlocking {
        val fakeRepo = FakeLanguageIdRepository()
        val useCase = IdentifyLanguageUseCase(fakeRepo)

        val result = useCase("Bonjour tout le monde", 0.4f)
        assertTrue(result is MlKitResult.Success)
        val data = (result as MlKitResult.Success).data
        assertEquals("fr", data.primaryLanguage?.languageCode)
        assertEquals(0.4f, fakeRepo.lastThreshold, 0.001f)

        useCase.release()
        assertTrue(fakeRepo.closed)
    }

    private class FakeLanguageIdRepository : LanguageIdRepository {
        var callCount = 0
        var lastThreshold = 0f
        var closed = false

        override suspend fun identifyLanguage(
            text: String,
            confidenceThreshold: Float
        ): MlKitResult<LanguageIdResult> {
            callCount++
            lastThreshold = confidenceThreshold
            val fr = IdentifiedLanguageInfo("fr", "French", 0.96f)
            return MlKitResult.Success(
                LanguageIdResult(
                    inputText = text,
                    primaryLanguage = fr,
                    possibleLanguages = listOf(fr),
                    confidenceThreshold = confidenceThreshold
                )
            )
        }

        override fun close() {
            closed = true
        }
    }
}
