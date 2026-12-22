package com.example.sakanak.feature.auth.forgotpassword

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sakanak.ui.components.SakanakBadge
import com.example.sakanak.ui.components.SakanakButton
import com.example.sakanak.ui.components.SakanakTextField
import com.example.sakanak.ui.theme.SakanakColors

@Composable
fun ForgotPasswordScreen(
    viewModel: ForgotPasswordViewModel,
    onNavigateBackToLogin: () -> Unit,
    onResetCodeSent: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var otpCode by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SakanakColors.BackgroundMain)
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Top Navigation Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(SakanakColors.PrimaryLight, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = onNavigateBackToLogin) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = SakanakColors.TextPrimary
                    )
                }
            }

            SakanakBadge(
                text = "Secure Recovery",
                icon = Icons.Filled.CheckCircle,
                containerColor = SakanakColors.SecondaryLight,
                contentColor = SakanakColors.Secondary
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Header Icon Box
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(SakanakColors.PrimaryLight, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box {
                Icon(
                    imageVector = Icons.Filled.LockReset,
                    contentDescription = null,
                    tint = SakanakColors.Primary,
                    modifier = Modifier.size(36.dp)
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
                        .background(SakanakColors.Secondary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Reset Password",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = SakanakColors.TextPrimary,
                fontSize = 26.sp
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Enter your registered email address and we will send you an OTP verification code to reset your password.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = SakanakColors.TextSecondary,
                fontSize = 14.sp
            )
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Reset Form Card Container
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SakanakColors.PrimaryLight)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                SakanakTextField(
                    value = uiState.email,
                    onValueChange = viewModel::onEmailChange,
                    label = "Email Address",
                    placeholder = "student@university.edu",
                    leadingIcon = Icons.Outlined.Email,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                if (uiState.isSuccess) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "An OTP code was sent if the email is registered. Enter the OTP and your new password below:",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SakanakColors.Secondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    SakanakTextField(
                        value = otpCode,
                        onValueChange = { input ->
                            if (input.length <= 6 && input.all { it.isDigit() }) otpCode = input
                        },
                        label = "6-Digit OTP Code",
                        placeholder = "123456",
                        leadingIcon = Icons.Outlined.Lock,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    SakanakTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = "New Password",
                        placeholder = "••••••••",
                        leadingIcon = Icons.Outlined.Lock,
                        isPassword = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    SakanakButton(
                        text = "Update Password",
                        showArrow = true,
                        onClick = {
                            viewModel.resetPassword(otpCode, newPassword, onResetCodeSent)
                        }
                    )
                } else {
                    uiState.errorMessage?.let { error ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = SakanakColors.Error,
                                fontSize = 12.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    SakanakButton(
                        text = "Send Reset Code",
                        showArrow = true,
                        onClick = { viewModel.sendResetCode() }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateBackToLogin() },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = SakanakColors.Primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Back to Login",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = SakanakColors.Primary,
                    fontSize = 14.sp
                )
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
