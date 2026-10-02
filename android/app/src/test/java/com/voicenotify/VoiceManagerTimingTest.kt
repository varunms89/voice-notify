package com.voicenotify

import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceManagerTimingTest {
    @Test
    fun broadcast_timeouts_allow_time_for_text_to_speech() {
        assertTrue(
            VoiceManager.BOOT_BROADCAST_TIMEOUT_MS > 0L &&
                VoiceManager.BOOT_BROADCAST_TIMEOUT_MS < 9000L
        )
        assertTrue(
            VoiceManager.SHUTDOWN_BROADCAST_TIMEOUT_MS > 0L &&
                VoiceManager.SHUTDOWN_BROADCAST_TIMEOUT_MS < 9000L
        )
    }
}
