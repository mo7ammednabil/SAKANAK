package com.example.sakanak.feature.student.chats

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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sakanak.core.common.formatPrice
import com.example.sakanak.domain.model.AssistantResult
import com.example.sakanak.domain.model.AssistantResultType
import com.example.sakanak.domain.model.AssistantTurn
import com.example.sakanak.ui.components.PropertyCard
import com.example.sakanak.ui.components.StudentBottomNavBar
import com.example.sakanak.ui.components.StudentTopAppBar
import com.example.sakanak.ui.theme.SakanakColors
import com.example.sakanak.ui.theme.SakanakDimens

@Composable
fun ChatsScreen(
    viewModel: ChatsViewModel,
    onNavigateToRoute: (String) -> Unit,
    onNavigateToPropertyDetails: (String) -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    LaunchedEffect(uiState.assistantTurns.size, uiState.assistantTurns.any { it.loading }) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            StudentTopAppBar(
                title = "Assistant",
                subtitle = null,
                onNotificationClick = onNavigateToNotifications,
                onProfileClick = onNavigateToProfile
            )
        },
        bottomBar = {
            StudentBottomNavBar(
                currentRoute = "chats",
                onNavigateToRoute = onNavigateToRoute
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SakanakColors.BackgroundMain)
                .padding(innerPadding)
        ) {
            // Assistant description
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Text(
                    text = "Describe the place you want (Arabic or English). The assistant searches the listings and shows the closest matches.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SakanakColors.TextSecondary
                    ),
                    modifier = Modifier.padding(14.dp)
                )
            }

            // Quick Suggestion Chips
            if (uiState.assistantTurns.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.suggestedQuestions.forEach { question ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier
                                .border(1.dp, SakanakColors.Border, RoundedCornerShape(20.dp))
                                .clickable { viewModel.sendSuggestedQuestion(question) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = SakanakColors.Primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = question,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        color = SakanakColors.TextPrimary,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Chat Messages Area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                uiState.assistantTurns.forEach { turn ->
                    AssistantTurnCard(
                        turn = turn,
                        onPropertyClick = onNavigateToPropertyDetails,
                        onFavoriteClick = viewModel::toggleFavorite
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Input Field Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (uiState.assistantTurns.isNotEmpty()) {
                    IconButton(
                        onClick = viewModel::clearChat,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Clear",
                            tint = SakanakColors.TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SakanakColors.SurfaceSecondary)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (uiState.currentMessageInput.isEmpty()) {
                            Text(
                                text = "مثال: سرير قريب من الجامعة بأقل من 2000",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = SakanakColors.TextMuted,
                                    fontSize = 13.sp
                                )
                            )
                        }
                        BasicTextField(
                            value = uiState.currentMessageInput,
                            onValueChange = viewModel::onMessageInputChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = SakanakColors.TextPrimary,
                                fontSize = 13.sp,
                                textDirection = TextDirection.Content
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(SakanakColors.PrimaryDark, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = { viewModel.sendMessage() },
                        enabled = !uiState.assistantTurns.any { it.loading } &&
                            uiState.currentMessageInput.trim().length >= 2
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}



@Composable
private fun AssistantTurnCard(
    turn: AssistantTurn,
    onPropertyClick: (String) -> Unit,
    onFavoriteClick: (String) -> Unit
) {
    val rtl = turn.response?.language == "ar"
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SakanakColors.PrimaryDark),
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(
                text = turn.query,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White,
                    fontSize = 13.sp,
                    textDirection = TextDirection.Content
                ),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }

        CompositionLocalProvider(
            LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = SakanakColors.Secondary,
                    modifier = Modifier.size(16.dp)
                )
                if (turn.loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = SakanakColors.TextMuted
                    )
                    Text(
                        text = "Searching...",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SakanakColors.TextMuted
                        )
                    )
                } else if (turn.error != null) {
                    Text(
                        text = turn.error,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SakanakColors.Error
                        )
                    )
                } else {
                    turn.response?.message?.let { message ->
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }

        turn.response?.results?.let { results ->
            if (results.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    results.forEach { result ->
                        AssistantResultCard(
                            result = result,
                            onPropertyClick = onPropertyClick,
                            onFavoriteClick = onFavoriteClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AssistantResultCard(
    result: AssistantResult,
    onPropertyClick: (String) -> Unit,
    onFavoriteClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    when (result.type) {
        AssistantResultType.APARTMENT -> result.property?.let { property ->
            PropertyCard(
                property = property,
                onClick = { onPropertyClick(property.id) },
                onFavoriteClick = { onFavoriteClick(property.id) },
                modifier = modifier
            )
        }
        AssistantResultType.BED -> result.property?.let { property ->
            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                result.bed?.let { bed ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SakanakColors.PrimaryLight)
                    ) {
                        Text(
                            text = "Bed ${bed.label}${bed.roomName?.let { " • $it" }.orEmpty()} • ${formatPrice(bed.price)}/mo",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                PropertyCard(
                    property = property,
                    onClick = { onPropertyClick(property.id) },
                    onFavoriteClick = { onFavoriteClick(property.id) }
                )
            }
        }
        AssistantResultType.FAQ -> result.faq?.let { faq ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = modifier
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = faq.question,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = faq.answer,
                        style = MaterialTheme.typography.bodySmall.copy(color = SakanakColors.TextSecondary)
                    )
                }
            }
        }
    }
}

