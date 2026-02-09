package com.closet.feature.wardrobe

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.closet.data.repository.AuthRepositoryImpl
import com.closet.domain.model.User
import com.closet.domain.repository.AuthRepository
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth

/**
 * WardrobeViewModel owns wardrobe state + sign-out logic.
 * Screen only renders what this ViewModel exposes.
 */
class WardrobeViewModel : ViewModel() {
    // TODO: Replace with DI (Hilt) when ready
    private val authRepository: AuthRepository = AuthRepositoryImpl()
    private val authListener: FirebaseAuth.AuthStateListener

    var currentUser by mutableStateOf(authRepository.getCurrentUser())
        private set

    init {
        authListener = FirebaseAuth.AuthStateListener {
            currentUser = authRepository.getCurrentUser()
        }
        FirebaseAuth.getInstance().addAuthStateListener(authListener)
    }

    override fun onCleared() {
        super.onCleared()
        FirebaseAuth.getInstance().removeAuthStateListener(authListener)
    }

    fun signOut(context: Context) {
        authRepository.signOut()
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
        GoogleSignIn.getClient(context, options).signOut()
    }
}
