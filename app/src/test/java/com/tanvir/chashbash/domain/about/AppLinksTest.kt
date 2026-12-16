package com.tanvir.chashbash.domain.about

import org.junit.Assert.assertEquals
import org.junit.Test

/** Hosted privacy/deletion/contact are settled; pin the exact values. */
class AppLinksTest {

    @Test
    fun `hosted links match the published pages`() {
        assertEquals(
            "https://tanvir-durlove.github.io/chashbash/privacy-policy.html",
            AppLinks.PRIVACY_POLICY_URL,
        )
        assertEquals(
            "https://tanvir-durlove.github.io/chashbash/delete-account.html",
            AppLinks.DELETE_ACCOUNT_URL,
        )
        assertEquals("nextgentoolbd@gmail.com", AppLinks.CONTACT_EMAIL)
        assertEquals("mailto:nextgentoolbd@gmail.com", AppLinks.CONTACT_MAILTO)
    }
}
