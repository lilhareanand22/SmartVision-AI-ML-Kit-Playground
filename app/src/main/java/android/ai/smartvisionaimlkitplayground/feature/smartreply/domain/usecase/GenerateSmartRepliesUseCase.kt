package android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.usecase

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.model.ChatMessage
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.model.SmartReplyResult
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.repository.SmartReplyRepository
import javax.inject.Inject

class GenerateSmartRepliesUseCase @Inject constructor(
    private val repository: SmartReplyRepository
) {
    suspend operator fun invoke(messages: List<ChatMessage>): MlKitResult<SmartReplyResult> {
        if (messages.isEmpty()) return MlKitResult.Idle
        // ML Kit Smart Reply uses the most recent 10 messages in chronological order
        return repository.suggestReplies(messages.takeLast(10))
    }

    fun release() {
        repository.close()
    }
}
