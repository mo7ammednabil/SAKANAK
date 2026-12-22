package com.example.sakanak.feature.auth.signup

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sakanak.domain.model.UserRole
import com.example.sakanak.ui.components.SakanakButton
import com.example.sakanak.ui.components.SakanakLogoHeader
import com.example.sakanak.ui.components.SakanakTextField
import com.example.sakanak.ui.theme.SakanakColors

@Composable
fun SignupScreen(
    viewModel: SignupViewModel,
    onNavigateToLogin: () -> Unit,
    onSignupSuccess: (email: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = uiState.currentStep == 2) {
        viewModel.previousStep()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SakanakColors.BackgroundMain)
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top,
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        if (uiState.currentStep == 1) {
            SakanakLogoHeader(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "How will you use SAKANAK?",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = SakanakColors.TextPrimary,
                    fontSize = 24.sp
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            RoleOptionCard(
                title = "Student",
                description = "Find apartments, beds and roommate groups near your university.",
                icon = Icons.Outlined.School,
                isSelected = uiState.selectedRole == UserRole.STUDENT,
                onClick = { viewModel.onRoleSelect(UserRole.STUDENT) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            RoleOptionCard(
                title = "Property Owner",
                description = "List properties, manage beds and review student requests.",
                icon = Icons.Outlined.HomeWork,
                isSelected = uiState.selectedRole == UserRole.PROPERTY_OWNER,
                onClick = { viewModel.onRoleSelect(UserRole.PROPERTY_OWNER) }
            )

            Spacer(modifier = Modifier.height(32.dp))

            SakanakButton(
                text = "Continue",
                showArrow = true,
                onClick = { viewModel.nextStep() }
            )

            Spacer(modifier = Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Already have an account? ",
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

            Spacer(modifier = Modifier.height(32.dp))
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { viewModel.previousStep() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = SakanakColors.TextPrimary
                    )
                }
                SakanakLogoHeader()
                Spacer(modifier = Modifier.width(48.dp))
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Create your account",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = SakanakColors.TextPrimary,
                    fontSize = 26.sp
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            SakanakTextField(
                value = uiState.fullName,
                onValueChange = viewModel::onFullNameChange,
                label = "Full name",
                placeholder = "Full name",
                leadingIcon = Icons.Outlined.Person,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
            )

            Spacer(modifier = Modifier.height(16.dp))

            SakanakTextField(
                value = uiState.email,
                onValueChange = viewModel::onEmailChange,
                label = "Email",
                placeholder = "Email",
                leadingIcon = Icons.Outlined.Email,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Spacer(modifier = Modifier.height(16.dp))

            SakanakTextField(
                value = uiState.phone,
                onValueChange = viewModel::onPhoneChange,
                label = "Phone (01xxxxxxxxx)",
                placeholder = "01xxxxxxxxx",
                leadingIcon = Icons.Outlined.Phone,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                SakanakTextField(
                    value = uiState.password,
                    onValueChange = viewModel::onPasswordChange,
                    label = "Password",
                    placeholder = "Password",
                    leadingIcon = Icons.Outlined.Lock,
                    trailingIcon = if (uiState.isPasswordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                    onTrailingIconClick = viewModel::togglePasswordVisibility,
                    isPassword = true,
                    isPasswordVisible = uiState.isPasswordVisible,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "8+ characters with uppercase, lowercase, a number and a symbol",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SakanakColors.TextSecondary,
                        fontSize = 12.sp
                    )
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

            Spacer(modifier = Modifier.height(28.dp))

            val roleText = if (uiState.selectedRole == UserRole.STUDENT) "student" else "property owner"
            SakanakButton(
                text = "Create account as $roleText",
                isLoading = uiState.isLoading,
                onClick = { viewModel.signup(onSignupSuccess) }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Back to Login",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = SakanakColors.Primary,
                    fontSize = 14.sp
                ),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable { onNavigateToLogin() }
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun RoleOptionCard(
    title: String,
    description: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) SakanakColors.Primary else SakanakColors.Border,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) SakanakColors.PrimaryLight else Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        if (isSelected) SakanakColors.Primary else SakanakColors.SurfaceSecondary,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else SakanakColors.TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = SakanakColors.TextPrimary,
                        fontSize = 16.sp
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SakanakColors.TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(22.dp)
                    .border(
                        width = if (isSelected) 6.dp else 2.dp,
                        color = if (isSelected) SakanakColors.Primary else SakanakColors.Border,
                        shape = CircleShape
                    )
                    .background(Color.White, CircleShape)
            )
        }
    }
}
