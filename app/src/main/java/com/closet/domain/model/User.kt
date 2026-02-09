package com.closet.domain.model

/** Domain model for a user. This is what the rest of the app sees — no Firebase types leak out. */
data class User(
        val uid: String, // Unique identifier from auth provider
        val email: String?, // User email (nullable)
        val displayName: String?, // Display name (nullable)
        val photoUrl: String?, // Profile photo URL (nullable)
        val isEmailVerified: Boolean = false, // Whether email is verified

        // ── Onboarding fields ──
        val gender: Gender? = null, // Enum for gender
        val age: Int? = null, // Age in years
        val bodyType: BodyType? = null, // Enum for body type
        val status: UserStatus? = null // Enum for account status
)

// Example enums for structured values
enum class Gender {
    MALE,
    FEMALE,
    NON_BINARY,
    OTHER
}

enum class BodyType {
    SLIM,
    ATHLETIC,
    AVERAGE,
    PLUS_SIZE,
}

enum class UserStatus {
    NEW,
    ACTIVE,
    INACTIVE,
    BANNED
}

