package android.ai.smartvisionaimlkitplayground.feature.smartreply.presentation

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.UiEffect
import android.ai.smartvisionaimlkitplayground.core.base.UiIntent
import android.ai.smartvisionaimlkitplayground.core.base.UiState
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.model.ChatMessage
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.model.SmartReplyResult

data class SmartReplyUiState(
    val messages: List<ChatMessage> = emptyList(),
    val draftText: String = "",
    val sendAsRemoteUser: Boolean = true,
    val result: MlKitResult<SmartReplyResult> = MlKitResult.Idle
) : UiState

sealed interface SmartReplyIntent : UiIntent {
    data class UpdateDraft(val text: String) : SmartReplyIntent
    data object ToggleSenderRole : SmartReplyIntent
    data object SendDraftMessage : SmartReplyIntent
    data class TapSuggestion(val suggestion: String) : SmartReplyIntent
    data object LoadDemoConversation : SmartReplyIntent
    data object ClearConversation : SmartReplyIntent
}

sealed interface SmartReplyEffect : UiEffect
