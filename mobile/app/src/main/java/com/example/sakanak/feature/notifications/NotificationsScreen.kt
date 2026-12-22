package com.example.sakanak.feature.notifications

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.sakanak.domain.model.NotificationItem
import com.example.sakanak.feature.student.notifications.NotificationsScreen as StudentNotificationsScreen
import com.example.sakanak.feature.student.notifications.NotificationsViewModel

@Composable
fun NotificationsScreen(
    viewModel: NotificationsViewModel,
    onNavigateToRoute: (String) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onActionClick: (NotificationItem) -> Unit = {},
    modifier: Modifier = Modifier
) {
    StudentNotificationsScreen(
        viewModel = viewModel,
        onNavigateToRoute = onNavigateToRoute,
        onNavigateBack = onNavigateBack,
        onNavigateToProfile = onNavigateToProfile,
        onActionClick = onActionClick,
        modifier = modifier
    )
}
