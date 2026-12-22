package com.example.sakanak.feature.student.chats

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sakanak.ui.components.ChatDetailContent

@Composable
fun ChatDetailScreen(
    chatId: String,
    viewModel: ChatsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(chatId) {
        viewModel.loadChatDetail(chatId)
    }

    ChatDetailContent(
        activeChat = uiState.activeChat,
        messages = uiState.activeChatMessages,
        messageInput = uiState.currentMessageInput,
        backendNotice = uiState.backendNotice,
        onMessageInputChange = viewModel::onMessageInputChange,
        onSendMessage = viewModel::sendMessage,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    )
}
