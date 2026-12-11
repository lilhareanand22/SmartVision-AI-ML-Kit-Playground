package android.ai.smartvisionaimlkitplayground.feature.entityextraction

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.model.EntityExtractionResult
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.model.ExtractedEntityInfo
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.model.ExtractedEntityType
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.repository.EntityExtractionRepository
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.usecase.ExtractEntitiesUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtractEntitiesUseCaseTest {

    @Test
    fun `blank input returns Idle without invoking repository`() = runBlocking {
        val fakeRepo = FakeEntityExtractionRepository()
        val useCase = ExtractEntitiesUseCase(fakeRepo)

        val result = useCase("   ")
        assertTrue(result is MlKitResult.Idle)
        assertEquals(0, fakeRepo.calls)
    }

    @Test
    fun `non-blank input delegates extraction and release to repository`() = runBlocking {
        val fakeRepo = FakeEntityExtractionRepository()
        val useCase = ExtractEntitiesUseCase(fakeRepo)

        val result = useCase("Flight AA102 at 9:30 AM")
        assertTrue(result is MlKitResult.Success)
        val entities = (result as MlKitResult.Success).data.entities
        assertEquals(1, entities.size)
        assertEquals(ExtractedEntityType.FLIGHT_NUMBER, entities.first().type)

        useCase.release()
        assertTrue(fakeRepo.closed)
    }

    private class FakeEntityExtractionRepository : EntityExtractionRepository {
        var calls = 0
        var closed = false

        override suspend fun extractEntities(text: String): MlKitResult<EntityExtractionResult> {
            calls++
            return MlKitResult.Success(
                EntityExtractionResult(
                    sourceText = text,
                    entities = listOf(
                        ExtractedEntityInfo(
                            annotatedText = "AA102",
                            start = 7,
                            end = 12,
                            type = ExtractedEntityType.FLIGHT_NUMBER,
                            typeLabel = "Flight Number",
                            details = "Airline: AA • Flight #102"
                        )
                    )
                )
            )
        }

        override fun close() {
            closed = true
        }
    }
}
