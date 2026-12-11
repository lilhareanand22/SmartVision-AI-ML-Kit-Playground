package android.ai.smartvisionaimlkitplayground.feature.smartreply

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.model.ChatMessage
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.model.SmartReplyResult
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.model.SmartReplyStatus
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.repository.SmartReplyRepository
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.usecase.GenerateSmartRepliesUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GenerateSmartRepliesUseCaseTest {

    @Test
    fun `empty conversation returns Idle without invoking repository`() = runBlocking {
        val fakeRepo = FakeSmartReplyRepository()
        val useCase = GenerateSmartRepliesUseCase(fakeRepo)

        val result = useCase(emptyList())
        assertTrue(result is MlKitResult.Idle)
        assertEquals(0, fakeRepo.callCount)
    }

    @Test
    fun `conversation longer than 10 messages passes only the latest 10 to repository`() = runBlocking {
        val fakeRepo = FakeSmartReplyRepository()
        val useCase = GenerateSmartRepliesUseCase(fakeRepo)

        val messages = (1..15).map { idx ->
            ChatMessage(
                id = "$idx",
                text = "Message $idx",
                timestampMillis = idx.toLong(),
                isLocalUser = idx % 2 == 0
            )
        }

        val result = useCase(messages)
        assertTrue(result is MlKitResult.Success)
        assertEquals(10, fakeRepo.lastMessages.size)
        assertEquals("Message 6", fakeRepo.lastMessages.first().text)
        assertEquals("Message 15", fakeRepo.lastMessages.last().text)

        useCase.release()
        assertTrue(fakeRepo.closed)
    }

    private class FakeSmartReplyRepository : SmartReplyRepository {
        var callCount = 0
        var lastMessages: List<ChatMessage> = emptyList()
        var closed = false

        override suspend fun suggestReplies(messages: List<ChatMessage>): MlKitResult<SmartReplyResult> {
            callCount++
            lastMessages = messages
            return MlKitResult.Success(
                SmartReplyResult(
                    suggestions = listOf("Sounds good!", "On my way", "See you soon"),
                    status = SmartReplyStatus.SUCCESS
                )
            )
        }

        override fun close() {
            closed = true
        }
    }
}
