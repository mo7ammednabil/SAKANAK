package com.example.sakanak.feature.owner.editproperty

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.sakanak.core.common.Constants
import com.example.sakanak.ui.components.UNIVERSITIES
import com.example.sakanak.ui.components.formatUniversityName
import com.example.sakanak.ui.components.OwnerTopAppBar
import com.example.sakanak.ui.components.SakanakButton
import com.example.sakanak.ui.components.SakanakTextField
import com.example.sakanak.ui.theme.SakanakColors

private val editAmenitiesList = listOf(
    "Wi-Fi", "AC", "Washing Machine", "Desk", "Kitchen", "Heater"
)

private val editHouseRulesList = listOf(
    "No smoking inside",
    "Quiet hours",
    "Valid university ID required",
    "No pets allowed"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditPropertyScreen(
    viewModel: EditPropertyViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var universityMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onSuccess()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            OwnerTopAppBar(
                title = "Edit Property",
                subtitle = null,
                showBackButton = true,
                onBackClick = onNavigateBack,
                onProfileClick = onNavigateToProfile
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = SakanakColors.Primary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SakanakColors.BackgroundMain)
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SakanakTextField(
                    value = uiState.title,
                    onValueChange = viewModel::updateTitle,
                    label = "Property Title",
                    placeholder = "e.g. Dokki Student Flat",
                    leadingIcon = Icons.Outlined.Home
                )

                SakanakTextField(
                    value = uiState.description,
                    onValueChange = viewModel::updateDescription,
                    label = "Description",
                    placeholder = "Describe the apartment...",
                    leadingIcon = Icons.Outlined.Description
                )

                SakanakTextField(
                    value = uiState.monthlyPriceEgp,
                    onValueChange = viewModel::updatePrice,
                    label = "Monthly Price (EGP)",
                    placeholder = "4500",
                    leadingIcon = Icons.Outlined.AttachMoney,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Text(
                    text = "Property Type",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Apartment", "Shared Room").forEach { type ->
                        FilterChip(
                            selected = uiState.propertyType == type,
                            onClick = { viewModel.updatePropertyType(type) },
                            label = { Text(type) }
                        )
                    }
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    SakanakTextField(
                        value = uiState.university
                            .takeIf { it.isNotBlank() }
                            ?.let(::formatUniversityName)
                            ?: "",
                        onValueChange = {},
                        label = "Nearby University",
                        placeholder = "Choose university",
                        leadingIcon = Icons.Outlined.School,
                        trailingIcon = Icons.Outlined.School,
                        onTrailingIconClick = { universityMenuExpanded = true }
                    )
                    DropdownMenu(
                        expanded = universityMenuExpanded,
                        onDismissRequest = { universityMenuExpanded = false },
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = Color.White
                    ) {
                        UNIVERSITIES.forEach { university ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = formatUniversityName(university),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = SakanakColors.TextPrimary
                                        )
                                    )
                                },
                                onClick = {
                                    viewModel.updateUniversity(university)
                                    universityMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                SakanakTextField(
                    value = uiState.area,
                    onValueChange = viewModel::updateArea,
                    label = "Area / District",
                    placeholder = "Dokki",
                    leadingIcon = Icons.Outlined.LocationOn
                )

                SakanakTextField(
                    value = uiState.city,
                    onValueChange = viewModel::updateCity,
                    label = "City",
                    placeholder = "Cairo",
                    leadingIcon = Icons.Outlined.LocationOn
                )

                SakanakTextField(
                    value = uiState.address,
                    onValueChange = viewModel::updateAddress,
                    label = "Street Address",
                    placeholder = "12 El-Tahrir St, Dokki",
                    leadingIcon = Icons.Outlined.LocationOn
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SakanakTextField(
                        value = uiState.latitudeText,
                        onValueChange = viewModel::updateLatitude,
                        label = "Latitude",
                        placeholder = "30.0444",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    SakanakTextField(
                        value = uiState.longitudeText,
                        onValueChange = viewModel::updateLongitude,
                        label = "Longitude",
                        placeholder = "31.2357",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                SakanakTextField(
                    value = uiState.distanceMinutes.toString(),
                    onValueChange = viewModel::updateDistanceMinutes,
                    label = "Minutes to campus",
                    placeholder = "10",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Text(
                    text = "Who can book",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("any" to "Anyone", "male" to "Male only", "female" to "Female only").forEach { option ->
                        FilterChip(
                            selected = uiState.genderPolicy == option.first,
                            onClick = { viewModel.updateGenderPolicy(option.first) },
                            label = { Text(option.second) }
                        )
                    }
                }

                SakanakTextField(
                    value = uiState.bathroomsCount.toString(),
                    onValueChange = { value ->
                        value.toIntOrNull()?.let(viewModel::updateBathroomsCount)
                    },
                    label = "Bathrooms",
                    placeholder = "1",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Text(
                    text = "Amenities",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    editAmenitiesList.forEach { amenity ->
                        val selected = uiState.amenities.contains(amenity)
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.toggleAmenity(amenity) },
                            label = { Text(amenity) }
                        )
                    }
                }

                Text(
                    text = "House Rules",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    editHouseRulesList.forEach { rule ->
                        FilterChip(
                            selected = uiState.houseRules.contains(rule),
                            onClick = { viewModel.toggleHouseRule(rule) },
                            label = { Text(rule) }
                        )
                    }
                }

                if (uiState.houseRules.contains("Quiet hours")) {
                    SakanakTextField(
                        value = uiState.quietHoursFrom,
                        onValueChange = viewModel::updateQuietHoursFrom,
                        label = "Quiet hours start",
                        placeholder = "22:00"
                    )
                }

                val photoPickerLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetMultipleContents()
                ) { uris: List<Uri> ->
                    if (uris.isNotEmpty()) {
                        viewModel.addImages(uris.map { it.toString() })
                    }
                }

                Text(
                    text = "Photos",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .size(96.dp)
                            .clickable { photoPickerLauncher.launch("image/*") },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SakanakColors.PrimaryLight)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddAPhoto,
                                contentDescription = "Add Photos",
                                tint = SakanakColors.Primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Add",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SakanakColors.Primary
                                )
                            )
                        }
                    }

                    uiState.images.forEachIndexed { index, url ->
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, SakanakColors.Border, RoundedCornerShape(12.dp))
                        ) {
                            AsyncImage(
                                model = Constants.buildImageUrl(url),
                                contentDescription = "Property Photo ${index + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(22.dp)
                                    .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                                    .clickable { viewModel.removeImage(url) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove Photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                uiState.errorMessage?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall.copy(color = SakanakColors.Error)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                val context = LocalContext.current
                SakanakButton(
                    text = "Save Changes",
                    isLoading = uiState.isSaving,
                    onClick = { viewModel.saveChanges(context) }
                )
            }
        }
    }
}

