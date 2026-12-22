package com.example.sakanak.feature.student.community

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sakanak.R
import com.example.sakanak.core.common.formatPrice
import com.example.sakanak.domain.model.RoommateGroup
import com.example.sakanak.ui.components.SakanakBadge
import com.example.sakanak.ui.components.StudentBottomNavBar
import com.example.sakanak.ui.components.StudentTopAppBar
import com.example.sakanak.ui.components.UNIVERSITIES
import com.example.sakanak.ui.components.formatUniversityName
import com.example.sakanak.ui.theme.SakanakColors
import com.example.sakanak.ui.theme.SakanakDimens

@Composable
fun CommunityScreen(
    viewModel: CommunityViewModel,
    onNavigateToRoute: (String) -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            StudentTopAppBar(
                title = "SAKANAK",
                subtitle = "Community",
                onNotificationClick = onNavigateToNotifications,
                onProfileClick = onNavigateToProfile
            )
        },
        bottomBar = {
            StudentBottomNavBar(
                currentRoute = "community",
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
            // Header Row: Title & Create Group Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Community",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = SakanakColors.TextPrimary,
                            fontSize = 22.sp
                        )
                    )
                    Text(
                        text = "Find roommates near you",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SakanakColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    )
                }

                Button(
                    onClick = { viewModel.toggleCreateDialog(true) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SakanakColors.PrimaryDark)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Create Group", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search",
                        tint = SakanakColors.TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (uiState.searchQuery.isEmpty()) {
                            Text(
                                text = "Search by area, university, or vibe...",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = SakanakColors.TextMuted,
                                    fontSize = 13.sp
                                )
                            )
                        }
                        BasicTextField(
                            value = uiState.searchQuery,
                            onValueChange = viewModel::onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = SakanakColors.TextPrimary,
                                fontSize = 13.sp
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All Groups", "Cairo University", "Ain Shams").forEach { filter ->
                    val isSelected = uiState.selectedFilter == filter
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) SakanakColors.PrimaryDark else SakanakColors.PrimaryLight
                        ),
                        modifier = Modifier.clickable { viewModel.selectFilter(filter) }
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

            Spacer(modifier = Modifier.height(16.dp))

            // Roommate Groups List
            if (uiState.groups.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No roommate groups match your search.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = SakanakColors.TextSecondary)
                    )
                }
            } else {
                uiState.groups.forEach { group ->
                    RoommateGroupCard(
                        group = group,
                        onActionClick = {
                            when (group.membership) {
                                "creator" -> viewModel.deleteGroup(group.id, group.title)
                                "member", "requested" -> viewModel.leaveGroup(group.id, group.title)
                                "none" -> viewModel.joinGroup(group.id, group.title)
                            }
                        },
                        onAcceptRequest = { request ->
                            viewModel.acceptRequest(group.id, request.id, request.fullName)
                        },
                        onDeclineRequest = { request ->
                            viewModel.declineRequest(group.id, request.id, request.fullName)
                        }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (uiState.isCreateDialogVisible) {
        var title by remember { mutableStateOf("") }
        var area by remember { mutableStateOf("") }
        var university by remember { mutableStateOf("cairo_univ") }
        var price by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var maxMembers by remember { mutableStateOf("4") }
        var universityExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { viewModel.toggleCreateDialog(false) },
            containerColor = Color.White,
            title = { Text("Create Roommate Group", fontWeight = FontWeight.Bold, color = SakanakColors.TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.errorMessage?.let { error ->
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = SakanakColors.Error
                            )
                        )
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Group name") },
                        singleLine = true
                    )
                    Box {
                        OutlinedButton(
                            onClick = { universityExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(formatUniversityName(university), modifier = Modifier.weight(1f))
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = null
                            )
                        }
                        DropdownMenu(
                            expanded = universityExpanded,
                            onDismissRequest = { universityExpanded = false },
                            containerColor = Color.White
                        ) {
                            UNIVERSITIES.forEach { key ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = formatUniversityName(key),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = SakanakColors.TextPrimary
                                            )
                                        )
                                    },
                                    onClick = {
                                        university = key
                                        universityExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = area,
                        onValueChange = { area = it },
                        label = { Text("Area") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        maxLines = 2
                    )
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it.filter(Char::isDigit) },
                        label = { Text("Rent per person (EGP)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = maxMembers,
                        onValueChange = { maxMembers = it.filter(Char::isDigit) },
                        label = { Text("Max members") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.createGroup(title, university, area, description, price, maxMembers)
                }) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.toggleCreateDialog(false) }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun RoommateGroupCard(
    group: RoommateGroup,
    onActionClick: () -> Unit,
    onAcceptRequest: (com.example.sakanak.domain.model.RoommateRequest) -> Unit,
    onDeclineRequest: (com.example.sakanak.domain.model.RoommateRequest) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header Image Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.onboarding1),
                    contentDescription = group.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                group.badgeText?.let { badge ->
                    SakanakBadge(
                        text = badge,
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        containerColor = SakanakColors.SecondaryLight,
                        contentColor = SakanakColors.Secondary,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    )
                }

                SakanakBadge(
                    text = "${group.currentMembers} / ${group.maxMembers} Members",
                    icon = Icons.Filled.CheckCircle,
                    containerColor = Color.White.copy(alpha = 0.9f),
                    contentColor = SakanakColors.Primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = group.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = SakanakColors.TextPrimary,
                        fontSize = 16.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${formatPrice(group.priceEgp)} EGP",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = SakanakColors.Primary,
                            fontSize = 16.sp
                        )
                    )
                    Text(
                        text = " / month",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SakanakColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = SakanakColors.TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${group.university} • ${group.area}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SakanakColors.TextSecondary,
                        fontSize = 12.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = group.description,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = SakanakColors.TextSecondary,
                    fontSize = 13.sp
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (group.membership == "creator" && group.pendingRequests.isNotEmpty()) {
                Text(
                    text = "Pending requests",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = SakanakColors.TextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                group.pendingRequests.forEach { request ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = request.fullName,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = SakanakColors.TextSecondary
                            )
                        )
                        Row {
                            TextButton(onClick = { onAcceptRequest(request) }) {
                                Text("Accept")
                            }
                            TextButton(onClick = { onDeclineRequest(request) }) {
                                Text("Decline")
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isRequested = group.membership == "requested"

                if (isRequested) {
                    Button(
                        onClick = onActionClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SakanakColors.PrimaryLight,
                            contentColor = SakanakColors.Primary
                        )
                    ) {
                        Text(
                            text = "Cancel request",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "Request sent",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = SakanakColors.Secondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                } else {
                    Button(
                        onClick = onActionClick,
                        enabled = group.membership != "full" && !group.isFull,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (group.badgeText == "1 Spot Left") {
                                SakanakColors.PrimaryLight
                            } else {
                                SakanakColors.PrimaryDark
                            },
                            contentColor = if (group.badgeText == "1 Spot Left") {
                                SakanakColors.Primary
                            } else {
                                Color.White
                            }
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (group.membership != "none" && group.membership != "full") {
                                Icon(
                                    imageVector = if (group.membership == "creator") {
                                        Icons.Filled.GroupAdd
                                    } else {
                                        Icons.Filled.Visibility
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }

                            Text(
                                text = when (group.membership) {
                                    "creator" -> "Delete Group"
                                    "member" -> "Leave"
                                    "full" -> "Group Full"
                                    else -> "Join"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
