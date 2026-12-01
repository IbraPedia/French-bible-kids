package com.example.ads

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdManagerTest {

    @Test
    fun testInterstitialIntervalIs45Seconds() {
        assertEquals(45_000L, AdManager.INTERSTITIAL_INTERVAL_MS)
    }

    @Test
    fun testAdUnitIdsConfigured() {
        assertEquals("ca-app-pub-3940256099942544/1033173712", AdManager.TEST_INTERSTITIAL_AD_UNIT_ID)
        assertEquals("ca-app-pub-3940256099942544/6300978111", AdManager.TEST_BANNER_AD_UNIT_ID)
    }

    @Test
    fun testShowInterstitialWithNullActivityProceedsImmediately() {
        var callbackCalled = false
        AdManager.showInterstitialIfReady(null) {
            callbackCalled = true
        }
        assertTrue(callbackCalled)
    }
}
