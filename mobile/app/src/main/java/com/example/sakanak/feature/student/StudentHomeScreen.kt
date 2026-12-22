package com.example.sakanak.feature.student

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sakanak.R
import com.example.sakanak.core.common.formatPrice
import com.example.sakanak.domain.model.Property
import com.example.sakanak.feature.student.home.StudentHomeViewModel
import com.example.sakanak.ui.components.PropertyCard
import com.example.sakanak.ui.components.SakanakBadge
import com.example.sakanak.ui.components.StudentBottomNavBar
import com.example.sakanak.ui.components.StudentTopAppBar
import com.example.sakanak.ui.theme.SakanakColors
import com.example.sakanak.ui.theme.SakanakDimens

@Composable
fun StudentHomeScreen(
    viewModel: StudentHomeViewModel,
    onNavigateToRoute: (String) -> Unit,
    onNavigateToPropertyDetails: (String) -> Unit,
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
                subtitle = "Home",
                hasUnreadNotifications = uiState.hasUnreadNotifications,
                onNotificationClick = onNavigateToNotifications,
                onProfileClick = onNavigateToProfile
            )
        },
        bottomBar = {
            StudentBottomNavBar(
                currentRoute = "student_home",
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
            // Greeting & University Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Good morning, ${uiState.profile.name.substringBefore(" ").ifBlank { "Student" }}",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = SakanakColors.TextPrimary,
                            fontSize = 22.sp
                        )
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.School,
                            contentDescription = null,
                            tint = SakanakColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = uiState.profile.university,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = SakanakColors.TextSecondary,
                                fontSize = 13.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Search Bar Input Field
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToRoute("explore") }
                    .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(14.dp)),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search",
                        tint = SakanakColors.TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Search by area, university, or price...",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = SakanakColors.TextMuted,
                            fontSize = 14.sp
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "Filter",
                        tint = SakanakColors.TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Quick Category Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickCategoryCard(
                    title = "Find\nApartment",
                    icon = Icons.Filled.Domain,
                    isPrimary = true,
                    onClick = { onNavigateToRoute("explore") },
                    modifier = Modifier.weight(1f)
                )
                QuickCategoryCard(
                    title = "Find a Bed",
                    icon = Icons.Filled.Bed,
                    isPrimary = false,
                    onClick = { onNavigateToRoute("explore") },
                    modifier = Modifier.weight(1f)
                )
                QuickCategoryCard(
                    title = "Find\nRoommates",
                    icon = Icons.Filled.Group,
                    isPrimary = false,
                    onClick = { onNavigateToRoute("community") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Recommended For You Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recommended for You",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = SakanakColors.TextPrimary,
                        fontSize = 18.sp
                    )
                )

                TextButton(onClick = { onNavigateToRoute("explore") }) {
                    Text(
                        text = "See all",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = SakanakColors.Primary,
                            fontSize = 13.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Property Cards List
            uiState.recommendedProperties.forEach { property ->
                PropertyCard(
                    property = property,
                    onClick = { onNavigateToPropertyDetails(property.id) },
                    onFavoriteClick = { viewModel.toggleFavorite(property.id) }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Recently Added Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recently Added",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = SakanakColors.TextPrimary,
                        fontSize = 18.sp
                    )
                )

                SakanakBadge(
                    text = "New today",
                    containerColor = SakanakColors.SecondaryLight,
                    contentColor = SakanakColors.Secondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            uiState.recentlyAddedProperties.forEach { property ->
                RecentlyAddedCard(
                    property = property,
                    onClick = { onNavigateToPropertyDetails(property.id) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun QuickCategoryCard(
    title: String,
    icon: ImageVector,
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(100.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPrimary) SakanakColors.PrimaryDark else Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isPrimary) Color.White else SakanakColors.PrimaryDark,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (isPrimary) Color.White else SakanakColors.TextPrimary,
                    fontSize = 11.sp
                )
            )
        }
    }
}

@Composable
fun RecentlyAddedCard(
    property: Property,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.onboarding2),
                contentDescription = property.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${formatPrice(property.priceEgp)} EGP/mo",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = SakanakColors.Primary,
                            fontSize = 15.sp
                        )
                    )

                    SakanakBadge(
                        text = property.badgeText ?: "Available",
                        containerColor = SakanakColors.SecondaryLight,
                        contentColor = SakanakColors.Secondary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${property.area}, ${property.city}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SakanakColors.TextSecondary,
                        fontSize = 12.sp
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                val features = buildList {
                    add("${property.bedroomsCount} Bedroom")
                    add("${property.bedsCount} Beds")
                    if (property.hasWifi) add("Wi-Fi")
                    if (property.hasAc) add("AC")
                }.joinToString(" • ")

                Text(
                    text = features,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SakanakColors.TextMuted,
                        fontSize = 11.sp
                    )
                )
            }
        }
    }
}
