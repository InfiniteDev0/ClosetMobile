package com.closet.feature.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.closet.domain.model.BodyType
import com.closet.domain.model.Gender
import com.closet.feature.auth.AuthViewModel

@Composable
fun OnboardingScreen(onOnboarded: () -> Unit, viewModel: AuthViewModel = viewModel()) {
    var selectedGender by remember { mutableStateOf<Gender?>(null) }
    var age by remember { mutableStateOf("") }
    var selectedBodyType by remember { mutableStateOf<BodyType?>(null) }

    Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Complete Your Profile", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        // Gender selection (e.g., RadioButtons or Dropdown)
        Text("Gender:")
        Row {
            Gender.values().forEach { gender ->
                RadioButton(
                        selected = selectedGender == gender,
                        onClick = { selectedGender = gender }
                )
                Text(gender.name)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Age input
        OutlinedTextField(
                value = age,
                onValueChange = { age = it },
                label = { Text("Age") },
                modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Body type selection
        Text("Body Type:")
        Row {
            BodyType.values().forEach { bodyType ->
                RadioButton(
                        selected = selectedBodyType == bodyType,
                        onClick = { selectedBodyType = bodyType }
                )
                Text(bodyType.name)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
                onClick = {
                    val ageInt = age.toIntOrNull()
                    if (selectedGender != null && ageInt != null && selectedBodyType != null) {
                        viewModel.updateOnboarding(
                                selectedGender,
                                ageInt,
                                selectedBodyType,
                                onOnboarded
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
        ) { Text("Complete Onboarding") }
    }
}
