package com.example.whatsapp.presentation.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.whatsapp.data.ai.GroqApiService
import com.example.whatsapp.models.Message
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AiChatViewModel @Inject constructor() : ViewModel() {

    private val _messages = MutableStateFlow<List<Pair<String, Message>>>(emptyList())
    val messages = _messages.asStateFlow()

    private val _isTyping = MutableStateFlow(false)
    val isTyping = _isTyping.asStateFlow()

    private var messageIdCounter = 0

    fun sendMessage(messageText: String) {
        if (messageText.isBlank()) return

        val userMessage = Message(
            senderPhoneNumber = "user",
            message = messageText,
            timestamp = System.currentTimeMillis()
        )
        _messages.value = _messages.value + ("user_${messageIdCounter++}" to userMessage)
        _isTyping.value = true

        viewModelScope.launch {
            val result = GroqApiService.sendMessage(
                userMessage = messageText,
                conversationHistory = _messages.value
            )

            _isTyping.value = false

            result.onSuccess { aiResponse ->
                addAiMessage(aiResponse)
            }.onFailure { error ->
                val msg = error.message ?: ""
                val friendlyMessage = when {
                    msg.contains("not configured", ignoreCase = true) ->
                        "مفتاح Groq API غير مهيأ بعد. يرجى إضافة GROQ_API_KEY في لوحة الأسرار."
                    msg.contains("401") ->
                        "مفتاح API غير صالح. يرجى التحقق منه في لوحة تحكم Groq."
                    msg.contains("network", ignoreCase = true) ->
                        "لا يوجد اتصال بالإنترنت."
                    msg.contains("timeout", ignoreCase = true) ->
                        "انتهت مهلة الطلب. يرجى المحاولة مجدداً."
                    else ->
                        "عذراً، المساعد الذكي غير متاح حالياً."
                }
                addAiMessage(friendlyMessage)
            }
        }
    }

    private fun addAiMessage(messageText: String) {
        val aiMessage = Message(
            senderPhoneNumber = "ai",
            message = messageText,
            timestamp = System.currentTimeMillis()
        )
        _messages.value = _messages.value + ("ai_${messageIdCounter++}" to aiMessage)
    }

    fun clearMessages() {
        _messages.value = emptyList()
        _isTyping.value = false
        messageIdCounter = 0
    }
}