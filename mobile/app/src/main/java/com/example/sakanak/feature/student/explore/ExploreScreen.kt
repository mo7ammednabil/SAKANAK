package com.example.sakanak.feature.student.explore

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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sakanak.domain.model.FilterOptions
import com.example.sakanak.domain.model.Property
import com.example.sakanak.ui.components.UNIVERSITIES
import com.example.sakanak.ui.components.formatUniversityName
import com.example.sakanak.ui.components.PropertyCard
import com.example.sakanak.ui.components.SakanakButton
import com.example.sakanak.ui.components.StudentBottomNavBar
import com.example.sakanak.ui.components.StudentTopAppBar
import com.example.sakanak.ui.theme.SakanakColors
import com.example.sakanak.ui.theme.SakanakDimens
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    viewModel: ExploreViewModel,
    onNavigateToRoute: (String) -> Unit,
    onNavigateToPropertyDetails: (String) -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            StudentTopAppBar(
                title = "SAKANAK",
                subtitle = "Explore",
                onNotificationClick = onNavigateToNotifications,
                onProfileClick = onNavigateToProfile
            )
        },
        bottomBar = {
            StudentBottomNavBar(
                currentRoute = "explore",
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
            // Search Input Row with Filter Count Icon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search",
                            tint = SakanakColors.TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (uiState.searchQuery.isEmpty()) {
                                Text(
                                    text = "Search area, title...",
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

            }

            // Results count
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${uiState.properties.size} verified stays",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SakanakColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                )


            }

            Spacer(modifier = Modifier.height(8.dp))

            ExploreFilterBar(uiState = uiState, viewModel = viewModel)

            Spacer(modifier = Modifier.height(12.dp))

            // Properties List or Map View
            if (uiState.viewMode == ExploreViewMode.LIST) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    if (uiState.properties.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "No properties found",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SakanakColors.TextPrimary
                                    )
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Try adjusting or clearing your filters.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = SakanakColors.TextSecondary
                                    )
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                TextButton(onClick = viewModel::clearAllFilters) {
                                    Text("Clear All Filters", color = SakanakColors.Primary)
                                }
                            }
                        }
                    } else {
                        uiState.properties.forEach { property ->
                            PropertyCard(
                                property = property,
                                onClick = { onNavigateToPropertyDetails(property.id) },
                                onFavoriteClick = { viewModel.toggleFavorite(property.id) }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            } else {
                // Placeholder Map View
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SakanakColors.SurfaceSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Map View • ${uiState.properties.size} Stays Pinpoint",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = SakanakColors.TextPrimary
                        )
                    )
                }
            }
        }
    }

    if (uiState.isFilterSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.toggleFilterSheet(false) },
            sheetState = sheetState,
            containerColor = SakanakColors.BackgroundMain,
            contentColor = SakanakColors.TextPrimary
        ) {
            FilterBottomSheetContent(
                currentFilters = uiState.filterOptions,
                onApply = { newFilters ->
                    viewModel.applyFilters(newFilters)
                },
                onClear = {
                    viewModel.clearAllFilters()
                }
            )
        }
    }
}

@Composable
private fun ExploreFilterBar(
    uiState: ExploreUiState,
    viewModel: ExploreViewModel
) {
    val filters = uiState.filterOptions
    val typeLabel = when (filters.roomType) {
        "sharedRoom" -> "Shared room"
        "apartment" -> "Apartment"
        else -> "All types"
    }
    val maxPriceLabel = filters.maxPriceEgp?.let {
        "Under ${String.format(Locale.US, "%,d", it)}"
    } ?: "Any price"
    val sortLabel = when (filters.sort) {
        "priceAsc" -> "Price ↑"
        "priceDesc" -> "Price ↓"
        "newest" -> "Newest"
        else -> "Recommended"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterSelect(
                selectedLabel = typeLabel,
                options = listOf(
                    "" to "All types",
                    "apartment" to "Apartment",
                    "sharedRoom" to "Shared room"
                ),
                onSelect = viewModel::setPropertyType
            )
            FilterSelect(
                selectedLabel = filters.university?.let(::formatUniversityName) ?: "Any university",
                options = listOf("" to "Any university") +
                    UNIVERSITIES.map { it to formatUniversityName(it) },
                onSelect = viewModel::setUniversity
            )
            FilterSelect(
                selectedLabel = maxPriceLabel,
                options = listOf(
                    "" to "Any price",
                    "3000" to "Under 3,000",
                    "4000" to "Under 4,000",
                    "5000" to "Under 5,000",
                    "7000" to "Under 7,000"
                ),
                onSelect = { value ->
                    viewModel.setMaxPrice(value.toIntOrNull())
                }
            )
            FilterSelect(
                selectedLabel = sortLabel,
                options = listOf(
                    "recommended" to "Recommended",
                    "priceAsc" to "Price ↑",
                    "priceDesc" to "Price ↓",
                    "newest" to "Newest"
                ),
                onSelect = viewModel::setSort
            )
            TextButton(onClick = viewModel::clearAllFilters) {
                Text("Reset", color = SakanakColors.Primary)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "Wi-Fi" to "wifi",
                "AC" to "ac",
                "Washing Machine" to "washingMachine",
                "Desk" to "desk",
                "Kitchen" to "kitchen",
                "Heater" to "heater"
            ).forEach { (label, wire) ->
                FilterChipPill(
                    text = label,
                    isSelected = filters.selectedAmenities.contains(wire),
                    onToggle = { viewModel.toggleAmenity(wire) }
                )
            }
        }
    }
}

@Composable
private fun FilterSelect(
    selectedLabel: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = selectedLabel,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    color = SakanakColors.TextPrimary
                )
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = null,
                tint = SakanakColors.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = Color.White
        ) {
            options.forEach { (value, label) ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = SakanakColors.TextPrimary
                            )
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(value)
                    }
                )
            }
        }
    }
}

@Composable
fun FilterChipPill(
    text: String,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) SakanakColors.PrimaryLight else Color.White
        ),
        modifier = Modifier
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) SakanakColors.Primary else SakanakColors.Border,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onToggle() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) SakanakColors.Primary else SakanakColors.TextPrimary,
                    fontSize = 12.sp
                )
            )
            if (isSelected) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Remove",
                    tint = SakanakColors.Primary,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
fun FilterBottomSheetContent(
    currentFilters: FilterOptions,
    onApply: (FilterOptions) -> Unit,
    onClear: () -> Unit
) {
    var maxPrice by remember { mutableStateOf(currentFilters.maxPriceEgp ?: 5000) }
    var selectedRoomType by remember { mutableStateOf(currentFilters.roomType ?: "Any") }
    var reqAc by remember { mutableStateOf(currentFilters.requiresAc) }
    var reqWifi by remember { mutableStateOf(currentFilters.requiresWifi) }
    var reqFurnished by remember { mutableStateOf(currentFilters.requiresFurnished) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Filter Stays",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            )
            TextButton(onClick = {
                maxPrice = 5000
                selectedRoomType = "Any"
                reqAc = false
                reqWifi = false
                reqFurnished = false
                onClear()
            }) {
                Text("Reset All", color = SakanakColors.Error)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Max Price
        Text(
            text = "Max Monthly Price: $maxPrice EGP",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(2500, 3500, 4500, 6000).forEach { price ->
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { maxPrice = price }
                        .border(
                            width = if (maxPrice == price) 1.5.dp else 1.dp,
                            color = if (maxPrice == price) SakanakColors.Primary else SakanakColors.Border,
                            shape = RoundedCornerShape(10.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (maxPrice == price) SakanakColors.PrimaryLight else Color.White
                    )
                ) {
                    Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "< $price",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (maxPrice == price) SakanakColors.Primary else SakanakColors.TextPrimary
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Room Type
        Text(
            text = "Room / Stay Type",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Any", "Entire Apt", "Single Bed", "Shared Bed").forEach { type ->
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedRoomType = type }
                        .border(
                            width = if (selectedRoomType == type) 1.5.dp else 1.dp,
                            color = if (selectedRoomType == type) SakanakColors.Primary else SakanakColors.Border,
                            shape = RoundedCornerShape(10.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedRoomType == type) SakanakColors.PrimaryLight else Color.White
                    )
                ) {
                    Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = type,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (selectedRoomType == type) SakanakColors.Primary else SakanakColors.TextPrimary,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Key Amenities (AC, Wi-Fi, Furnished)
        Text(
            text = "Must-Have Amenities",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChipPill("AC", isSelected = reqAc, onToggle = { reqAc = !reqAc })
            FilterChipPill("Wi-Fi", isSelected = reqWifi, onToggle = { reqWifi = !reqWifi })
            FilterChipPill("Furnished", isSelected = reqFurnished, onToggle = { reqFurnished = !reqFurnished })
        }

        Spacer(modifier = Modifier.height(28.dp))

        SakanakButton(
            text = "Apply Filters",
            onClick = {
                onApply(
                    currentFilters.copy(
                        maxPriceEgp = maxPrice,
                        roomType = if (selectedRoomType == "Any") null else selectedRoomType,
                        requiresAc = reqAc,
                        requiresWifi = reqWifi,
                        requiresFurnished = reqFurnished
                    )
                )
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}
