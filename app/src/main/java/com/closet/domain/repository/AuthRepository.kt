package com.closet.domain.repository

import com.closet.domain.model.BodyType
import com.closet.domain.model.Gender
import com.closet.domain.model.User

/**
 * Auth contract. Domain defines WHAT, not HOW. Data layer provides the Firebase implementation.
 * Tomorrow you could swap Firebase for Supabase — domain doesn't change.
 */
interface AuthRepository {
    suspend fun signInWithEmail(email: String, password: String): Result<User>
    suspend fun signUpWithEmail(email: String, password: String, name: String): Result<User>
    suspend fun signInWithGoogle(idToken: String?): Result<User>
    suspend fun getCurrentUserToken(): Boolean
    fun isUserAuthenticated(): Boolean
    fun getCurrentUser(): User?
    fun signOut()
    suspend fun updateUserOnboarding(uid: String, gender: Gender?, age: Int?, bodyType: BodyType?): Result<Unit>
}