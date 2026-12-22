package com.example.sakanak.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.Female
import androidx.compose.material.icons.outlined.Male
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.sakanak.core.common.Constants
import com.example.sakanak.ui.theme.SakanakColors
import com.example.sakanak.ui.theme.SakanakComponentShapes
import com.example.sakanak.ui.theme.SakanakDimens

val UNIVERSITIES = listOf(
    "du_nuba", "du_coll", "du_nati", "cairo_univ", "ain_shams", "alex_univ",
    "mansoura_univ", "tanta_univ", "zagazig_univ", "assiut_univ", "menoufia_univ",
    "benha_univ", "helwan_univ", "suez_canal", "minia_univ", "fayoum_univ",
    "beni_suef", "sohag_univ", "aswan_univ", "port_said", "suez_univ",
    "damietta_univ", "kafr_el_sheikh", "sadat_city", "matrouh_univ", "new_valley",
    "luxor_univ", "south_valley", "arish_univ", "other"
)

fun formatUniversityName(raw: String): String {
    return when (raw) {
        "du_nuba" -> "Nuba University"
        "du_coll" -> "Dominican University College"
        "du_nati" -> "National University"
        "cairo_univ" -> "Cairo University"
        "ain_shams" -> "Ain Shams University"
        "alex_univ" -> "Alexandria University"
        "mansoura_univ" -> "Mansoura University"
        "tanta_univ" -> "Tanta University"
        "zagazig_univ" -> "Zagazig University"
        "assiut_univ" -> "Assiut University"
        "menoufia_univ" -> "Menoufia University"
        "benha_univ" -> "Benha University"
        "helwan_univ" -> "Helwan University"
        "suez_canal" -> "Suez Canal University"
        "minia_univ" -> "Minia University"
        "fayoum_univ" -> "Fayoum University"
        "beni_suef" -> "Beni-Suef University"
        "sohag_univ" -> "Sohag University"
        "aswan_univ" -> "Aswan University"
        "port_said" -> "Port Said University"
        "suez_univ" -> "Suez University"
        "damietta_univ" -> "Damietta University"
        "kafr_el_sheikh" -> "Kafr El-Sheikh University"
        "sadat_city" -> "University of Sadat City"
        "matrouh_univ" -> "Matrouh University"
        "new_valley" -> "New Valley University"
        "luxor_univ" -> "Luxor University"
        "south_valley" -> "South Valley University"
        "arish_univ" -> "Arish University"
        "other" -> "Other"
        else -> raw
    }
}

@Composable
fun InitialsAvatar(
    name: String,
    avatarUrl: String?,
    modifier: Modifier = Modifier,
    size: Int = 80,
    fontSize: Int = 28,
    onClick: (() -> Unit)? = null
) {
    val firstLetter = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "U"
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(SakanakColors.Primary)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (!avatarUrl.isNullOrBlank()) {
            AsyncImage(
                model = Constants.buildImageUrl(avatarUrl),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = firstLetter,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = fontSize.sp
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileBottomSheet(
    isOwner: Boolean = false,
    currentName: String,
    currentPhone: String,
    currentGender: String = "",
    currentUniversity: String = "",
    currentFaculty: String = "",
    currentAvatarUrl: String?,
    onSaveStudent: ((name: String, phone: String, gender: String, university: String, faculty: String, avatarUrl: String?) -> Unit)? = null,
    onSaveOwner: ((name: String, phone: String, gender: String, avatarUrl: String?) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SakanakColors.BackgroundMain,
        contentColor = SakanakColors.TextPrimary
    ) {
        if (isOwner) {
            OwnerEditProfileContent(
                currentName = currentName,
                currentPhone = currentPhone,
                currentGender = currentGender,
                currentAvatarUrl = currentAvatarUrl,
                onSave = { name, phone, gender, avatarUrl ->
                    onSaveOwner?.invoke(name, phone, gender, avatarUrl)
                },
                onDismiss = onDismiss
            )
        } else {
            StudentEditProfileContent(
                currentName = currentName,
                currentPhone = currentPhone,
                currentGender = currentGender,
                currentUniversity = currentUniversity,
                currentFaculty = currentFaculty,
                currentAvatarUrl = currentAvatarUrl,
                onSave = { name, phone, gender, university, faculty, avatarUrl ->
                    onSaveStudent?.invoke(name, phone, gender, university, faculty, avatarUrl)
                },
                onDismiss = onDismiss
            )
        }
    }
}

@Composable
fun StudentEditProfileContent(
    currentName: String,
    currentPhone: String,
    currentGender: String,
    currentUniversity: String,
    currentFaculty: String,
    currentAvatarUrl: String?,
    onSave: (name: String, phone: String, gender: String, university: String, faculty: String, avatarUrl: String?) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var phone by remember { mutableStateOf(currentPhone) }
    var gender by remember { mutableStateOf(currentGender) }
    var university by remember { mutableStateOf(currentUniversity) }
    var faculty by remember { mutableStateOf(currentFaculty) }
    var avatarUrl by remember { mutableStateOf(currentAvatarUrl) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            avatarUrl = uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Edit Student Profile",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = SakanakColors.TextPrimary
                )
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close",
                    tint = SakanakColors.TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Avatar Picker Box
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, SakanakColors.Primary, CircleShape)
                    .clickable { photoPickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                InitialsAvatar(
                    name = name.ifBlank { currentName },
                    avatarUrl = avatarUrl,
                    size = 90,
                    fontSize = 32
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = "Change Photo",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            TextButton(onClick = { photoPickerLauncher.launch("image/*") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.PhotoLibrary,
                        contentDescription = null,
                        tint = SakanakColors.Primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Change Photo",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = SakanakColors.Primary
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 1. Full Name
        SakanakTextField(
            value = name,
            onValueChange = { name = it },
            label = "Full Name",
            placeholder = "Enter full name",
            leadingIcon = Icons.Filled.Person
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Phone Number
        SakanakTextField(
            value = phone,
            onValueChange = { phone = it },
            label = "Phone Number",
            placeholder = "01xxxxxxxxx",
            leadingIcon = Icons.Filled.Phone,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Gender
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Gender",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = SakanakColors.TextPrimary,
                    fontSize = 13.sp
                ),
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val isMale = gender.equals("male", ignoreCase = true)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { gender = "male" }
                        .border(
                            width = if (isMale) 1.5.dp else 1.dp,
                            color = if (isMale) SakanakColors.Primary else SakanakColors.Border,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isMale) SakanakColors.PrimaryLight else Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Male,
                            contentDescription = null,
                            tint = if (isMale) SakanakColors.Primary else SakanakColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Male",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isMale) FontWeight.Bold else FontWeight.Medium,
                                color = if (isMale) SakanakColors.Primary else SakanakColors.TextPrimary
                            )
                        )
                    }
                }

                val isFemale = gender.equals("female", ignoreCase = true)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { gender = "female" }
                        .border(
                            width = if (isFemale) 1.5.dp else 1.dp,
                            color = if (isFemale) SakanakColors.Primary else SakanakColors.Border,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isFemale) SakanakColors.PrimaryLight else Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Female,
                            contentDescription = null,
                            tint = if (isFemale) SakanakColors.Primary else SakanakColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Female",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isFemale) FontWeight.Bold else FontWeight.Medium,
                                color = if (isFemale) SakanakColors.Primary else SakanakColors.TextPrimary
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 4. University Dropdown
        UniversityDropdown(
            selectedUniversity = university,
            onUniversitySelected = { university = it }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 5. Faculty Field
        SakanakTextField(
            value = faculty,
            onValueChange = { faculty = it },
            label = "Faculty / College",
            placeholder = "e.g. Engineering",
            leadingIcon = Icons.Filled.Work
        )

        Spacer(modifier = Modifier.height(24.dp))

        SakanakButton(
            text = "Save Changes",
            onClick = {
                onSave(
                    name.ifBlank { currentName },
                    phone.ifBlank { currentPhone },
                    gender,
                    university.ifBlank { currentUniversity },
                    faculty.ifBlank { currentFaculty },
                    avatarUrl
                )
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun OwnerEditProfileContent(
    currentName: String,
    currentPhone: String,
    currentGender: String,
    currentAvatarUrl: String?,
    onSave: (name: String, phone: String, gender: String, avatarUrl: String?) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var phone by remember { mutableStateOf(currentPhone) }
    var gender by remember { mutableStateOf(currentGender) }
    var avatarUrl by remember { mutableStateOf(currentAvatarUrl) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            avatarUrl = uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Edit Owner Profile",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = SakanakColors.TextPrimary
                )
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close",
                    tint = SakanakColors.TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Avatar Picker Box
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, SakanakColors.Primary, CircleShape)
                    .clickable { photoPickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                InitialsAvatar(
                    name = name.ifBlank { currentName },
                    avatarUrl = avatarUrl,
                    size = 90,
                    fontSize = 32
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = "Change Photo",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            TextButton(onClick = { photoPickerLauncher.launch("image/*") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.PhotoLibrary,
                        contentDescription = null,
                        tint = SakanakColors.Primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Change Photo",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = SakanakColors.Primary
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 1. Full Name
        SakanakTextField(
            value = name,
            onValueChange = { name = it },
            label = "Full Name",
            placeholder = "Enter full name",
            leadingIcon = Icons.Filled.Person
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Phone Number
        SakanakTextField(
            value = phone,
            onValueChange = { phone = it },
            label = "Phone Number",
            placeholder = "01xxxxxxxxx",
            leadingIcon = Icons.Filled.Phone,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Gender
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Gender",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = SakanakColors.TextPrimary,
                    fontSize = 13.sp
                ),
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val isMale = gender.equals("male", ignoreCase = true)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { gender = "male" }
                        .border(
                            width = if (isMale) 1.5.dp else 1.dp,
                            color = if (isMale) SakanakColors.Primary else SakanakColors.Border,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isMale) SakanakColors.PrimaryLight else Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Male,
                            contentDescription = null,
                            tint = if (isMale) SakanakColors.Primary else SakanakColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Male",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isMale) FontWeight.Bold else FontWeight.Medium,
                                color = if (isMale) SakanakColors.Primary else SakanakColors.TextPrimary
                            )
                        )
                    }
                }

                val isFemale = gender.equals("female", ignoreCase = true)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { gender = "female" }
                        .border(
                            width = if (isFemale) 1.5.dp else 1.dp,
                            color = if (isFemale) SakanakColors.Primary else SakanakColors.Border,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isFemale) SakanakColors.PrimaryLight else Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Female,
                            contentDescription = null,
                            tint = if (isFemale) SakanakColors.Primary else SakanakColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Female",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isFemale) FontWeight.Bold else FontWeight.Medium,
                                color = if (isFemale) SakanakColors.Primary else SakanakColors.TextPrimary
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        SakanakButton(
            text = "Save Changes",
            onClick = {
                onSave(
                    name.ifBlank { currentName },
                    phone.ifBlank { currentPhone },
                    gender,
                    avatarUrl
                )
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun UniversityDropdown(
    selectedUniversity: String,
    onUniversitySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "University",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = SakanakColors.TextPrimary,
                fontSize = 13.sp
            ),
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(SakanakDimens.InputHeight)
                .background(Color.White, SakanakComponentShapes.InputField)
                .border(SakanakDimens.BorderWidth, SakanakColors.Border, SakanakComponentShapes.InputField)
                .clickable { expanded = true }
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.School,
                        contentDescription = null,
                        tint = SakanakColors.TextSecondary,
                        modifier = Modifier.padding(end = 10.dp)
                    )
                    Text(
                        text = if (selectedUniversity.isBlank()) "Select University" else formatUniversityName(selectedUniversity),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (selectedUniversity.isBlank()) SakanakColors.TextMuted else SakanakColors.TextPrimary
                        )
                    )
                }
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = SakanakColors.TextSecondary
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(280.dp),
                containerColor = Color.White
            ) {
                UNIVERSITIES.forEach { uniKey ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = formatUniversityName(uniKey),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = SakanakColors.TextPrimary
                                )
                            )
                        },
                        onClick = {
                            onUniversitySelected(uniKey)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
