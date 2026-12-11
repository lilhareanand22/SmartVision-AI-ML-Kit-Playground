package android.ai.smartvisionaimlkitplayground.feature.smartreply.presentation

import android.ai.smartvisionaimlkitplayground.core.base.BaseViewModel
import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.model.ChatMessage
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.usecase.GenerateSmartRepliesUseCase
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class SmartReplyViewModel @Inject constructor(
    private val generateSmartRepliesUseCase: GenerateSmartRepliesUseCase
) : BaseViewModel<SmartReplyUiState, SmartReplyIntent, SmartReplyEffect>(
    initialState = SmartReplyUiState(messages = createDemoMessages())
) {
    init {
        refreshSuggestions(currentState.messages)
    }

    override fun handleIntent(intent: SmartReplyIntent) {
        when (intent) {
            is SmartReplyIntent.UpdateDraft -> {
                setState { copy(draftText = intent.text) }
            }

            is SmartReplyIntent.ToggleSenderRole -> {
                setState { copy(sendAsRemoteUser = !sendAsRemoteUser) }
            }

            is SmartReplyIntent.SendDraftMessage -> {
                val text = currentState.draftText.trim()
                if (text.isEmpty()) return
                appendMessage(
                    text = text,
                    isLocalUser = !currentState.sendAsRemoteUser
                )
                setState { copy(draftText = "") }
            }

            is SmartReplyIntent.TapSuggestion -> {
                appendMessage(
                    text = intent.suggestion,
                    isLocalUser = true
                )
            }

            is SmartReplyIntent.LoadDemoConversation -> {
                val demo = createDemoMessages()
                setState { copy(messages = demo, draftText = "", sendAsRemoteUser = true) }
                refreshSuggestions(demo)
            }

            is SmartReplyIntent.ClearConversation -> {
                setState { copy(messages = emptyList(), result = MlKitResult.Idle) }
            }
        }
    }

    private fun appendMessage(text: String, isLocalUser: Boolean) {
        val nextMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            text = text,
            timestampMillis = System.currentTimeMillis(),
            isLocalUser = isLocalUser
        )
        val updated = currentState.messages + nextMessage
        setState { copy(messages = updated) }
        refreshSuggestions(updated)
    }

    private fun refreshSuggestions(messages: List<ChatMessage>) {
        if (messages.isEmpty()) {
            setState { copy(result = MlKitResult.Idle) }
            return
        }
        viewModelScope.launch {
            val result = generateSmartRepliesUseCase(messages)
            setState { copy(result = result) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        generateSmartRepliesUseCase.release()
    }

    companion object {
        fun createDemoMessages(): List<ChatMessage> {
            val now = System.currentTimeMillis()
            return listOf(
                ChatMessage(
                    id = "demo_1",
                    text = "Hey! Are we still meeting for coffee at 5 PM?",
                    timestampMillis = now - 180_000L,
                    isLocalUser = false
                ),
                ChatMessage(
                    id = "demo_2",
                    text = "Yes, I am wrapping up work now.",
                    timestampMillis = now - 120_000L,
                    isLocalUser = true
                ),
                ChatMessage(
                    id = "demo_3",
                    text = "Awesome! Should I grab a table near the window?",
                    timestampMillis = now - 60_000L,
                    isLocalUser = false
                )
            )
        }
    }
}
