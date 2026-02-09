// Create a new package: com.closet.feature.loading

package com.closet.feature.loading

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.closet.domain.model.User
import com.closet.feature.auth.AuthViewModel
import kotlinx.coroutines.delay

@Composable
fun RedirectingLoadingScreen(onRedirect: (User) -> Unit, viewModel: AuthViewModel = viewModel()) {
    LaunchedEffect(Unit) {
        delay(2000) // Simulate loading time
        val user = viewModel.getCurrentUser()
        if (user != null) {
            onRedirect(user)
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                    "Redirecting...",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator()
        }
    }
}

@Composable
fun SettingUpClosetLoadingScreen(onSetupComplete: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(3000) // Simulate setup time
        onSetupComplete()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                    "Setting up your closet",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            // Animated dots
            AnimatedDots()
        }
    }
}

@Composable
fun LoggingOutLoadingScreen(onLoggedOut: () -> Unit, viewModel: AuthViewModel = viewModel()) {
    LaunchedEffect(Unit) {
        delay(2000) // Simulate logout time
        viewModel.signOut() // Assuming you add this to AuthViewModel
        onLoggedOut()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                    "Logging out",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            // Animated dots
            AnimatedDots()
        }
    }
}

@Composable
private fun AnimatedDots() {
    val dots by remember { mutableStateOf("...") }
    var currentDots by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            currentDots =
                    when (currentDots) {
                        "" -> "."
                        "." -> ".."
                        ".." -> "..."
                        else -> ""
                    }
        }
    }

    Text(currentDots, style = MaterialTheme.typography.bodyLarge)
}
