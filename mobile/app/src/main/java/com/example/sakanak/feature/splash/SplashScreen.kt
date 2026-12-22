package com.example.sakanak.feature.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sakanak.domain.model.UserRole
import com.example.sakanak.ui.components.SakanakLogoHeader
import com.example.sakanak.ui.theme.SakanakColors

@Composable
fun SplashScreen(
    viewModel: SplashViewModel,
    onNavigateToOnboarding: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToHome: (UserRole) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            SplashUiState.NavigateToOnboarding -> onNavigateToOnboarding()
            SplashUiState.NavigateToLogin -> onNavigateToLogin()
            is SplashUiState.NavigateToHome -> onNavigateToHome(state.role)
            SplashUiState.Loading -> {}
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SakanakColors.BackgroundMain)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SakanakLogoHeader()

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "SAKANAK",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = SakanakColors.TextPrimary,
                letterSpacing = 1.sp,
                fontSize = 26.sp
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Trusted Student Housing in Egypt",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = SakanakColors.TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        )
    }
}
