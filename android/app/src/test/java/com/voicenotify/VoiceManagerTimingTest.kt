package com.voicenotify

import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceManagerTimingTest {
    @Test
    fun broadcast_timeout_is_kept_short_for_faster_responses() {
        assertTrue(VoiceManager.BOOT_BROADCAST_TIMEOUT_MS < 2000)
        assertTrue(VoiceManager.SHUTDOWN_BROADCAST_TIMEOUT_MS < 2000)
    }
}
