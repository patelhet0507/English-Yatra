package com.example.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.formatAiUserError
import com.example.data.repository.GeminiTutorRepository
import com.example.data.repository.MessagePolishResult
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface TextToolState {
    data object Idle : TextToolState
    data object Loading : TextToolState
    data class Success(val text: String) : TextToolState
    data class Error(val message: String) : TextToolState
}

sealed interface PolishUiState {
    data object Idle : PolishUiState
    data object Loading : PolishUiState
    data class Success(val result: MessagePolishResult) : PolishUiState
    data class Error(val message: String) : PolishUiState
}

data class RoleplayMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val coachTip: String = ""
)

class SmartToolsViewModel(
    private val repo: GeminiTutorRepository = GeminiTutorRepository()
) : ViewModel() {

    private val _photoState = MutableStateFlow<TextToolState>(TextToolState.Idle)
    val photoState: StateFlow<TextToolState> = _photoState.asStateFlow()

    private val _polishState = MutableStateFlow<PolishUiState>(PolishUiState.Idle)
    val polishState: StateFlow<PolishUiState> = _polishState.asStateFlow()

    private val _roleplayMessages = MutableStateFlow<List<RoleplayMessage>>(emptyList())
    val roleplayMessages: StateFlow<List<RoleplayMessage>> = _roleplayMessages.asStateFlow()

    private val _roleplayLoading = MutableStateFlow(false)
    val roleplayLoading: StateFlow<Boolean> = _roleplayLoading.asStateFlow()

    private val _roleplayError = MutableStateFlow<String?>(null)
    val roleplayError: StateFlow<String?> = _roleplayError.asStateFlow()

    fun analyzePhoto(bitmap: Bitmap, question: String) {
        viewModelScope.launch {
            _photoState.value = TextToolState.Loading
            try {
                val reply = repo.analyzePhoto(bitmap, question)
                _photoState.value = TextToolState.Success(reply)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _photoState.value = TextToolState.Error(
                    formatAiUserError(e, fallback = "Could not analyze image.")
                )
            }
        }
    }

    fun resetPhoto() {
        _photoState.value = TextToolState.Idle
    }

    fun polishMessage(kind: String, tone: String, rawDraft: String) {
        if (rawDraft.isBlank()) return
        viewModelScope.launch {
            _polishState.value = PolishUiState.Loading
            try {
                val result = repo.polishMessage(kind, tone, rawDraft)
                _polishState.value = PolishUiState.Success(result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _polishState.value = PolishUiState.Error(
                    formatAiUserError(e, fallback = "Could not polish message.")
                )
            }
        }
    }

    fun resetPolish() {
        _polishState.value = PolishUiState.Idle
    }

    fun startRoleplay(openingLine: String, openingGu: String) {
        _roleplayError.value = null
        _roleplayMessages.value = listOf(
            RoleplayMessage(isUser = false, text = openingLine, coachTip = "અર્થ: $openingGu")
        )
    }

    fun sendRoleplayTurn(partnerRole: String, userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _roleplayLoading.value) return
        val history: List<Content> = _roleplayMessages.value.map { msg ->
            content(role = if (msg.isUser) "user" else "model") { text(msg.text) }
        }
        _roleplayMessages.value = _roleplayMessages.value + RoleplayMessage(isUser = true, text = trimmed)
        _roleplayLoading.value = true
        _roleplayError.value = null

        viewModelScope.launch {
            try {
                val raw = repo.sendRoleplayTurn(partnerRole, history, trimmed)
                val parts = raw.split("---", limit = 2)
                val dialogue = parts.getOrNull(0)?.trim().orEmpty().ifBlank { raw.trim() }
                val tip = parts.getOrNull(1)?.trim().orEmpty()
                _roleplayMessages.value = _roleplayMessages.value + RoleplayMessage(
                    isUser = false,
                    text = dialogue,
                    coachTip = tip
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _roleplayError.value = formatAiUserError(e, fallback = "Could not get AI response.")
            } finally {
                _roleplayLoading.value = false
            }
        }
    }
}
