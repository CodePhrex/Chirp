package com.codephrex.chirp.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class CountryFlagTest {
    @Test
    fun buildsRegionalIndicatorFlagFromIsoCode() {
        assertEquals("🇺🇸", flagForCountry("US"))
        assertEquals("🇯🇵", flagForCountry("JP"))
    }

    @Test
    fun invalidCountryCodeUsesNeutralFallback() {
        assertEquals("🏳️", flagForCountry("USA"))
        assertEquals("🏳️", flagForCountry(""))
    }
}
