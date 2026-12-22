package com.example.sakanak.feature.owner.propertydetails

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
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
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.sakanak.domain.model.BedStatus
import com.example.sakanak.domain.model.OwnerBed
import com.example.sakanak.domain.model.OwnerProperty
import com.example.sakanak.domain.model.OwnerRoom
import com.example.sakanak.ui.components.OwnerTopAppBar
import com.example.sakanak.ui.components.SakanakBadge
import com.example.sakanak.ui.theme.SakanakColors
import com.example.sakanak.ui.theme.SakanakDimens
import java.util.Locale

private fun openGoogleMaps(
    context: Context,
    latitude: Double?,
    longitude: Double?,
    address: String,
    title: String
) {
    val uri = if (latitude != null && longitude != null) {
        Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude(${Uri.encode(title)})")
    } else {
        Uri.parse("geo:0,0?q=${Uri.encode(address)}")
    }
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        setPackage("com.google.android.apps.maps")
    }
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        val browserUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${if (latitude != null && longitude != null) "$latitude,$longitude" else Uri.encode(address)}")
        context.startActivity(Intent(Intent.ACTION_VIEW, browserUri))
    }
}

@Composable
fun OwnerPropertyDetailsScreen(
    viewModel: OwnerPropertyDetailsViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val property = uiState.property

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            OwnerTopAppBar(
                title = "Property Details",
                subtitle = null,
                showBackButton = true,
                onBackClick = onNavigateBack,
                onProfileClick = onNavigateToProfile
            )
        }
    ) { innerPadding ->
        if (property == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = uiState.errorMessage ?: "Loading property details...",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SakanakColors.BackgroundMain)
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                // Top Property Selector Header Card
                (uiState.actionMessage ?: uiState.errorMessage)?.let { msg ->
                    val isErr = uiState.errorMessage != null
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .background(
                                if (isErr) SakanakColors.ErrorLight else SakanakColors.SecondaryLight,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { viewModel.clearMessages() }
                            .padding(12.dp)
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (isErr) SakanakColors.Error else SakanakColors.Secondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SakanakColors.SurfaceSecondary)
                        ) {
                            AsyncImage(
                                model = property.images.firstOrNull(),
                                contentDescription = property.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ACTIVE PROPERTY",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SakanakColors.Secondary,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.5.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = property.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = "${property.totalBedsCount} Beds Total • ${property.address}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = SakanakColors.TextSecondary,
                                    fontSize = 12.sp
                                ),
                                maxLines = 1
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(SakanakColors.PrimaryLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Select Property",
                                tint = SakanakColors.Primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Current Occupancy Dark Navy Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SakanakColors.PrimaryDark)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Current Occupancy",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = SakanakColors.TextMuted,
                                    fontSize = 12.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${property.occupiedBedsCount} / ${property.totalBedsCount} Beds",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 22.sp
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${property.availableBedsCount} Available",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color(0xFF62D2C6),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SakanakBadge(
                                    text = "• ${property.occupiedBedsCount} Occupied",
                                    containerColor = Color(0xFF1E4663),
                                    contentColor = Color(0xFF62D2C6)
                                )
                                SakanakBadge(
                                    text = "• ${property.pendingBedsCount} Pending",
                                    containerColor = Color(0xFF1E4663),
                                    contentColor = SakanakColors.Warning
                                )
                            }
                        }

                        // Donut Ring Graphic
                        val occupancyPct = if (property.totalBedsCount > 0) {
                            ((property.occupiedBedsCount.toFloat() / property.totalBedsCount) * 100).toInt()
                        } else 0

                        Box(
                            modifier = Modifier.size(64.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                progress = { (occupancyPct / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxSize(),
                                color = Color(0xFF62D2C6),
                                strokeWidth = 6.dp,
                                trackColor = Color(0xFF1E4663)
                            )
                            Text(
                                text = "$occupancyPct%",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                            )
                        }
                    }
                }

                if (property.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Property Description (وصف الشقة)",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = property.description,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = SakanakColors.TextSecondary,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Location Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            openGoogleMaps(
                                context = context,
                                latitude = property.latitude,
                                longitude = property.longitude,
                                address = property.liveLocationAddress ?: "${property.address}, ${property.area}, ${property.city}",
                                title = property.title
                            )
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = SakanakColors.Primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Location & Address",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                )
                            }
                            SakanakBadge(
                                text = "Open Maps 🗺️",
                                containerColor = SakanakColors.PrimaryLight,
                                contentColor = SakanakColors.Primary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = property.liveLocationAddress ?: "${property.address}, ${property.area}, ${property.city}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = SakanakColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "📍 Near: ${property.university} (${property.distanceText})",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = SakanakColors.TextSecondary,
                                fontSize = 12.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                var pendingMoveInBed by remember { mutableStateOf<Pair<String, String>?>(null) }
                var pendingMoveOutBed by remember { mutableStateOf<Pair<String, String>?>(null) }

                // Rooms List
                property.rooms.forEach { room ->
                    RoomSection(
                        room = room,
                        onConfirmMoveIn = { bedId -> pendingMoveInBed = Pair(room.id, bedId) },
                        onConfirmMoveOut = { bedId -> pendingMoveOutBed = Pair(room.id, bedId) }
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }

                pendingMoveInBed?.let { (roomId, bedId) ->
                    AlertDialog(
                        onDismissRequest = { pendingMoveInBed = null },
                        title = { Text("Confirm Move-In", fontWeight = FontWeight.Bold) },
                        text = {
                            Text("Confirming move-in will mark the bed as occupied. If this is a whole property booking, move-in will apply to all beds of this booking.")
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    viewModel.confirmMoveIn(roomId, bedId)
                                    pendingMoveInBed = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SakanakColors.PrimaryDark)
                            ) {
                                Text("Confirm Move-In", fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { pendingMoveInBed = null }) {
                                Text("Cancel")
                            }
                        }
                    )
                }

                pendingMoveOutBed?.let { (roomId, bedId) ->
                    AlertDialog(
                        onDismissRequest = { pendingMoveOutBed = null },
                        title = { Text("Confirm Move-Out", fontWeight = FontWeight.Bold) },
                        text = {
                            Text("Confirming move-out will mark the bed as available. If this is a whole property booking, move-out will apply to all beds of this booking.")
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    viewModel.confirmMoveOut(roomId, bedId)
                                    pendingMoveOutBed = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SakanakColors.PrimaryDark)
                            ) {
                                Text("Confirm Move-Out", fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { pendingMoveOutBed = null }) {
                                Text("Cancel")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun RoomSection(
    room: OwnerRoom,
    onConfirmMoveIn: (String) -> Unit,
    onConfirmMoveOut: (String) -> Unit
) {
    Column {
        // Room Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(SakanakColors.PrimaryLight, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bed,
                        contentDescription = null,
                        tint = SakanakColors.Primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = room.roomName,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = SakanakColors.TextPrimary,
                        fontSize = 18.sp
                    )
                )
            }

            Text(
                text = "${room.bedCount} Beds • ${room.roomType}",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = SakanakColors.TextSecondary,
                    fontSize = 13.sp
                )
            )
        }

        // Bed Cards inside Room
        room.beds.forEach { bed ->
            BedCardItem(
                bed = bed,
                onConfirmMoveIn = { onConfirmMoveIn(bed.id) },
                onConfirmMoveOut = { onConfirmMoveOut(bed.id) }
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun BedCardItem(
    bed: OwnerBed,
    onConfirmMoveIn: () -> Unit,
    onConfirmMoveOut: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            when (bed.status) {
                BedStatus.OCCUPIED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(SakanakColors.SurfaceSecondary)
                            ) {
                                AsyncImage(
                                    model = bed.tenant?.avatarUrl,
                                    contentDescription = bed.tenant?.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bed.moveInDate?.let { "${bed.bedName} • Move-in $it" } ?: bed.bedName,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = SakanakColors.TextSecondary,
                                        fontSize = 12.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = bed.tenant?.name ?: "Occupied Tenant",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SakanakColors.TextPrimary,
                                        fontSize = 16.sp
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        SakanakBadge(
                            text = "• Occupied",
                            containerColor = SakanakColors.SecondaryLight,
                            contentColor = SakanakColors.Secondary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Move-Out Button
                    Button(
                        onClick = onConfirmMoveOut,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SakanakColors.PrimaryLight),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Confirm Move-Out",
                            tint = SakanakColors.Primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Confirm Move-Out",
                            maxLines = 1,
                            softWrap = false,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = SakanakColors.Primary,
                                fontSize = 14.sp
                            )
                        )
                    }
                }

                BedStatus.PENDING -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(SakanakColors.WarningLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = SakanakColors.Warning,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${bed.bedName} • ${bed.pendingStudentNote ?: "Awaiting Signature"}",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = SakanakColors.TextSecondary,
                                        fontSize = 12.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = bed.pendingStudentName ?: "Pending Agreement",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SakanakColors.TextPrimary,
                                        fontSize = 16.sp
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        SakanakBadge(
                            text = "• Pending",
                            containerColor = SakanakColors.WarningLight,
                            contentColor = SakanakColors.Warning
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Confirm Agreement & Move-In Button
                    Button(
                        onClick = onConfirmMoveIn,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SakanakColors.PrimaryDark),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Confirm",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Confirm Rental Agreement & Move-In",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.sp
                            )
                        )
                    }
                }

                BedStatus.AVAILABLE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFDDF5EF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bed,
                                    contentDescription = null,
                                    tint = SakanakColors.Secondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bed.bedName,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = SakanakColors.TextSecondary,
                                        fontSize = 12.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Ready for Tenant",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SakanakColors.TextPrimary,
                                        fontSize = 16.sp
                                    )
                                )
                                Text(
                                    text = "Listed at ${String.format(Locale.US, "%,d", bed.priceEgp)} EGP/mo",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = SakanakColors.TextMuted,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }

                        SakanakBadge(
                            text = "• Available",
                            containerColor = SakanakColors.SecondaryLight,
                            contentColor = SakanakColors.Secondary
                        )
                    }
                }
            }
        }
    }
}
