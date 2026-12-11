package android.ai.smartvisionaimlkitplayground.feature.smartreply.data.processor

import android.ai.smartvisionaimlkitplayground.core.utils.awaitResult
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.model.ChatMessage
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.model.SmartReplyResult
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.model.SmartReplyStatus
import com.google.mlkit.nl.smartreply.SmartReply
import com.google.mlkit.nl.smartreply.SmartReplyGenerator
import com.google.mlkit.nl.smartreply.SmartReplySuggestionResult
import com.google.mlkit.nl.smartreply.TextMessage
import javax.inject.Inject

/**
 * Wraps Google ML Kit's [SmartReplyGenerator] to generate up to 3 contextual
 * reply suggestions from chronological local/remote chat history.
 */
class SmartReplyProcessor @Inject constructor() {

    private var generator: SmartReplyGenerator? = null

    suspend fun suggestReplies(messages: List<ChatMessage>): SmartReplyResult {
        val client = getOrCreateGenerator()
        val conversation = messages.map { msg ->
            if (msg.isLocalUser) {
                TextMessage.createForLocalUser(msg.text, msg.timestampMillis)
            } else {
                TextMessage.createForRemoteUser(msg.text, msg.timestampMillis, msg.senderId)
            }
        }

        val result = client.suggestReplies(conversation).awaitResult()
        val status = when (result.status) {
            SmartReplySuggestionResult.STATUS_SUCCESS -> SmartReplyStatus.SUCCESS
            SmartReplySuggestionResult.STATUS_NOT_SUPPORTED_LANGUAGE -> SmartReplyStatus.NOT_SUPPORTED_LANGUAGE
            else -> SmartReplyStatus.NO_REPLY
        }

        return SmartReplyResult(
            suggestions = result.suggestions.map { it.text },
            status = status
        )
    }

    private fun getOrCreateGenerator(): SmartReplyGenerator {
        return generator ?: synchronized(this) {
            generator ?: SmartReply.getClient().also { generator = it }
        }
    }

    fun close() {
        runCatching { generator?.close() }
        generator = null
    }
}
