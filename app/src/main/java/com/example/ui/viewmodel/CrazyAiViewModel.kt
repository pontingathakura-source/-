package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.CrazyAiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: String = System.currentTimeMillis().toString(),
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class CrazyAiViewModel : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                isUser = false,
                text = "Hello! 👋 I am Crazy AI, your personal assistant at Crazy Collection, Mathura.\nHow can I help you today?"
            )
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun sendMessage(prompt: String) {
        if (prompt.isBlank()) return

        val userMsg = ChatMessage(isUser = true, text = prompt.trim())
        _messages.value = _messages.value + userMsg
        _isLoading.value = true

        viewModelScope.launch {
            val response = CrazyAiService.getAiResponse(prompt.trim())
            val aiMsg = ChatMessage(isUser = false, text = response)
            _messages.value = _messages.value + aiMsg
            _isLoading.value = false
        }
    }

    fun sendQuickSuggestion(suggestion: String) {
        sendMessage(suggestion)
    }

    fun clearChat() {
        _messages.value = listOf(
            ChatMessage(
                isUser = false,
                text = "Chat cleared. I'm Crazy AI, how else can I assist you with shopping at Crazy Collection?"
            )
        )
    }
}
