package com.example.sakanak.feature.student.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.model.ChatMessage
import com.example.sakanak.domain.model.AssistantSearchInput
import com.example.sakanak.domain.model.AssistantResultType
import com.example.sakanak.domain.model.AssistantTurn
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatsViewModel(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatsUiState())
    val uiState: StateFlow<ChatsUiState> = _uiState.asStateFlow()

    private var detailJob: Job? = null
    private var turnCounter = 0L

    init {
        loadChats()
    }

    private fun loadChats() {
        viewModelScope.launch {
            studentRepository.getChats().collect { list ->
                _uiState.update { it.copy(chats = list) }
            }
        }
    }

    fun onMessageInputChange(input: String) {
        _uiState.update {
            it.copy(currentMessageInput = input.take(300), backendNotice = null)
        }
    }

    fun sendMessage(customText: String? = null) {
        val textToSend = customText ?: _uiState.value.currentMessageInput
        if (textToSend.isBlank()) return

        val trimmedText = textToSend.trim()
        if (trimmedText.length < 2) {
            _uiState.update { it.copy(backendNotice = "Enter at least 2 characters") }
            return
        }
        val activeChatId = _uiState.value.activeChat?.id
        if (activeChatId != null && customText == null) {
            _uiState.update { it.copy(currentMessageInput = "", backendNotice = "Messages are stored locally.") }
            viewModelScope.launch {
                studentRepository.sendMessage(activeChatId, trimmedText)
            }
            return
        }

        if (_uiState.value.assistantTurns.any { it.loading }) return

        val turnId = ++turnCounter
        _uiState.update { state ->
            state.copy(
                assistantTurns = state.assistantTurns + AssistantTurn(
                    id = turnId,
                    query = trimmedText,
                    loading = true
                ),
                currentMessageInput = "",
                backendNotice = null
            )
        }

        viewModelScope.launch {
            val state = _uiState.value
            val input = AssistantSearchInput(
                query = trimmedText,
                type = when (state.assistantType) {
                    "apartment" -> AssistantResultType.APARTMENT
                    "bed" -> AssistantResultType.BED
                    "faq" -> AssistantResultType.FAQ
                    else -> null
                },
                university = state.assistantUniversity.ifBlank { null },
                maxPrice = state.assistantMaxPrice.toIntOrNull(),
                genderPolicy = state.assistantGenderPolicy.ifBlank { null },
                availableOnly = state.assistantAvailableOnly.takeIf { it },
                limit = 5
            )
            val result = studentRepository.searchWithAssistant(input)
            result.onSuccess { response ->
                _uiState.update { current ->
                    current.copy(
                        assistantTurns = current.assistantTurns.map { turn ->
                            if (turn.id == turnId) {
                                turn.copy(loading = false, response = response)
                            } else turn
                        }
                    )
                }
            }.onFailure { error ->
                _uiState.update { current ->
                    current.copy(
                        assistantTurns = current.assistantTurns.map { turn ->
                            if (turn.id == turnId) {
                                turn.copy(
                                    loading = false,
                                    error = error.message ?: "Unable to search with the assistant"
                                )
                            } else turn
                        }
                    )
                }
            }
        }
    }

    fun sendSuggestedQuestion(question: String) {
        sendMessage(question)
    }

    fun clearChat() {
        _uiState.update {
            it.copy(assistantTurns = emptyList(), backendNotice = null)
        }
    }

    fun loadChatDetail(chatId: String) {
        detailJob?.cancel()
        detailJob = viewModelScope.launch {
            launch {
                studentRepository.getChats().collect { list ->
                    _uiState.update { it.copy(activeChat = list.find { chat -> chat.id == chatId }) }
                }
            }
            launch {
                studentRepository.getChatMessages(chatId).collect { msgs ->
                    _uiState.update { it.copy(activeChatMessages = msgs) }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectFilter(filter: String) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun updateAssistantType(value: String) {
        _uiState.update { it.copy(assistantType = value) }
    }

    fun updateAssistantUniversity(value: String) {
        _uiState.update { it.copy(assistantUniversity = value) }
    }

    fun updateAssistantMaxPrice(value: String) {
        _uiState.update { it.copy(assistantMaxPrice = value.filter(Char::isDigit)) }
    }

    fun updateAssistantGenderPolicy(value: String) {
        _uiState.update { it.copy(assistantGenderPolicy = value) }
    }

    fun toggleAssistantAvailableOnly() {
        _uiState.update { it.copy(assistantAvailableOnly = !it.assistantAvailableOnly) }
    }

    fun toggleFavorite(propertyId: String) {
        _uiState.update { current ->
            val updatedTurns = current.assistantTurns.map { turn ->
                val resp = turn.response
                if (resp != null) {
                    val updatedResults = resp.results.map { res ->
                        val p = res.property
                        if (p != null && p.id == propertyId) {
                            res.copy(property = p.copy(isFavorite = !p.isFavorite))
                        } else res
                    }
                    turn.copy(response = resp.copy(results = updatedResults))
                } else turn
            }
            current.copy(assistantTurns = updatedTurns)
        }
        viewModelScope.launch {
            studentRepository.toggleFavorite(propertyId)
        }
    }

    private fun getCurrentTimestamp(): String {
        return try {
            val sdf = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
            sdf.format(Date())
        } catch (e: Exception) {
            "Just now"
        }
    }
}
