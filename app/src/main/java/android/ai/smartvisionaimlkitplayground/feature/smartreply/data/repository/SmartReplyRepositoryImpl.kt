package android.ai.smartvisionaimlkitplayground.feature.smartreply.data.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.di.DefaultDispatcher
import android.ai.smartvisionaimlkitplayground.feature.smartreply.data.processor.SmartReplyProcessor
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.model.ChatMessage
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.model.SmartReplyResult
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.repository.SmartReplyRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SmartReplyRepositoryImpl @Inject constructor(
    private val processor: SmartReplyProcessor,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : SmartReplyRepository {

    override suspend fun suggestReplies(messages: List<ChatMessage>): MlKitResult<SmartReplyResult> =
        withContext(defaultDispatcher) {
            try {
                val result = processor.suggestReplies(messages)
                MlKitResult.Success(result)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                MlKitResult.Error(
                    exception = e,
                    message = e.localizedMessage ?: "Smart Reply generation failed."
                )
            }
        }

    override fun close() {
        processor.close()
    }
}
