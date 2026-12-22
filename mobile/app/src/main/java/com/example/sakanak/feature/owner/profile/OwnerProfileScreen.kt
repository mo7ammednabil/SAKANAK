package com.example.sakanak.feature.owner.profile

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.Notifications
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.sakanak.R
import com.example.sakanak.feature.student.profile.ProfileMenuRow
import com.example.sakanak.feature.student.profile.ProfileStatBox
import com.example.sakanak.ui.components.EditProfileBottomSheet
import com.example.sakanak.ui.components.InitialsAvatar
import com.example.sakanak.ui.components.OwnerBottomNavBar
import com.example.sakanak.ui.components.OwnerTab
import com.example.sakanak.ui.components.OwnerTopAppBar
import com.example.sakanak.ui.components.SakanakBadge
import com.example.sakanak.ui.theme.SakanakColors
import com.example.sakanak.ui.theme.SakanakDimens
import java.util.Locale

@Composable
fun OwnerProfileScreen(
    viewModel: OwnerProfileViewModel,
    onNavigateToTab: (OwnerTab) -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToTenants: () -> Unit,
    onSwitchToStudentView: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            OwnerTopAppBar(
                title = "SAKANAK",
                subtitle = "Owner Profile",
                onNotificationClick = onNavigateToNotifications,
                onProfileClick = {}
            )
        },
        bottomBar = {
            OwnerBottomNavBar(
                selectedTab = OwnerTab.PROFILE,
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
            // Profile Header Card (Same styling & shape as Student Profile)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Avatar (edited from the Edit Profile sheet)
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        InitialsAvatar(
                            name = uiState.ownerName,
                            avatarUrl = uiState.avatarUrl,
                            size = 80,
                            fontSize = 28
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = uiState.ownerName,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = SakanakColors.TextPrimary,
                                fontSize = 20.sp
                            )
                        )
                        if (uiState.isVerified) {
                            Spacer(modifier = Modifier.width(6.dp))
                            SakanakBadge(
                                text = "Verified Owner",
                                icon = Icons.Filled.CheckCircle,
                                containerColor = SakanakColors.SecondaryLight,
                                contentColor = SakanakColors.Secondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "${uiState.email} • ${uiState.phone}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SakanakColors.TextSecondary,
                            fontSize = 13.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Location & Role Pill for Owner
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SakanakColors.PrimaryLight)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = SakanakColors.Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${uiState.city} • ${uiState.district} • ${uiState.roleTitle}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SakanakColors.Primary,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3 Stats Boxes (same ProfileStatBox styling as Student)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileStatBox(
                            value = "${uiState.stats.totalListings}",
                            label = "Listings",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatBox(
                            value = "${uiState.stats.occupiedBeds}",
                            label = "Tenants",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatBox(
                            value = "${String.format(Locale.US, "%,d", uiState.stats.monthlyRevenueEgp)} EGP",
                            label = "Revenue / mo",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section: Owner Portfolio & Activity
            Text(
                text = "Owner Portfolio & Activity",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = SakanakColors.TextSecondary,
                    fontSize = 14.sp
                ),
                modifier = Modifier.padding(bottom = 10.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    ProfileMenuRow(
                        icon = Icons.Filled.Apartment,
                        iconTint = SakanakColors.Primary,
                        iconContainerColor = SakanakColors.PrimaryLight,
                        title = "My Properties Portfolio",
                        subtitle = "${uiState.stats.totalListings} active listings",
                        onClick = { onNavigateToTab(OwnerTab.PROPERTIES) }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ProfileMenuRow(
                        icon = Icons.AutoMirrored.Outlined.Assignment,
                        iconTint = SakanakColors.Info,
                        iconContainerColor = SakanakColors.InfoLight,
                        title = "Booking Requests",
                        subtitle = "${uiState.stats.pendingRequestsCount} pending requests",
                        badgeText = if (uiState.stats.pendingRequestsCount > 0) "${uiState.stats.pendingRequestsCount} New" else null,
                        badgeColor = SakanakColors.SecondaryLight,
                        badgeTextColor = SakanakColors.Secondary,
                        onClick = { onNavigateToTab(OwnerTab.REQUESTS) }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ProfileMenuRow(
                        icon = Icons.Filled.Group,
                        iconTint = SakanakColors.Primary,
                        iconContainerColor = SakanakColors.PrimaryLight,
                        title = "Current Tenants & Occupancy",
                        subtitle = "${uiState.stats.occupiedBeds} active tenants",
                        onClick = onNavigateToTenants
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ProfileMenuRow(
                        icon = Icons.Outlined.Notifications,
                        iconTint = SakanakColors.Primary,
                        iconContainerColor = SakanakColors.PrimaryLight,
                        title = "Owner Notifications",
                        subtitle = "View activity alerts",
                        onClick = onNavigateToNotifications
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section: Account & Preferences
            Text(
                text = "Account & Preferences",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = SakanakColors.TextSecondary,
                    fontSize = 14.sp
                ),
                modifier = Modifier.padding(bottom = 10.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Replaced "Personal Information" with "Edit Profile" (تعديل الملف الشخصي)
                    ProfileMenuRow(
                        icon = Icons.Filled.Edit,
                        iconTint = SakanakColors.Primary,
                        iconContainerColor = SakanakColors.PrimaryLight,
                        title = "Edit Profile (تعديل الملف الشخصي)",
                        subtitle = "Edit photo, city, district & role title",
                        onClick = { viewModel.toggleEditSheet(true) }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ProfileMenuRow(
                        icon = Icons.Filled.Language,
                        iconTint = SakanakColors.Primary,
                        iconContainerColor = SakanakColors.PrimaryLight,
                        title = "Language (English / العربية)",
                        subtitle = if (uiState.isLanguageEnglish) "Current: English" else "Current: العربية",
                        badgeText = if (uiState.isLanguageEnglish) "EN" else "AR",
                        badgeColor = SakanakColors.PrimaryLight,
                        badgeTextColor = SakanakColors.Primary,
                        onClick = viewModel::toggleLanguage
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Banner Card: Switch to Student View
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.switchRole { onSwitchToStudentView() } },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SakanakColors.SecondaryLight)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(SakanakColors.PrimaryDark, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.School,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Switch to Student View",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = SakanakColors.TextPrimary,
                                fontSize = 15.sp
                            )
                        )
                        Text(
                            text = "Browse student housing & roommates",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = SakanakColors.TextPrimary.copy(alpha = 0.8f),
                                fontSize = 12.sp
                            )
                        )
                    }

                    Icon(
                        imageVector = Icons.Filled.SwapHoriz,
                        contentDescription = "Switch",
                        tint = SakanakColors.PrimaryDark,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Support & Log Out Cards
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    ProfileMenuRow(
                        icon = Icons.AutoMirrored.Filled.ExitToApp,
                        iconTint = SakanakColors.Error,
                        iconContainerColor = Color(0xFFFDECEC),
                        title = "Log Out",
                        titleColor = SakanakColors.Error,
                        showArrow = false,
                        onClick = onLogout
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (uiState.isEditSheetVisible) {
        val context = androidx.compose.ui.platform.LocalContext.current
        EditProfileBottomSheet(
            isOwner = true,
            currentName = uiState.ownerName,
            currentPhone = uiState.phone,
            currentGender = uiState.gender,
            currentAvatarUrl = uiState.avatarUrl,
            onSaveOwner = { name, phone, gender, avatarUrl ->
                viewModel.updateProfile(context, name, phone, gender, avatarUrl)
            },
            onDismiss = { viewModel.toggleEditSheet(false) }
        )
    }
}
