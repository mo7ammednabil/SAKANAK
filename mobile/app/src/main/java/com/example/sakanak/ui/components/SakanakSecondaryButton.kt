package com.example.sakanak.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sakanak.ui.theme.SakanakColors
import com.example.sakanak.ui.theme.SakanakComponentShapes
import com.example.sakanak.ui.theme.SakanakDimens

@Composable
fun SakanakSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBackArrow: Boolean = false,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val debouncedClick = rememberDebouncedClick(onClick = onClick)

    Button(
        onClick = if (isLoading) { {} } else debouncedClick,
        modifier = modifier
            .height(SakanakDimens.ButtonHeight)
            .border(
                SakanakDimens.BorderWidth,
                if (enabled) SakanakColors.Border else SakanakColors.Border.copy(alpha = 0.5f),
                SakanakComponentShapes.Button
            ),
        enabled = enabled && !isLoading,
        shape = SakanakComponentShapes.Button,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = SakanakColors.PrimaryDark,
            disabledContainerColor = Color.White.copy(alpha = 0.6f),
            disabledContentColor = SakanakColors.TextMuted
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = SakanakColors.PrimaryDark,
                strokeWidth = 2.5.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBackArrow) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = if (enabled) SakanakColors.PrimaryDark else SakanakColors.TextMuted
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (enabled) SakanakColors.PrimaryDark else SakanakColors.TextMuted
                    )
                )
            }
        }
    }
}
