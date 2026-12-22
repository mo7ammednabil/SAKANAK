package com.example.sakanak.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sakanak.core.navigation.Screen
import com.example.sakanak.ui.theme.SakanakColors
import com.example.sakanak.ui.theme.SakanakDimens

enum class OwnerTab(val route: String, val title: String, val icon: ImageVector) {
    DASHBOARD(Screen.OwnerDashboard.route, "Dashboard", Icons.Outlined.GridView),
    PROPERTIES(Screen.OwnerProperties.route, "Properties", Icons.Outlined.Apartment),
    REQUESTS(Screen.OwnerRequests.route, "Requests", Icons.AutoMirrored.Outlined.Assignment),
    PROFILE(Screen.OwnerProfile.route, "Profile", Icons.Outlined.PersonOutline)
}

@Composable
fun OwnerBottomNavBar(
    selectedTab: OwnerTab,
    onTabSelected: (OwnerTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        HorizontalDivider(color = SakanakColors.Divider, thickness = 1.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(SakanakDimens.BottomNavHeight)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OwnerTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                val contentColor = if (isSelected) SakanakColors.Primary else SakanakColors.TextSecondary

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onTabSelected(tab) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.title,
                        tint = contentColor,
                        modifier = Modifier.size(24.dp)
                    )

                    Text(
                        text = tab.title,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }
    }
}
