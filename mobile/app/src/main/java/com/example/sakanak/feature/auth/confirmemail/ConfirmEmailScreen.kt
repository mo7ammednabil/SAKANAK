package com.example.sakanak.feature.auth.confirmemail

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sakanak.domain.model.UserRole
import com.example.sakanak.ui.components.SakanakBadge
import com.example.sakanak.ui.components.SakanakButton
import com.example.sakanak.ui.components.SakanakLogoHeader
import com.example.sakanak.ui.components.SakanakSecondaryButton
import com.example.sakanak.ui.components.SakanakTextField
import com.example.sakanak.ui.theme.SakanakColors

@Composable
fun ConfirmEmailScreen(
    viewModel: ConfirmEmailViewModel,
    onVerificationSuccess: (UserRole) -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var otpCode by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SakanakColors.BackgroundMain)
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        SakanakLogoHeader()

        Spacer(modifier = Modifier.height(32.dp))

        // Email Icon Header
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(SakanakColors.PrimaryLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.MarkEmailUnread,
                contentDescription = "Confirm Email",
                tint = SakanakColors.Primary,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Verify your email",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = SakanakColors.TextPrimary,
                fontSize = 24.sp
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "We sent a 6-digit verification OTP code to your email address. Please enter the code below to confirm your account.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = SakanakColors.TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Registered Email Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SakanakColors.Primary.copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = SakanakColors.PrimaryLight.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Email,
                    contentDescription = null,
                    tint = SakanakColors.Primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = uiState.email.ifBlank { "your email" },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = SakanakColors.PrimaryDark,
                        fontSize = 15.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        SakanakTextField(
            value = otpCode,
            onValueChange = { input ->
                if (input.length <= 6 && input.all { it.isDigit() }) {
                    otpCode = input
                }
            },
            label = "6-Digit OTP Code",
            placeholder = "123456",
            leadingIcon = Icons.Outlined.Lock,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(16.dp))

        uiState.resendSuccessMessage?.let { msg ->
            SakanakBadge(
                text = msg,
                icon = Icons.Filled.CheckCircle,
                containerColor = SakanakColors.SecondaryLight,
                contentColor = SakanakColors.Secondary,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        uiState.errorMessage?.let { error ->
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = SakanakColors.Error,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Confirm OTP Button
        SakanakButton(
            text = "Confirm OTP",
            showArrow = true,
            isLoading = uiState.isCheckingVerification,
            onClick = { viewModel.confirmOtp(otpCode, onVerificationSuccess) }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Resend Verification Email Button with Cooldown
        val resendText = if (uiState.cooldownSeconds > 0) {
            "Resend OTP in ${uiState.cooldownSeconds}s"
        } else {
            "Resend OTP Code"
        }

        SakanakSecondaryButton(
            text = resendText,
            enabled = uiState.cooldownSeconds == 0 && !uiState.isResendingEmail,
            isLoading = uiState.isResendingEmail,
            onClick = { viewModel.resendVerificationEmail() },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(28.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Back to ",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = SakanakColors.TextSecondary,
                    fontSize = 14.sp
                )
            )
            Text(
                text = "Log In",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = SakanakColors.Primary,
                    fontSize = 14.sp
                ),
                modifier = Modifier.clickable { onNavigateToLogin() }
            )
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}
