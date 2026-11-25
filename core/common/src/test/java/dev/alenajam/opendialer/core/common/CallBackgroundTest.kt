package dev.alenajam.opendialer.core.common

import android.content.Context
import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class CallBackgroundTest {

    @Test
    fun `CallBackgroundPresets is not empty and contains distinct colors`() {
        assertTrue(CallBackgroundPresets.isNotEmpty())
        assertEquals(CallBackgroundPresets.size, CallBackgroundPresets.distinct().size)
    }

    @Test
    fun `CallBackgroundConfig has correct defaults`() {
        val config = CallBackgroundConfig()
        assertEquals(CallBackgroundType.DEFAULT, config.type)
        assertNull(config.color)
        assertNull(config.imagePath)
    }

    @Test
    fun `getIncomingCallBackground returns default when empty`() {
        val prefs = mock<SharedPreferences> {
            on { getString(SharedPreferenceHelper.KEY_INCOMING_CALL_BG_TYPE, CallBackgroundType.DEFAULT.name) } doReturn CallBackgroundType.DEFAULT.name
            on { contains(SharedPreferenceHelper.KEY_INCOMING_CALL_BG_COLOR) } doReturn false
            on { getString(SharedPreferenceHelper.KEY_INCOMING_CALL_BG_IMAGE_PATH, null) } doReturn null
        }
        val context = mock<Context> {
            on { getSharedPreferences(any(), any()) } doReturn prefs
        }

        val config = SharedPreferenceHelper.getIncomingCallBackground(context)
        assertEquals(CallBackgroundType.DEFAULT, config.type)
        assertNull(config.color)
        assertNull(config.imagePath)
    }

    @Test
    fun `getIncomingCallBackground returns color config`() {
        val prefs = mock<SharedPreferences> {
            on { getString(SharedPreferenceHelper.KEY_INCOMING_CALL_BG_TYPE, CallBackgroundType.DEFAULT.name) } doReturn CallBackgroundType.COLOR.name
            on { contains(SharedPreferenceHelper.KEY_INCOMING_CALL_BG_COLOR) } doReturn true
            on { getInt(SharedPreferenceHelper.KEY_INCOMING_CALL_BG_COLOR, 0) } doReturn 0xFF1E3A8A.toInt()
            on { getString(SharedPreferenceHelper.KEY_INCOMING_CALL_BG_IMAGE_PATH, null) } doReturn null
        }
        val context = mock<Context> {
            on { getSharedPreferences(any(), any()) } doReturn prefs
        }

        val config = SharedPreferenceHelper.getIncomingCallBackground(context)
        assertEquals(CallBackgroundType.COLOR, config.type)
        assertEquals(0xFF1E3A8A.toInt(), config.color)
        assertNull(config.imagePath)
    }

    @Test
    fun `getOutgoingCallBackground returns image config`() {
        val prefs = mock<SharedPreferences> {
            on { getString(SharedPreferenceHelper.KEY_OUTGOING_CALL_BG_TYPE, CallBackgroundType.DEFAULT.name) } doReturn CallBackgroundType.IMAGE.name
            on { contains(SharedPreferenceHelper.KEY_OUTGOING_CALL_BG_COLOR) } doReturn false
            on { getString(SharedPreferenceHelper.KEY_OUTGOING_CALL_BG_IMAGE_PATH, null) } doReturn "/path/to/image.jpg"
        }
        val context = mock<Context> {
            on { getSharedPreferences(any(), any()) } doReturn prefs
        }

        val config = SharedPreferenceHelper.getOutgoingCallBackground(context)
        assertEquals(CallBackgroundType.IMAGE, config.type)
        assertNull(config.color)
        assertEquals("/path/to/image.jpg", config.imagePath)
    }

    @Test
    fun `setIncomingCallBackground writes expected preferences`() {
        val editor = mock<SharedPreferences.Editor> {
            on { putString(any(), any()) } doReturn it
            on { putInt(any(), any()) } doReturn it
            on { remove(any()) } doReturn it
        }
        val prefs = mock<SharedPreferences> {
            on { edit() } doReturn editor
        }
        val context = mock<Context> {
            on { getSharedPreferences(any(), any()) } doReturn prefs
        }

        val config = CallBackgroundConfig(
            type = CallBackgroundType.COLOR,
            color = 0xFF14532D.toInt(),
            imagePath = null
        )
        SharedPreferenceHelper.setIncomingCallBackground(context, config)

        verify(editor).putString(SharedPreferenceHelper.KEY_INCOMING_CALL_BG_TYPE, CallBackgroundType.COLOR.name)
        verify(editor).putInt(SharedPreferenceHelper.KEY_INCOMING_CALL_BG_COLOR, 0xFF14532D.toInt())
        verify(editor).remove(SharedPreferenceHelper.KEY_INCOMING_CALL_BG_IMAGE_PATH)
        verify(editor).apply()
    }
}
