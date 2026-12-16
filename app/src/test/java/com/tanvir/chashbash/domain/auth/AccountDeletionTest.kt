package com.tanvir.chashbash.domain.auth

import org.junit.Assert.assertEquals
import org.junit.Test

class AccountDeletionTest {

    @Test
    fun `recent login error asks user to sign in again`() {
        assertEquals(
            AccountDeletionOutcome.NEEDS_RECENT_LOGIN,
            deletionOutcomeForErrorCode("ERROR_REQUIRES_RECENT_LOGIN"),
        )
    }

    @Test
    fun `missing user means local-only deletion`() {
        assertEquals(
            AccountDeletionOutcome.NO_ACCOUNT,
            deletionOutcomeForErrorCode("ERROR_USER_NOT_FOUND"),
        )
    }

    @Test
    fun `unknown errors fail safely without deleting local data`() {
        assertEquals(
            AccountDeletionOutcome.FAILED,
            deletionOutcomeForErrorCode("ERROR_NETWORK_REQUEST_FAILED"),
        )
        assertEquals(
            AccountDeletionOutcome.FAILED,
            deletionOutcomeForErrorCode(null),
        )
    }
}
