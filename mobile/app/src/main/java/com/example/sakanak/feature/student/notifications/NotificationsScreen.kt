package com.example.sakanak.feature.student.notifications

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sakanak.domain.model.NotificationGroupHeader
import com.example.sakanak.domain.model.NotificationItem
import com.example.sakanak.ui.components.StudentBottomNavBar
import com.example.sakanak.ui.components.StudentTopAppBar
import com.example.sakanak.ui.theme.SakanakColors
import com.example.sakanak.ui.theme.SakanakDimens

@Composable
fun NotificationsScreen(
    viewModel: NotificationsViewModel,
    onNavigateToRoute: (String) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onActionClick: (NotificationItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            StudentTopAppBar(
                title = "SAKANAK",
                subtitle = "Notifications",
                showBackButton = true,
                hasUnreadNotifications = uiState.unreadCount > 0,
                onBackClick = onNavigateBack,
                onProfileClick = onNavigateToProfile
            )
        },
        bottomBar = {
            StudentBottomNavBar(
                currentRoute = "notifications",
                onNavigateToRoute = onNavigateToRoute
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SakanakColors.BackgroundMain)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Header Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(SakanakColors.PrimaryDark, CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${uiState.unreadCount} Unread",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 11.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Stay updated on your housing",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SakanakColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    )
                }

                TextButton(onClick = viewModel::markAllAsRead) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = SakanakColors.Primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Mark all read",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = SakanakColors.Primary,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            uiState.errorMessage?.let { error ->
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SakanakColors.Error
                    ),
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Unread", "Bookings", "Roommates").forEach { filter ->
                    val isSelected = uiState.selectedFilter == filter
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) SakanakColors.PrimaryDark else Color.White
                        ),
                        modifier = Modifier
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) SakanakColors.Primary else SakanakColors.Border,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { viewModel.selectFilter(filter) }
                    ) {
                        Text(
                            text = filter,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else SakanakColors.TextPrimary,
                                fontSize = 12.sp
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (uiState.notifications.isEmpty()) {
                Spacer(modifier = Modifier.height(32.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SakanakColors.Border)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "لا توجد إشعارات حالياً",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = SakanakColors.TextSecondary
                            )
                        )
                    }
                }
            }

            // TODAY Section
            val todayItems = uiState.notifications.filter { it.groupHeader == NotificationGroupHeader.TODAY }
            if (todayItems.isNotEmpty()) {
                Text(
                    text = "TODAY",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = SakanakColors.TextMuted,
                        fontSize = 11.sp
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                todayItems.forEach { item ->
                    key(item.id) {
                        NotificationCardItem(
                            item = item,
                            onClick = {
                                viewModel.markAsRead(item.id)
                                onActionClick(item)
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // EARLIER Section
            val earlierItems = uiState.notifications.filter { it.groupHeader == NotificationGroupHeader.EARLIER }
            if (earlierItems.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "EARLIER",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = SakanakColors.TextMuted,
                        fontSize = 11.sp
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                earlierItems.forEach { item ->
                    key(item.id) {
                        NotificationCardItem(
                            item = item,
                            onClick = {
                                viewModel.markAsRead(item.id)
                                onActionClick(item)
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun NotificationCardItem(
    item: NotificationItem,
    onClick: () -> Unit
) {
    val containerColor = if (!item.isRead) SakanakColors.PrimaryLight.copy(alpha = 0.5f) else Color.White

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Icon Pill based on iconType
            val (icon, iconTint, bgTint) = when (item.iconType) {
                "booking_approved" -> Triple(Icons.Filled.CheckCircle, SakanakColors.Secondary, SakanakColors.SecondaryLight)
                "group_invite" -> Triple(Icons.Filled.GroupAdd, SakanakColors.Primary, SakanakColors.PrimaryLight)
                "price_drop" -> Triple(Icons.AutoMirrored.Filled.TrendingDown, Color(0xFFD99532), Color(0xFFFDF3E3))
                "message" -> Triple(Icons.AutoMirrored.Filled.Chat, SakanakColors.Info, SakanakColors.InfoLight)
                else -> Triple(Icons.Filled.Shield, SakanakColors.Primary, SakanakColors.PrimaryLight)
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(bgTint, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = SakanakColors.TextPrimary,
                            fontSize = 15.sp
                        )
                    )

                    if (!item.isRead) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(SakanakColors.PrimaryDark, CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SakanakColors.TextSecondary,
                        fontSize = 12.sp
                    )
                )

                if (item.actionText != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (item.actionText == "View Invite") {
                            Button(
                                onClick = onClick,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SakanakColors.PrimaryDark),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(
                                    text = item.actionText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        } else {
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                modifier = Modifier.border(1.dp, SakanakColors.Border, RoundedCornerShape(10.dp))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = SakanakColors.Secondary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = item.actionText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = SakanakColors.Secondary,
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                            }
                        }

                        Text(
                            text = item.timestamp,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = SakanakColors.TextMuted,
                                fontSize = 11.sp
                            )
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.timestamp,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = SakanakColors.TextMuted,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}
