package com.dc16.wechat_video_call.config

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ServiceMatcherTest {
    private val pkg = "com.example.host"
    private val cls = "com.dc16.wechat_video_call.a11y.WeChatCallService"

    @Test
    fun `matches fully qualified component`() {
        val enabled = "$pkg/$cls:com.other/.Foo"
        assertTrue(ServiceMatcher.isEnabled(enabled, pkg, cls))
    }

    @Test
    fun `matches with spaces around the colon`() {
        val enabled = "com.other/.Foo : $pkg/$cls "
        assertTrue(ServiceMatcher.isEnabled(enabled, pkg, cls))
    }

    @Test
    fun `matches when the host package differs but the class name is the suffix`() {
        assertTrue(ServiceMatcher.isEnabled("com.other.app/$cls", "com.other.app", cls))
    }

    @Test
    fun `does not match a different class`() {
        assertFalse(ServiceMatcher.isEnabled("$pkg/com.other.Service", pkg, cls))
    }

    @Test
    fun `blank settings are not enabled`() {
        assertFalse(ServiceMatcher.isEnabled(null, pkg, cls))
        assertFalse(ServiceMatcher.isEnabled("  ", pkg, cls))
    }
}

class WizardIndexTest {
    private val order = StepIds.WIZARD_ORDER

    @Test
    fun `stops on the first required step that is missing`() {
        val idx = StepIds.firstIncompleteIndex(order) { id ->
            id == StepIds.PASTE_BUBBLE
        }
        assertEquals(order.indexOf(StepIds.PASTE_BUBBLE), idx)
    }

    @Test
    fun `completed calibration reopens on the last step`() {
        val idx = StepIds.firstIncompleteIndex(order) { false }
        assertEquals(order.lastIndex, idx)
    }
}
