package android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.model.ChatMessage
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.model.SmartReplyResult

interface SmartReplyRepository {
    suspend fun suggestReplies(messages: List<ChatMessage>): MlKitResult<SmartReplyResult>
    fun close()
}
