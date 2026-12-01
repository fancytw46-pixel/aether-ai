package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiChatService
import com.example.data.ChatRepository
import com.example.model.AiModelOption
import com.example.model.AiPersona
import com.example.model.ChatMessage
import com.example.model.Conversation
import com.example.model.ThemePreference
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "ChatViewModel"
private const val STOP_TIMEOUT_MS = 5000L

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class ChatUiModel(
    val activeConversationId: String? = null,
    val inputText: String = "",
    val attachedImage: Bitmap? = null,
    val selectedPersona: AiPersona = AiPersona.BALANCED,
    val selectedModel: AiModelOption = AiModelOption.FLASH_3_8,
    val isGenerating: Boolean = false,
    val streamingText: String = "",
    val generationError: String? = null,
    val actionBannerMessage: String? = null,
    val editingMessageId: String? = null,
    val searchQuery: String = "",
    val themePreference: ThemePreference = ThemePreference.DARK
)

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModel(
    private val repository: ChatRepository,
    private val aiService: GeminiChatService,
    val currentUserId: String
) : ViewModel() {

    private val _uiModel = MutableStateFlow(ChatUiModel())
    val uiModel: StateFlow<ChatUiModel> = _uiModel.asStateFlow()

    private val _activeConversationId = MutableStateFlow<String?>(null)
    private var generationJob: Job? = null

    val conversationsState: StateFlow<UiState<List<Conversation>>> =
        repository.observeConversations(currentUserId)
            .map<List<Conversation>, UiState<List<Conversation>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing conversations", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load conversations."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val messagesState: StateFlow<UiState<List<ChatMessage>>> =
        _activeConversationId
            .flatMapLatest { convId ->
                if (convId.isNullOrBlank()) {
                    flowOf(UiState.Success(emptyList()))
                } else {
                    repository.observeMessages(currentUserId, convId)
                        .map<List<ChatMessage>, UiState<List<ChatMessage>>> { UiState.Success(it) }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val rootError = firestoreError ?: error
                            Log.w(TAG, "Error observing messages for $convId", rootError)
                            emit(UiState.Error(rootError.message ?: "Failed to load messages."))
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Success(emptyList())
            )

    fun updateInputText(text: String) {
        _uiModel.update { it.copy(inputText = text, generationError = null) }
    }

    fun attachImage(bitmap: Bitmap) {
        _uiModel.update { it.copy(attachedImage = bitmap, generationError = null) }
    }

    fun clearAttachedImage() {
        _uiModel.update { it.copy(attachedImage = null) }
    }

    fun updateSearchQuery(query: String) {
        _uiModel.update { it.copy(searchQuery = query) }
    }

    fun setThemePreference(preference: ThemePreference) {
        _uiModel.update { it.copy(themePreference = preference) }
    }

    fun dismissBanner() {
        _uiModel.update { it.copy(actionBannerMessage = null, generationError = null) }
    }

    fun startNewChat() {
        cancelActiveGeneration(savePartial = false)
        _activeConversationId.value = null
        _uiModel.update {
            it.copy(
                activeConversationId = null,
                inputText = "",
                attachedImage = null,
                editingMessageId = null,
                generationError = null,
                streamingText = "",
                isGenerating = false
            )
        }
    }

    fun selectConversation(conversation: Conversation) {
        if (conversation.id == _activeConversationId.value) return
        cancelActiveGeneration(savePartial = false)
        _activeConversationId.value = conversation.id
        _uiModel.update {
            it.copy(
                activeConversationId = conversation.id,
                selectedPersona = AiPersona.fromId(conversation.personaId),
                selectedModel = AiModelOption.fromId(conversation.modelId),
                inputText = "",
                attachedImage = null,
                editingMessageId = null,
                generationError = null,
                streamingText = "",
                isGenerating = false
            )
        }
    }

    fun selectPersona(persona: AiPersona) {
        _uiModel.update { it.copy(selectedPersona = persona) }
        val convId = _activeConversationId.value ?: return
        val model = _uiModel.value.selectedModel
        viewModelScope.launch {
            repository.updateConversationConfig(currentUserId, convId, persona, model)
                .onFailure { e ->
                    _uiModel.update { it.copy(actionBannerMessage = e.localizedMessage ?: "Failed to update mode.") }
                }
        }
    }

    fun selectModel(modelOption: AiModelOption) {
        _uiModel.update { it.copy(selectedModel = modelOption) }
        val convId = _activeConversationId.value ?: return
        val persona = _uiModel.value.selectedPersona
        viewModelScope.launch {
            repository.updateConversationConfig(currentUserId, convId, persona, modelOption)
                .onFailure { e ->
                    _uiModel.update { it.copy(actionBannerMessage = e.localizedMessage ?: "Failed to update model.") }
                }
        }
    }

    fun beginEditingMessage(message: ChatMessage) {
        if (!message.isUser || _uiModel.value.isGenerating) return
        _uiModel.update {
            it.copy(
                inputText = message.text,
                editingMessageId = message.id,
                attachedImage = null,
                generationError = null
            )
        }
    }

    fun cancelEditing() {
        _uiModel.update {
            it.copy(
                editingMessageId = null,
                inputText = ""
            )
        }
    }

    fun sendStarterPrompt(prompt: String) {
        if (_uiModel.value.isGenerating) return
        _uiModel.update { it.copy(inputText = prompt, generationError = null) }
        sendMessage()
    }

    fun sendMessage() {
        val snapshot = _uiModel.value
        if (snapshot.isGenerating) return

        val prompt = snapshot.inputText.trim()
        val image = snapshot.attachedImage
        if (prompt.isEmpty() && image == null) return

        val editingId = snapshot.editingMessageId
        if (editingId != null) {
            submitEditedPrompt(editingId, prompt)
            return
        }

        val existingConvId = _activeConversationId.value
        val existingMessages = (messagesState.value as? UiState.Success)?.data.orEmpty()
        val persona = snapshot.selectedPersona
        val modelOption = snapshot.selectedModel

        _uiModel.update {
            it.copy(
                inputText = "",
                attachedImage = null,
                isGenerating = true,
                streamingText = "",
                generationError = null
            )
        }

        generationJob = viewModelScope.launch {
            var activeConvId = existingConvId
            val isFirstTurn = existingConvId == null || existingMessages.isEmpty()

            if (activeConvId == null) {
                val initialTitle = prompt.replace("\n", " ").take(48).ifBlank { "Image Insight" }
                val createResult = repository.createConversationWithFirstMessage(
                    userId = currentUserId,
                    title = initialTitle,
                    persona = persona,
                    modelOption = modelOption,
                    firstMessageText = prompt,
                    hasImageAttachment = image != null
                )
                val createdPair = createResult.getOrElse { error ->
                    _uiModel.update {
                        it.copy(
                            isGenerating = false,
                            inputText = prompt,
                            attachedImage = image,
                            generationError = error.localizedMessage ?: "Could not save message."
                        )
                    }
                    return@launch
                }
                activeConvId = createdPair.first
                _activeConversationId.value = activeConvId
                _uiModel.update { it.copy(activeConversationId = activeConvId) }
            } else {
                val appendResult = repository.appendMessage(
                    userId = currentUserId,
                    conversationId = activeConvId,
                    role = ChatMessage.ROLE_USER,
                    text = prompt,
                    hasImageAttachment = image != null,
                    modelId = ""
                )
                appendResult.onFailure { error ->
                    _uiModel.update {
                        it.copy(
                            isGenerating = false,
                            inputText = prompt,
                            attachedImage = image,
                            generationError = error.localizedMessage ?: "Could not save message."
                        )
                    }
                    return@launch
                }
            }

            streamAndPersistAiTurn(
                conversationId = activeConvId,
                historyForModel = existingMessages,
                userPrompt = prompt,
                attachedImage = image,
                persona = persona,
                modelOption = modelOption,
                shouldAutoTitle = isFirstTurn
            )
        }
    }

    private fun submitEditedPrompt(editingMessageId: String, newPrompt: String) {
        val convId = _activeConversationId.value ?: return
        val currentMessages = (messagesState.value as? UiState.Success)?.data.orEmpty()
        val editIndex = currentMessages.indexOfFirst { it.id == editingMessageId }
        if (editIndex < 0) {
            _uiModel.update { it.copy(editingMessageId = null) }
            return
        }

        val persona = _uiModel.value.selectedPersona
        val modelOption = _uiModel.value.selectedModel
        val messagesToDelete = currentMessages.drop(editIndex + 1).map { it.id }
        val priorHistory = currentMessages.take(editIndex)

        _uiModel.update {
            it.copy(
                inputText = "",
                editingMessageId = null,
                isGenerating = true,
                streamingText = "",
                generationError = null
            )
        }

        generationJob = viewModelScope.launch {
            repository.updateMessageText(
                userId = currentUserId,
                conversationId = convId,
                messageId = editingMessageId,
                newText = newPrompt,
                modelId = ""
            ).onFailure { error ->
                _uiModel.update {
                    it.copy(
                        isGenerating = false,
                        generationError = error.localizedMessage ?: "Failed to update message."
                    )
                }
                return@launch
            }

            if (messagesToDelete.isNotEmpty()) {
                repository.deleteMessagesAndRefreshSummary(
                    userId = currentUserId,
                    conversationId = convId,
                    messageIdsToDelete = messagesToDelete,
                    newLastPreview = newPrompt,
                    newMessageCount = (editIndex + 1).toLong()
                )
            }

            streamAndPersistAiTurn(
                conversationId = convId,
                historyForModel = priorHistory,
                userPrompt = newPrompt,
                attachedImage = null,
                persona = persona,
                modelOption = modelOption,
                shouldAutoTitle = editIndex == 0
            )
        }
    }

    fun regenerateLastResponse() {
        if (_uiModel.value.isGenerating) return
        val convId = _activeConversationId.value ?: return
        val currentMessages = (messagesState.value as? UiState.Success)?.data.orEmpty()
        if (currentMessages.isEmpty()) return

        val lastUserIndex = currentMessages.indexOfLast { it.isUser }
        if (lastUserIndex < 0) return

        val lastUserMessage = currentMessages[lastUserIndex]
        val trailingIds = currentMessages.drop(lastUserIndex + 1).map { it.id }
        val priorHistory = currentMessages.take(lastUserIndex)
        val persona = _uiModel.value.selectedPersona
        val modelOption = _uiModel.value.selectedModel

        _uiModel.update {
            it.copy(
                isGenerating = true,
                streamingText = "",
                generationError = null
            )
        }

        generationJob = viewModelScope.launch {
            if (trailingIds.isNotEmpty()) {
                repository.deleteMessagesAndRefreshSummary(
                    userId = currentUserId,
                    conversationId = convId,
                    messageIdsToDelete = trailingIds,
                    newLastPreview = lastUserMessage.text,
                    newMessageCount = (lastUserIndex + 1).toLong()
                ).onFailure { error ->
                    _uiModel.update {
                        it.copy(
                            isGenerating = false,
                            generationError = error.localizedMessage ?: "Could not prepare regeneration."
                        )
                    }
                    return@launch
                }
            }

            streamAndPersistAiTurn(
                conversationId = convId,
                historyForModel = priorHistory,
                userPrompt = lastUserMessage.text,
                attachedImage = null,
                persona = persona,
                modelOption = modelOption,
                shouldAutoTitle = false
            )
        }
    }

    fun stopGeneration() {
        cancelActiveGeneration(savePartial = true)
    }

    private fun cancelActiveGeneration(savePartial: Boolean) {
        val convId = _activeConversationId.value
        val partialText = _uiModel.value.streamingText.trim()
        val modelId = _uiModel.value.selectedModel.modelId

        generationJob?.cancel()
        generationJob = null

        _uiModel.update {
            it.copy(
                isGenerating = false,
                streamingText = ""
            )
        }

        if (savePartial && convId != null && partialText.isNotBlank()) {
            viewModelScope.launch {
                repository.appendMessage(
                    userId = currentUserId,
                    conversationId = convId,
                    role = ChatMessage.ROLE_MODEL,
                    text = partialText,
                    hasImageAttachment = false,
                    modelId = modelId
                )
            }
        }
    }

    private suspend fun streamAndPersistAiTurn(
        conversationId: String,
        historyForModel: List<ChatMessage>,
        userPrompt: String,
        attachedImage: Bitmap?,
        persona: AiPersona,
        modelOption: AiModelOption,
        shouldAutoTitle: Boolean
    ) {
        val finalReply = StringBuilder()
        try {
            aiService.streamReply(
                historyMessages = historyForModel,
                promptText = userPrompt,
                attachedImage = attachedImage,
                persona = persona,
                modelOption = modelOption
            ).collect { cumulative ->
                finalReply.clear()
                finalReply.append(cumulative)
                _uiModel.update { it.copy(streamingText = cumulative) }
            }

            val replyText = finalReply.toString().trim()
            if (replyText.isNotEmpty()) {
                repository.appendMessage(
                    userId = currentUserId,
                    conversationId = conversationId,
                    role = ChatMessage.ROLE_MODEL,
                    text = replyText,
                    hasImageAttachment = false,
                    modelId = modelOption.modelId
                ).onFailure { err ->
                    _uiModel.update {
                        it.copy(actionBannerMessage = err.localizedMessage ?: "Reply generated, but failed to sync.")
                    }
                }

                if (shouldAutoTitle) {
                    val smartTitle = aiService.generateConversationTitle(
                        firstUserPrompt = userPrompt.ifBlank { "Image analysis" },
                        firstModelReply = replyText
                    )
                    repository.updateConversationTitle(currentUserId, conversationId, smartTitle)
                }
            } else {
                _uiModel.update {
                    it.copy(generationError = "Model returned an empty response.")
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI streaming error", e)
            _uiModel.update {
                it.copy(
                    generationError = e.localizedMessage ?: "Failed to generate a response. Please try again."
                )
            }
        } finally {
            _uiModel.update {
                it.copy(
                    isGenerating = false,
                    streamingText = ""
                )
            }
        }
    }

    fun togglePinConversation(conversation: Conversation) {
        viewModelScope.launch {
            repository.togglePinConversation(currentUserId, conversation.id, !conversation.pinned)
                .onFailure { e ->
                    _uiModel.update { it.copy(actionBannerMessage = e.localizedMessage ?: "Unable to update pin.") }
                }
        }
    }

    fun renameConversation(conversationId: String, newTitle: String) {
        if (newTitle.isBlank()) return
        viewModelScope.launch {
            repository.updateConversationTitle(currentUserId, conversationId, newTitle)
                .onFailure { e ->
                    _uiModel.update { it.copy(actionBannerMessage = e.localizedMessage ?: "Unable to rename chat.") }
                }
        }
    }

    fun deleteConversation(conversationId: String) {
        if (_activeConversationId.value == conversationId) {
            startNewChat()
        }
        viewModelScope.launch {
            repository.deleteConversation(currentUserId, conversationId)
                .onFailure { e ->
                    _uiModel.update { it.copy(actionBannerMessage = e.localizedMessage ?: "Unable to delete chat.") }
                }
        }
    }
}
