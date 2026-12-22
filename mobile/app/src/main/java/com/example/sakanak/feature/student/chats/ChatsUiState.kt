package com.example.sakanak.feature.student.chats

import com.example.sakanak.domain.model.ChatItem
import com.example.sakanak.domain.model.ChatMessage
import com.example.sakanak.domain.model.AssistantTurn

data class ChatsUiState(
    val currentMessageInput: String = "",
    val suggestedQuestions: List<String> = listOf(
        "عايز سرير متاح للطلاب الذكور قريب من جامعة دمنهور",
        "شقة رخيصة فيها واي فاي ومكيف",
        "Cheap shared room near campus",
        "ازاي بدفع الإيجار؟"
    ),
    val backendNotice: String? = null,
    val isLoading: Boolean = false,
    val chats: List<ChatItem> = emptyList(),
    val activeChatMessages: List<ChatMessage> = emptyList(),
    val activeChat: ChatItem? = null,
    val searchQuery: String = "",
    val selectedFilter: String = "All Chats",
    val assistantTurns: List<AssistantTurn> = emptyList(),
    val assistantType: String = "",
    val assistantUniversity: String = "",
    val assistantMaxPrice: String = "",
    val assistantGenderPolicy: String = "",
    val assistantAvailableOnly: Boolean = false
)
