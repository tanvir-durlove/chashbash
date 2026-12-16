package com.tanvir.chashbash.domain.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthStateTest {
    @Test fun providerMapping() {
        assertEquals(AuthProvider.GOOGLE, providerFromFirebaseId("google.com"))
        assertEquals(AuthProvider.FACEBOOK, providerFromFirebaseId("facebook.com"))
        assertEquals(AuthProvider.UNKNOWN, providerFromFirebaseId(null))
        assertEquals(AuthProvider.UNKNOWN, providerFromFirebaseId("password"))
    }

    @Test fun labelPrefersNameThenEmailThenUid() {
        assertEquals("Rahim", AuthUser("1", "Rahim", "r@x.com", AuthProvider.GOOGLE).label)
        assertEquals("r@x.com", AuthUser("1", " ", "r@x.com", AuthProvider.GOOGLE).label)
        assertEquals("1", AuthUser("1", null, null, AuthProvider.FACEBOOK).label)
    }

    @Test fun placeholderDetection() {
        assertTrue(isPlaceholderConfig(null))
        assertTrue(isPlaceholderConfig(""))
        assertTrue(isPlaceholderConfig("REPLACE_WITH_FACEBOOK_CLIENT_TOKEN"))
        assertFalse(isPlaceholderConfig("real-token-value"))
    }
}
