package com.tanvir.chashbash.domain.auth

/** Which identity provider a signed-in user came from. Login is only
 *  ever Google or Facebook (product decision); no email/password. */
enum class AuthProvider { GOOGLE, FACEBOOK, UNKNOWN }

data class AuthUser(
    val uid: String,
    val displayName: String?,
    val email: String?,
    val provider: AuthProvider,
) {
    /** What to show in the UI; never blank. */
    val label: String get() = displayName?.takeIf { it.isNotBlank() }
        ?: email?.takeIf { it.isNotBlank() }
        ?: uid
}

sealed interface AuthState {
    data object SignedOut : AuthState
    data class SignedIn(val user: AuthUser) : AuthState
}

/** Maps Firebase provider ids ("google.com", "facebook.com") to our enum. */
fun providerFromFirebaseId(providerId: String?): AuthProvider = when (providerId) {
    "google.com" -> AuthProvider.GOOGLE
    "facebook.com" -> AuthProvider.FACEBOOK
    else -> AuthProvider.UNKNOWN
}

/** True while a config value is still a placeholder, so the UI can say
 *  "setup pending" instead of failing mysteriously. */
fun isPlaceholderConfig(value: String?): Boolean =
    value.isNullOrBlank() || value.startsWith("REPLACE_WITH_")
