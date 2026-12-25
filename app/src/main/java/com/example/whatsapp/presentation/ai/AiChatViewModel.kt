package com.example.whatsapp.presentation.ai

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.whatsapp.R
import com.example.whatsapp.models.Message
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

private const val TAG = "AiChatViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

@HiltViewModel
class AiChatViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val systemPrompt = content {
        text(
            "أنت مساعد ذكي ومفيد داخل تطبيق محادثة واتساب. " +
                "أجب دائماً بوضوح وإيجاز وباللغة العربية ما لم يطلب المستخدم لغة أخرى."
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen rejects ThinkingLevel.MINIMAL with HTTP 400; LOW minimizes latency safely.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val _messages = MutableStateFlow<List<Pair<String, Message>>>(emptyList())
    val messages = _messages.asStateFlow()

    private val _isTyping = MutableStateFlow(false)
    val isTyping = _isTyping.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    private val conversationHistory = mutableListOf<Content>()
    private var messageIdCounter = 0
    private var activeJob: Job? = null

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun sendMessage(messageText: String) {
        val trimmed = messageText.trim()
        if (trimmed.isEmpty()) return

        _errorMessage.value = null
        val userMessage = Message(
            senderPhoneNumber = "user",
            message = trimmed,
            timestamp = System.currentTimeMillis()
        )
        _messages.value = _messages.value + ("user_${messageIdCounter++}" to userMessage)
        _isTyping.value = true

        val streamingBubbleId = "ai_${messageIdCounter++}"
        val historySnapshot = conversationHistory.toList()

        activeJob?.cancel()
        activeJob = viewModelScope.launch {
            try {
                val replyText = runWithFallback { model ->
                    val chat = model.startChat(history = historySnapshot)
                    val accumulatedText = StringBuilder()
                    chat.sendMessageStream(trimmed).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulatedText.append(delta)
                            _isTyping.value = false
                            upsertAiMessage(streamingBubbleId, accumulatedText.toString())
                        }
                    }
                    accumulatedText.toString()
                }

                _isTyping.value = false

                if (replyText.isNotBlank()) {
                    conversationHistory.add(content("user") { text(trimmed) })
                    conversationHistory.add(content("model") { text(replyText) })
                    upsertAiMessage(streamingBubbleId, replyText)
                } else {
                    removeMessage(streamingBubbleId)
                    _errorMessage.value = appContext.getString(R.string.ai_error_empty)
                }
            } catch (e: TimeoutCancellationException) {
                _isTyping.value = false
                removeMessage(streamingBubbleId)
                Log.e(TAG, "Gemini chat timed out after fallback attempt", e)
                _errorMessage.value = appContext.getString(R.string.ai_error_timeout)
            } catch (e: CancellationException) {
                _isTyping.value = false
                throw e
            } catch (e: Exception) {
                _isTyping.value = false
                removeMessage(streamingBubbleId)
                Log.e(TAG, "Gemini chat generation failed", e)
                val detail = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: e.javaClass.simpleName
                _errorMessage.value = appContext.getString(R.string.ai_error_generic, detail)
            }
        }
    }

    private fun upsertAiMessage(id: String, text: String) {
        val current = _messages.value
        val existingIndex = current.indexOfFirst { it.first == id }
        val updatedMessage = Message(
            senderPhoneNumber = "ai",
            message = text,
            timestamp = if (existingIndex >= 0) current[existingIndex].second.timestamp else System.currentTimeMillis()
        )
        _messages.value = if (existingIndex >= 0) {
            current.toMutableList().apply { set(existingIndex, id to updatedMessage) }
        } else {
            current + (id to updatedMessage)
        }
    }

    private fun removeMessage(id: String) {
        _messages.value = _messages.value.filterNot { it.first == id }
    }

    fun dismissError() {
        _errorMessage.value = null
    }

    fun clearMessages() {
        activeJob?.cancel()
        activeJob = null
        _messages.value = emptyList()
        conversationHistory.clear()
        _isTyping.value = false
        _errorMessage.value = null
        messageIdCounter = 0
    }
}