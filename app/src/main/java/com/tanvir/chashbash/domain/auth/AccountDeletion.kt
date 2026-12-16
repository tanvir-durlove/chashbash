package com.tanvir.chashbash.domain.auth

/** Outcome of an in-app account deletion attempt. */
enum class AccountDeletionOutcome {
    /** Firebase account deleted; local data must also be wiped. */
    DELETED,

    /** No signed-in account; only local data deletion applies. */
    NO_ACCOUNT,

    /** Firebase requires a recent sign-in before deletion. */
    NEEDS_RECENT_LOGIN,

    FAILED,
}

/** Maps Firebase Auth error codes to deletion outcomes. */
fun deletionOutcomeForErrorCode(errorCode: String?): AccountDeletionOutcome =
    when (errorCode) {
        "ERROR_REQUIRES_RECENT_LOGIN" -> AccountDeletionOutcome.NEEDS_RECENT_LOGIN
        "ERROR_USER_NOT_FOUND", "ERROR_NO_SIGNED_IN_USER" ->
            AccountDeletionOutcome.NO_ACCOUNT
        else -> AccountDeletionOutcome.FAILED
    }
