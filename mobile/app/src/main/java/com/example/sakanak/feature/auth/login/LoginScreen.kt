package com.example.sakanak.feature.auth.login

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sakanak.domain.model.UserRole
import com.example.sakanak.ui.components.SakanakButton
import com.example.sakanak.ui.components.SakanakLogoHeader
import com.example.sakanak.ui.components.SakanakTextField
import com.example.sakanak.ui.theme.SakanakColors

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateToSignup: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onLoginSuccess: (UserRole) -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToConfirmEmail: ((email: String) -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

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

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Welcome back",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = SakanakColors.TextPrimary,
                fontSize = 24.sp
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Sign in to continue your student housing search",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = SakanakColors.TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        )

        Spacer(modifier = Modifier.height(28.dp))

        SakanakTextField(
            value = uiState.emailOrPhone,
            onValueChange = viewModel::onEmailOrPhoneChange,
            label = "Email or Phone",
            placeholder = "student@university.edu",
            leadingIcon = Icons.Outlined.Email,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(16.dp))

        SakanakTextField(
            value = uiState.password,
            onValueChange = viewModel::onPasswordChange,
            label = "Password",
            placeholder = "Enter your password",
            leadingIcon = Icons.Outlined.Lock,
            trailingIcon = if (uiState.isPasswordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
            onTrailingIconClick = viewModel::togglePasswordVisibility,
            isPassword = true,
            isPasswordVisible = uiState.isPasswordVisible,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = "Forgot Password?",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = SakanakColors.Primary,
                    fontSize = 13.sp
                ),
                modifier = Modifier.clickable { onNavigateToForgotPassword() }
            )
        }

        uiState.errorMessage?.let { error ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = SakanakColors.Error,
                    fontSize = 12.sp
                )
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        SakanakButton(
            text = "Log In",
            isLoading = uiState.isLoading,
            onClick = {
                viewModel.login(
                    onSuccess = onLoginSuccess,
                    onUnverifiedEmail = { unverifiedEmail ->
                        onNavigateToConfirmEmail?.invoke(unverifiedEmail)
                    }
                )
            }
        )

        Spacer(modifier = Modifier.height(28.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Don't have an account? ",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = SakanakColors.TextSecondary,
                    fontSize = 14.sp
                )
            )
            Text(
                text = "Sign Up",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = SakanakColors.Primary,
                    fontSize = 14.sp
                ),
                modifier = Modifier.clickable { onNavigateToSignup() }
            )
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}
