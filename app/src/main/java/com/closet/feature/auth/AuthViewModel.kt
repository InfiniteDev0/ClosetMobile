package com.closet.feature.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.closet.data.repository.AuthRepositoryImpl
import com.closet.domain.model.BodyType
import com.closet.domain.model.Gender
import com.closet.domain.model.User
import com.closet.domain.model.UserStatus
import com.closet.domain.repository.AuthRepository
import kotlinx.coroutines.launch

enum class AuthMode {
    SignIn,
    Register
}

data class AuthUiState(
        val email: String = "",
        val password: String = "",
        val name: String = "",
        val showEmailForm: Boolean = false,
        val mode: AuthMode = AuthMode.SignIn,
        val error: String = "",
        val loading: Boolean = false,
        val previousUser: User? = null
)

class AuthViewModel : ViewModel() {
    private val authRepository: AuthRepository = AuthRepositoryImpl()

    var uiState by mutableStateOf(AuthUiState())
        private set

    val isSignIn: Boolean
        get() = uiState.mode == AuthMode.SignIn

    fun updateEmail(email: String) {
        uiState = uiState.copy(email = email)
    }

    fun updatePassword(password: String) {
        uiState = uiState.copy(password = password)
    }

    fun updateName(name: String) {
        uiState = uiState.copy(name = name)
    }

    fun showEmailForm() {
        uiState = uiState.copy(showEmailForm = true)
    }

    fun hideEmailForm() {
        uiState = uiState.copy(showEmailForm = false)
    }

    fun toggleMode() {
        val newMode = if (isSignIn) AuthMode.Register else AuthMode.SignIn
        uiState = AuthUiState(mode = newMode)
    }

    fun signInWithGoogle(idToken: String?, onSuccess: (User) -> Unit) {
        if (idToken == null) {
            uiState = uiState.copy(error = "Google sign-in failed.", loading = false)
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(loading = true, error = "")
            authRepository
                    .signInWithGoogle(idToken)
                    .onSuccess { user -> handlePostAuth(user, onSuccess) }
                    .onFailure { e ->
                        uiState =
                                uiState.copy(
                                        error = e.localizedMessage ?: "Google sign-in failed.",
                                        loading = false
                                )
                    }
        }
    }

    fun signInOrRegisterWithEmail(isOffline: Boolean, onSuccess: (User) -> Unit) {
        if (isOffline) {
            uiState = uiState.copy(error = "No internet connection.")
            return
        }
        // Validation
        val emailOk = uiState.email.contains("@") && uiState.email.contains(".")
        if (!emailOk) {
            uiState = uiState.copy(error = "Please enter a valid email.")
            return
        }
        val passMin = if (isSignIn) 6 else 8
        if (uiState.password.length < passMin) {
            uiState = uiState.copy(error = "Password must be at least $passMin characters.")
            return
        }
        if (!isSignIn && uiState.name.trim().length < 2) {
            uiState = uiState.copy(error = "Please enter your name.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(loading = true, error = "")
            val result =
                    if (isSignIn) {
                        authRepository.signInWithEmail(uiState.email, uiState.password)
                    } else {
                        authRepository.signUpWithEmail(
                                uiState.email,
                                uiState.password,
                                uiState.name
                        )
                    }
            result.onSuccess { user -> handlePostAuth(user, onSuccess) }.onFailure { e ->
                uiState =
                        uiState.copy(
                                error = e.localizedMessage
                                                ?: if (isSignIn) "Sign-in failed."
                                                else "Sign-up failed.",
                                loading = false
                        )
            }
        }
    }

    // Handle post-auth logic (always call onSuccess, let navigation decide)
    private fun handlePostAuth(user: User, onSuccess: (User) -> Unit) {
        uiState = uiState.copy(loading = false)
        // Always call onSuccess to trigger navigation
        onSuccess(user)
        // For existing users, send welcome email
        if (user.status != UserStatus.NEW && user.gender != null) {
            sendWelcomeBackEmail(user.email!!)
        }
    }

    // Placeholder: Implement email sending
    private fun sendWelcomeBackEmail(email: String) {
        // Call Firebase Function or backend
    }

    fun startGoogleSignIn(isOffline: Boolean): Boolean {
        if (isOffline) {
            uiState = uiState.copy(error = "No internet connection.")
            return false
        }
        uiState = uiState.copy(loading = true, error = "")
        return true
    }

    fun onGoogleSignInCancelled() {
        uiState = uiState.copy(loading = false)
    }

    // In AuthViewModel, add signOut method
     fun signOut() {
        authRepository.signOut()
        uiState = AuthUiState() // Reset state
    }


    // Update onboarding
    fun updateOnboarding(gender: Gender?, age: Int?, bodyType: BodyType?, onComplete: () -> Unit) {
        val currentUser = authRepository.getCurrentUser()
        if (currentUser != null) {
            viewModelScope.launch {
                authRepository
                        .updateUserOnboarding(currentUser.uid, gender, age, bodyType)
                        .onSuccess { onComplete() }
                        .onFailure { e ->
                            uiState = uiState.copy(error = e.localizedMessage ?: "Update failed.")
                        }
            }
        }
    }

    // Added: Public method to get current user (for WardrobeScreen)
    fun getCurrentUser(): User? = authRepository.getCurrentUser()
}
