package com.closet.data.repository

import com.closet.domain.model.BodyType
import com.closet.domain.model.Gender
import com.closet.domain.model.User
import com.closet.domain.model.UserStatus
import com.closet.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/** Firebase implementation of AuthRepository. All Firebase-specific code is isolated here. */
class AuthRepositoryImpl : AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    override suspend fun signInWithEmail(email: String, password: String): Result<User> {
        return try {
            auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = auth.currentUser!!
            val user = firebaseUser.toDomainUser()
            // Fetch full user data from Firestore (including onboarding fields)
            val fullUser = getUserFromFirestore(user.uid) ?: user
            Result.success(fullUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signUpWithEmail(
            email: String,
            password: String,
            name: String
    ): Result<User> {
        return try {
            auth.createUserWithEmailAndPassword(email, password).await()
            val profileUpdates =
                    UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()
            auth.currentUser?.updateProfile(profileUpdates)?.await()
            val user = auth.currentUser!!.toDomainUser()
            // Create initial user document in Firestore (status = NEW)
            createUserDocumentIfNotExists(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signInWithGoogle(idToken: String?): Result<User> {
        if (idToken == null) {
            return Result.failure(Exception("Invalid Google ID token"))
        }
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            auth.signInWithCredential(credential).await()
            val firebaseUser = auth.currentUser!!
            val user = firebaseUser.toDomainUser()
            // Fetch or create full user data
            val fullUser = getUserFromFirestore(user.uid) ?: createUserDocumentIfNotExists(user)
            Result.success(fullUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCurrentUserToken(): Boolean {
        return try {
            auth.currentUser?.getIdToken(true)?.await()
            true
        } catch (e: Exception) {
            false
        }
    }

    override fun isUserAuthenticated(): Boolean {
        return auth.currentUser != null
    }

    override fun getCurrentUser(): User? {
        return auth.currentUser?.let { firebaseUser ->
            // Note: This is not suspend, so we can't call getUserFromFirestore here directly.
            // For simplicity, return basic user; fetch full data in ViewModel if needed.
            firebaseUser.toDomainUser()
        }
    }

    override fun signOut() {
        auth.signOut()
    }

    // New: Fetch user from Firestore (includes onboarding data)
    private suspend fun getUserFromFirestore(uid: String): User? {
        return try {
            val doc = firestore.collection("users").document(uid).get().await()
            if (doc.exists()) {
                val data = doc.data!!
                User(
                        uid = data["uid"] as String,
                        email = data["email"] as? String,
                        displayName = data["displayName"] as? String,
                        photoUrl = data["photoUrl"] as? String,
                        isEmailVerified = data["isEmailVerified"] as? Boolean ?: false,
                        gender = (data["gender"] as? String)?.let { Gender.valueOf(it) },
                        age = (data["age"] as? Long)?.toInt(),
                        bodyType = (data["bodyType"] as? String)?.let { BodyType.valueOf(it) },
                        status = (data["status"] as? String)?.let { UserStatus.valueOf(it) }
                                        ?: UserStatus.NEW
                )
            } else null
        } catch (e: Exception) {
            null
        }
    }

    // Updated: Create or update user document
    private suspend fun createUserDocumentIfNotExists(user: User): User {
        val docRef = firestore.collection("users").document(user.uid)
        val snapshot = docRef.get().await()
        if (!snapshot.exists()) {
            docRef.set(
                            mapOf(
                                    "uid" to user.uid,
                                    "email" to user.email,
                                    "displayName" to user.displayName,
                                    "photoUrl" to user.photoUrl,
                                    "isEmailVerified" to user.isEmailVerified,
                                    "gender" to user.gender?.name,
                                    "age" to user.age,
                                    "bodyType" to user.bodyType?.name,
                                    "status" to UserStatus.NEW.name, // Start as NEW
                                    "createdAt" to System.currentTimeMillis()
                            )
                    )
                    .await()
        }
        return user.copy(status = UserStatus.NEW) // Ensure status is set
    }

    // New: Update user onboarding data (call from onboarding screen)
    override suspend fun updateUserOnboarding(
            uid: String,
            gender: Gender?,
            age: Int?,
            bodyType: BodyType?
    ): Result<Unit> {
        return try {
            firestore
                    .collection("users")
                    .document(uid)
                    .update(
                            mapOf(
                                    "gender" to gender?.name,
                                    "age" to age,
                                    "bodyType" to bodyType?.name,
                                    "status" to UserStatus.ACTIVE.name // Mark as complete
                            )
                    )
                    .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun FirebaseUser.toDomainUser(): User {
        return User(
                uid = uid,
                email = email,
                displayName = displayName,
                photoUrl = photoUrl?.toString(),
                isEmailVerified = isEmailVerified
        )
    }
}
