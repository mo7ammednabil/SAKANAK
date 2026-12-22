package com.example.sakanak.feature.student.profile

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
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Work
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.sakanak.R
import com.example.sakanak.ui.components.EditProfileBottomSheet
import com.example.sakanak.ui.components.InitialsAvatar
import com.example.sakanak.ui.components.SakanakBadge
import com.example.sakanak.ui.components.StudentBottomNavBar
import com.example.sakanak.ui.components.StudentTopAppBar
import com.example.sakanak.ui.theme.SakanakColors
import com.example.sakanak.ui.theme.SakanakDimens

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onNavigateToRoute: (String) -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToBookings: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onSwitchToOwner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val profile = uiState.profile

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            StudentTopAppBar(
                title = "SAKANAK",
                subtitle = "Profile",
                onNotificationClick = onNavigateToNotifications,
                onProfileClick = { }
            )
        },
        bottomBar = {
            StudentBottomNavBar(
                currentRoute = "profile",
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
            // Profile Header Card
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
                            name = profile.name,
                            avatarUrl = profile.avatarUrl,
                            size = 80,
                            fontSize = 28
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = SakanakColors.TextPrimary,
                            fontSize = 20.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "${profile.email} • ${profile.phone}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SakanakColors.TextSecondary,
                            fontSize = 13.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // University, Faculty & City Pill
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SakanakColors.PrimaryLight)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.School,
                                contentDescription = null,
                                tint = SakanakColors.Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${profile.university} • ${profile.faculty} • 📍 ${profile.city}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SakanakColors.Primary,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3 Stats Boxes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileStatBox(
                            value = "${profile.activeLeasesCount}",
                            label = "Bookings",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatBox(
                            value = "${profile.savedCount}",
                            label = "Saved",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatBox(
                            value = "${profile.tenantScore}",
                            label = "Tenant Score",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section: Housing & Activity
            Text(
                text = "Housing & Activity",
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
                        icon = Icons.Filled.CalendarMonth,
                        iconTint = SakanakColors.Info,
                        iconContainerColor = SakanakColors.InfoLight,
                        title = "My Bookings",
                        subtitle = "${profile.activeLeasesCount} active lease • ${profile.activeLeaseLocation}",
                        badgeText = "Active",
                        badgeColor = SakanakColors.SecondaryLight,
                        badgeTextColor = SakanakColors.Secondary,
                        onClick = onNavigateToBookings
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ProfileMenuRow(
                        icon = Icons.Filled.Favorite,
                        iconTint = Color.Red,
                        iconContainerColor = Color(0xFFFDECEC),
                        title = "Saved Favorites",
                        subtitle = "${profile.savedCount} apartments near ${profile.university}",
                        onClick = onNavigateToFavorites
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
                        subtitle = "Edit photo, city, university & faculty",
                        onClick = { viewModel.toggleEditSheet(true) }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ProfileMenuRow(
                        icon = Icons.Filled.Language,
                        iconTint = SakanakColors.Primary,
                        iconContainerColor = SakanakColors.PrimaryLight,
                        title = "Language (English / العربية)",
                        subtitle = if (profile.isLanguageEnglish) "Current: English" else "Current: العربية",
                        badgeText = if (profile.isLanguageEnglish) "EN" else "AR",
                        badgeColor = SakanakColors.PrimaryLight,
                        badgeTextColor = SakanakColors.Primary,
                        onClick = viewModel::toggleLanguage
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Banner Card: Switch to Property Owner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.switchRole { onSwitchToOwner() } },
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
                            imageVector = Icons.Filled.HomeWork,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Switch to Property Owner",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = SakanakColors.TextPrimary,
                                fontSize = 15.sp
                            )
                        )
                        Text(
                            text = "List your apartment & manage tenants",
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
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        iconTint = SakanakColors.Primary,
                        iconContainerColor = SakanakColors.PrimaryLight,
                        title = "Help & Support",
                        onClick = { onNavigateToRoute("chats") }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ProfileMenuRow(
                        icon = Icons.AutoMirrored.Filled.ExitToApp,
                        iconTint = SakanakColors.Error,
                        iconContainerColor = Color(0xFFFDECEC),
                        title = "Log Out",
                        titleColor = SakanakColors.Error,
                        showArrow = false,
                        onClick = onNavigateToLogin
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (uiState.isEditSheetVisible) {
        val context = androidx.compose.ui.platform.LocalContext.current
        EditProfileBottomSheet(
            isOwner = false,
            currentName = profile.name,
            currentPhone = profile.phone,
            currentGender = profile.gender,
            currentUniversity = profile.university,
            currentFaculty = profile.faculty,
            currentAvatarUrl = profile.avatarUrl,
            onSaveStudent = { name, phone, gender, university, faculty, avatarUrl ->
                viewModel.updateProfile(context, name, phone, gender, university, faculty, avatarUrl)
            },
            onDismiss = { viewModel.toggleEditSheet(false) }
        )
    }
}

@Composable
fun ProfileStatBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(72.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SakanakColors.PrimaryLight.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                maxLines = 1,
                softWrap = false,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = SakanakColors.Primary,
                    fontSize = 15.sp
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                maxLines = 1,
                softWrap = false,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    color = SakanakColors.TextSecondary,
                    fontSize = 11.sp
                )
            )
        }
    }
}

@Composable
fun ProfileMenuRow(
    icon: ImageVector,
    iconTint: Color,
    iconContainerColor: Color,
    title: String,
    subtitle: String? = null,
    titleColor: Color = SakanakColors.TextPrimary,
    badgeText: String? = null,
    badgeColor: Color = SakanakColors.PrimaryLight,
    badgeTextColor: Color = SakanakColors.Primary,
    showArrow: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(iconContainerColor, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = titleColor,
                        fontSize = 15.sp
                    )
                )

                badgeText?.let { tag ->
                    Spacer(modifier = Modifier.width(8.dp))
                    SakanakBadge(
                        text = tag,
                        containerColor = badgeColor,
                        contentColor = badgeTextColor
                    )
                }
            }

            subtitle?.let { sub ->
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = sub,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SakanakColors.TextSecondary,
                        fontSize = 12.sp
                    )
                )
            }
        }

        if (showArrow) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = SakanakColors.TextMuted,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
