package com.example.sakanak.feature.owner.properties

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.sakanak.domain.model.OwnerProperty
import com.example.sakanak.domain.model.OwnerPropertyStatus
import com.example.sakanak.feature.owner.dashboard.StatMetricCard
import com.example.sakanak.ui.components.OwnerBottomNavBar
import com.example.sakanak.ui.components.OwnerTab
import com.example.sakanak.ui.components.OwnerTopAppBar
import com.example.sakanak.ui.components.SakanakBadge
import com.example.sakanak.ui.theme.SakanakColors
import com.example.sakanak.ui.theme.SakanakDimens
import java.util.Locale

@Composable
fun OwnerPropertiesScreen(
    viewModel: OwnerPropertiesViewModel,
    onNavigateToTab: (OwnerTab) -> Unit,
    onNavigateToAddProperty: () -> Unit,
    onNavigateToOccupancy: (String) -> Unit,
    onNavigateToEdit: (String) -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            OwnerTopAppBar(
                title = "Properties",
                subtitle = "SAKANAK",
                hasUnreadNotifications = uiState.hasUnreadNotifications,
                onNotificationClick = onNavigateToNotifications,
                onProfileClick = onNavigateToProfile
            )
        },
        bottomBar = {
            OwnerBottomNavBar(
                selectedTab = OwnerTab.PROPERTIES,
                onTabSelected = onNavigateToTab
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
            // Portfolio Overview Header & + Add Property Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "PORTFOLIO",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = SakanakColors.TextSecondary,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )
                    )
                    Text(
                        text = "${uiState.stats.totalListings} listings • ${uiState.stats.bedsOpen} beds open",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = SakanakColors.TextPrimary,
                            fontSize = 14.sp
                        )
                    )
                }

                Button(
                    onClick = onNavigateToAddProperty,
                    colors = ButtonDefaults.buttonColors(containerColor = SakanakColors.PrimaryDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add Property",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Add Property",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 13.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3 Stat Summary Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard(
                    title = "Listings",
                    value = "${uiState.stats.totalListings}",
                    icon = Icons.Filled.Apartment,
                    iconBg = SakanakColors.PrimaryLight,
                    iconTint = SakanakColors.Primary,
                    modifier = Modifier.weight(1f)
                )

                StatMetricCard(
                    title = "Beds Open",
                    value = "${uiState.stats.bedsOpen} / ${uiState.stats.totalBeds}",
                    icon = Icons.Filled.Bed,
                    iconBg = SakanakColors.SecondaryLight,
                    iconTint = SakanakColors.Secondary,
                    modifier = Modifier.weight(1f)
                )

                StatMetricCard(
                    title = "EGP / mo",
                    value = "${(uiState.stats.monthlyRevenueEgp / 1000.0).let { if (it % 1 == 0.0) it.toInt().toString() else String.format(Locale.US, "%.1f", it) }}k",
                    icon = Icons.Filled.MonetizationOn,
                    iconBg = SakanakColors.WarningLight,
                    iconTint = SakanakColors.Warning,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Filter Chips (All, Active, Under Review)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val activeCount = uiState.allProperties.count { it.status == OwnerPropertyStatus.ACTIVE }
                val underReviewCount = uiState.allProperties.count { it.status == OwnerPropertyStatus.UNDER_REVIEW }

                PropertyFilterPill(
                    text = "All (${uiState.allProperties.size})",
                    isSelected = uiState.selectedFilter == PropertyFilterTab.ALL,
                    onClick = { viewModel.setFilter(PropertyFilterTab.ALL) }
                )

                PropertyFilterPill(
                    text = "Active ($activeCount)",
                    isSelected = uiState.selectedFilter == PropertyFilterTab.ACTIVE,
                    onClick = { viewModel.setFilter(PropertyFilterTab.ACTIVE) }
                )

                PropertyFilterPill(
                    text = "Under Review ($underReviewCount)",
                    isSelected = uiState.selectedFilter == PropertyFilterTab.UNDER_REVIEW,
                    onClick = { viewModel.setFilter(PropertyFilterTab.UNDER_REVIEW) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Property Card List
            if (uiState.filteredProperties.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No properties found for this filter.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = SakanakColors.TextSecondary
                            )
                        )
                    }
                }
            } else {
                uiState.filteredProperties.forEach { property ->
                    OwnerPropertyCardItem(
                        property = property,
                        onEditClick = { onNavigateToEdit(property.id) },
                        onOccupancyClick = { onNavigateToOccupancy(property.id) }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun PropertyFilterPill(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) SakanakColors.PrimaryDark else SakanakColors.PrimaryLight)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else SakanakColors.PrimaryDark,
                fontSize = 12.sp
            )
        )
    }
}

@Composable
fun OwnerPropertyCardItem(
    property: OwnerProperty,
    onEditClick: () -> Unit,
    onOccupancyClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            // Header Image Box with Badges
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(SakanakColors.SurfaceSecondary)
            ) {
                AsyncImage(
                    model = property.images.firstOrNull(),
                    contentDescription = property.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Top Left Status Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    when (property.status) {
                        OwnerPropertyStatus.ACTIVE -> SakanakBadge(
                            text = "• Active",
                            containerColor = SakanakColors.SecondaryLight,
                            contentColor = SakanakColors.Secondary
                        )
                        OwnerPropertyStatus.UNDER_REVIEW -> SakanakBadge(
                            text = "⏱ Under Review",
                            containerColor = SakanakColors.WarningLight,
                            contentColor = SakanakColors.Warning
                        )
                        OwnerPropertyStatus.DRAFT -> SakanakBadge(
                            text = "• Draft",
                            containerColor = SakanakColors.SurfaceSecondary,
                            contentColor = SakanakColors.TextSecondary
                        )
                        OwnerPropertyStatus.REJECTED -> SakanakBadge(
                            text = "• Rejected",
                            containerColor = SakanakColors.ErrorLight,
                            contentColor = SakanakColors.Error
                        )
                        OwnerPropertyStatus.ARCHIVED -> SakanakBadge(
                            text = "• Archived",
                            containerColor = SakanakColors.SurfaceSecondary,
                            contentColor = SakanakColors.TextSecondary
                        )
                        OwnerPropertyStatus.INACTIVE -> SakanakBadge(
                            text = "• Inactive",
                            containerColor = SakanakColors.SurfaceSecondary,
                            contentColor = SakanakColors.TextSecondary
                        )
                    }
                }

                // Bottom Right Verified Badge
                if (property.isVerified) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Verified",
                                tint = SakanakColors.Primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Verified",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SakanakColors.Primary,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                // Title & Price Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = property.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = SakanakColors.TextPrimary,
                            fontSize = 17.sp
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = String.format(Locale.US, "%,d", property.priceEgp),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = SakanakColors.Primary,
                                fontSize = 18.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "EGP / mo",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = SakanakColors.TextSecondary,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Address Row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = SakanakColors.TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = property.address,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SakanakColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bed Availability Banner Row
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SakanakColors.PrimaryLight, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Bed,
                                contentDescription = null,
                                tint = SakanakColors.Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${property.availableBedsCount} of ${property.totalBedsCount} Beds Available",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SakanakColors.Primary,
                                    fontSize = 12.sp
                                )
                            )
                        }

                        // Bed Dot Indicators
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(property.totalBedsCount) { index ->
                                val isOpen = index < property.availableBedsCount
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isOpen) SakanakColors.Secondary else SakanakColors.Primary)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action Buttons: Edit & Occupancy
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onEditClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = SakanakColors.PrimaryLight),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit",
                            tint = SakanakColors.Primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Edit",
                            maxLines = 1,
                            softWrap = false,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = SakanakColors.Primary
                            )
                        )
                    }

                    Button(
                        onClick = onOccupancyClick,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            horizontal = 8.dp,
                            vertical = 12.dp
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD6E6F2)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Assignment,
                            contentDescription = "Occupancy",
                            tint = SakanakColors.Primary,
                            modifier = Modifier.size(16.dp)
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        Text(
                            text = "Occupancy",
                            maxLines = 1,
                            softWrap = false,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = SakanakColors.Primary
                            )
                        )
                    }
                }
            }
        }
    }
}
