package com.tanvir.chashbash.domain.i18n

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageTest {

    @Test
    fun `bangla is the default`() {
        assertEquals(AppLanguage.BANGLA, AppLanguage.DEFAULT)
        assertEquals("bn", AppLanguage.DEFAULT.tag)
    }

    @Test
    fun `known tags resolve to their language`() {
        assertEquals(AppLanguage.BANGLA, AppLanguage.fromTag("bn"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTag("en"))
    }

    @Test
    fun `missing or unknown tags fall back to bangla`() {
        assertEquals(AppLanguage.BANGLA, AppLanguage.fromTag(null))
        assertEquals(AppLanguage.BANGLA, AppLanguage.fromTag(""))
        assertEquals(AppLanguage.BANGLA, AppLanguage.fromTag("fr"))
    }
}
