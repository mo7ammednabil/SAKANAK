package com.example.sakanak.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val SakanakShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),  // Badges, small tags
    small = RoundedCornerShape(12.dp),      // Buttons, inputs, search bar
    medium = RoundedCornerShape(16.dp),     // Property cards, general cards
    large = RoundedCornerShape(20.dp),      // Dialogs, large containers
    extraLarge = RoundedCornerShape(24.dp)  // [Estimate]
)

object SakanakComponentShapes {
    val Badge = RoundedCornerShape(8.dp)
    val Button = RoundedCornerShape(12.dp)
    val InputField = RoundedCornerShape(12.dp)
    val SearchBar = RoundedCornerShape(12.dp)
    val Card = RoundedCornerShape(16.dp)
    val CardImage = RoundedCornerShape(12.dp)
    val BottomSheet = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    val Dialog = RoundedCornerShape(20.dp)
    val FilterChip = CircleShape
    val Avatar = CircleShape
}
