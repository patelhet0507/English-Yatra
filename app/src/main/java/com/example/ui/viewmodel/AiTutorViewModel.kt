package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.formatAiUserError
import com.example.data.repository.GeminiTutorRepository
import com.example.data.repository.TranslationEvaluation
import com.example.data.repository.TutorChatMessage
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "AiTutorViewModel"

sealed interface EvalUiState {
    data object Idle : EvalUiState
    data object Loading : EvalUiState
    data class Success(val result: TranslationEvaluation) : EvalUiState
    data class Error(val message: String) : EvalUiState
}

class AiTutorViewModel(
    private val repo: GeminiTutorRepository = GeminiTutorRepository()
) : ViewModel() {

    private val _gujaratiMode = MutableStateFlow(true)
    val gujaratiMode: StateFlow<Boolean> = _gujaratiMode.asStateFlow()

    private val _messages = MutableStateFlow(
        listOf(
            TutorChatMessage(
                id = "welcome",
                isUser = false,
                text = "નમસ્તે! હું મિત્ર છું — તમારો AI અંગ્રેજી શિક્ષક. મને ગુજરાતી કે અંગ્રેજીમાં કોઈ પણ પ્રશ્ન પૂછો, અથવા તમારું વાક્ય સુધરાવો!\n\nHello! Ask me any grammar question or try writing an English sentence."
            )
        )
    )
    val messages: StateFlow<List<TutorChatMessage>> = _messages.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _lastFailedMessage = MutableStateFlow<String?>(null)
    val lastFailedMessage: StateFlow<String?> = _lastFailedMessage.asStateFlow()

    private val _evalState = MutableStateFlow<EvalUiState>(EvalUiState.Idle)
    val evalState: StateFlow<EvalUiState> = _evalState.asStateFlow()

    private val _speakingFeedback = MutableStateFlow<String?>(null)
    val speakingFeedback: StateFlow<String?> = _speakingFeedback.asStateFlow()

    private val _speakingLoading = MutableStateFlow(false)
    val speakingLoading: StateFlow<Boolean> = _speakingLoading.asStateFlow()

    private val history = mutableListOf<Content>()

    fun toggleMode(gujaratiSupported: Boolean) {
        _gujaratiMode.value = gujaratiSupported
    }

    fun clearChatError() {
        _chatError.value = null
    }

    fun retryLastMessage() {
        val pending = _lastFailedMessage.value ?: return
        sendMessage(pending)
    }

    fun sendMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _isSending.value) return
        _chatError.value = null
        _lastFailedMessage.value = null
        _isSending.value = true

        val userMsg = TutorChatMessage(UUID.randomUUID().toString(), true, trimmed)
        val botId = UUID.randomUUID().toString()
        val placeholderBot = TutorChatMessage(botId, false, "", isStreaming = true)
        _messages.value = _messages.value + userMsg + placeholderBot

        viewModelScope.launch {
            try {
                val reply = repo.sendChatStream(
                    history = history.toList(),
                    userMessage = trimmed,
                    gujaratiMode = _gujaratiMode.value
                ) { partial ->
                    _messages.value = _messages.value.map {
                        if (it.id == botId) it.copy(text = partial, isStreaming = true) else it
                    }
                }
                if (reply.isNotBlank()) {
                    history.add(content("user") { text(trimmed) })
                    history.add(content("model") { text(reply) })
                    _messages.value = _messages.value.map {
                        if (it.id == botId) it.copy(text = reply, isStreaming = false) else it
                    }
                } else {
                    _messages.value = _messages.value.filterNot { it.id == botId }
                    _lastFailedMessage.value = trimmed
                    _chatError.value = "Tutor returned an empty response. Please try again."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Tutor chat timed out", e)
                _messages.value = _messages.value.filterNot { it.id == botId }
                _lastFailedMessage.value = trimmed
                _chatError.value = "Response timed out. Please check your connection and try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tutor chat failed", e)
                _messages.value = _messages.value.filterNot { it.id == botId }
                _lastFailedMessage.value = trimmed
                _chatError.value = formatAiUserError(e, fallback = "AI Tutor could not respond right now.")
            } finally {
                _isSending.value = false
            }
        }
    }

    fun evaluateTranslation(gujaratiSentence: String, attempt: String) {
        val clean = attempt.trim()
        if (clean.isEmpty()) return
        _evalState.value = EvalUiState.Loading
        viewModelScope.launch {
            try {
                val res = repo.evaluateTranslation(gujaratiSentence, clean)
                _evalState.value = EvalUiState.Success(res)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Translation eval timed out", e)
                _evalState.value = EvalUiState.Error("Evaluation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Translation eval failed", e)
                _evalState.value = EvalUiState.Error(
                    formatAiUserError(e, fallback = "Could not evaluate translation.")
                )
            }
        }
    }

    fun resetEval() {
        _evalState.value = EvalUiState.Idle
    }

    fun getSpeakingFeedback(target: String, spoken: String) {
        _speakingLoading.value = true
        _speakingFeedback.value = null
        viewModelScope.launch {
            try {
                _speakingFeedback.value = repo.reviewSpokenSentence(target, spoken)
            } catch (e: TimeoutCancellationException) {
                _speakingFeedback.value = "Feedback timed out. Please retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Speaking feedback failed", e)
                _speakingFeedback.value = formatAiUserError(e, fallback = "AI feedback unavailable right now.")
            } finally {
                _speakingLoading.value = false
            }
        }
    }
}
