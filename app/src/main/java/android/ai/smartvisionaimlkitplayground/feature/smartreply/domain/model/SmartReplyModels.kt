package android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.model

data class ChatMessage(
    val id: String,
    val text: String,
    val timestampMillis: Long,
    val isLocalUser: Boolean,
    val senderId: String = if (isLocalUser) "local_user" else "remote_user"
)

enum class SmartReplyStatus {
    SUCCESS,
    NOT_SUPPORTED_LANGUAGE,
    NO_REPLY
}

data class SmartReplyResult(
    val suggestions: List<String>,
    val status: SmartReplyStatus
)
