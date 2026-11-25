package dev.alenajam.opendialer.core.common

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.PreferenceManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

object SharedPreferenceHelper {
    const val SP_QUICK_RESPONSES = "SP_QUICK_RESPONSES"
    const val KEY_SETTING_THEME = "theme"
    const val KEY_SETTING_DEFAULT = "default"
    const val KEY_SETTING_SOUND_VIBRATION = "sound"
    const val KEY_SETTING_QUICK_RESPONSES = "quick_responses"
    const val KEY_SETTING_BLOCKED_NUMBERS = "blockedNumbers"
    const val KEY_SETTING_NOTIFICATION_SETTINGS = "notificationSettings"
    const val KEY_SETTING_UPDATE_CHECKS = "update_checks"
    const val KEY_INCOMING_CALL_BG_TYPE = "incoming_call_bg_type"
    const val KEY_INCOMING_CALL_BG_COLOR = "incoming_call_bg_color"
    const val KEY_INCOMING_CALL_BG_IMAGE_PATH = "incoming_call_bg_image_path"
    const val KEY_OUTGOING_CALL_BG_TYPE = "outgoing_call_bg_type"
    const val KEY_OUTGOING_CALL_BG_COLOR = "outgoing_call_bg_color"
    const val KEY_OUTGOING_CALL_BG_IMAGE_PATH = "outgoing_call_bg_image_path"
    private const val KEY_CALL_LOG_FAVORITES_EXPANDED = "call_log_favorites_expanded"
    private const val KEY_DISMISSED_UPDATE_VERSION = "dismissed_update_version"
    private const val KEY_UPDATE_LAST_CHECK_MILLIS = "update_last_check_millis"
    private const val KEY_UPDATE_ETAG = "update_etag"
    private const val KEY_AVAILABLE_UPDATE_VERSION = "available_update_version"
    private const val KEY_AVAILABLE_UPDATE_URL = "available_update_url"

    enum class ThemeMode(val nightMode: Int) {
        LIGHT(AppCompatDelegate.MODE_NIGHT_NO),
        DARK(AppCompatDelegate.MODE_NIGHT_YES),
        SYSTEM(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        companion object {
            fun from(nightMode: Int) = entries.firstOrNull { it.nightMode == nightMode } ?: SYSTEM
        }
    }

    @JvmStatic
    fun getSharedPreferences(context: Context): SharedPreferences {
        return PreferenceManager.getDefaultSharedPreferences(context)
    }

    @JvmStatic
    fun init(context: Context) {
        val sharedPreferences = getSharedPreferences(context)

        val theme = sharedPreferences.getString(KEY_SETTING_THEME, null)
        try {
            CommonUtils.setTheme(if (theme == null) ThemeMode.SYSTEM.nightMode else theme.toInt())
        } catch (e: NumberFormatException) {
            Log.d(SharedPreferenceHelper::class.java.simpleName, e.localizedMessage ?: "")
        }

        if (!sharedPreferences.contains(SP_QUICK_RESPONSES)) {
            val quickResponses = context.resources.getStringArray(R.array.array_quick_responses)
            val quickResponseList = quickResponses.toMutableList()
            sharedPreferences.edit().putString(SP_QUICK_RESPONSES, Gson().toJson(quickResponseList)).apply()
        }
    }

    fun getQuickResponses(context: Context): List<String> {
        val fallback = context.resources.getStringArray(R.array.array_quick_responses).toList()
        val json = getSharedPreferences(context).getString(SP_QUICK_RESPONSES, null)
            ?: return fallback

        return runCatching {
            val type = object : TypeToken<List<String>>() {}.type
            Gson().fromJson<List<String>>(json, type)
                ?.map(String::trim)
                ?.filter(String::isNotEmpty)
                ?.takeIf { it.isNotEmpty() }
                ?: fallback
        }.getOrDefault(fallback)
    }

    fun saveQuickResponses(context: Context, responses: List<String>) {
        val cleanedResponses = responses.map(String::trim).filter(String::isNotEmpty)
        getSharedPreferences(context)
            .edit()
            .putString(SP_QUICK_RESPONSES, Gson().toJson(cleanedResponses))
            .apply()
    }

    fun getThemeMode(context: Context): ThemeMode {
        val savedNightMode = getSharedPreferences(context)
            .getString(KEY_SETTING_THEME, null)
            ?.toIntOrNull()
        return ThemeMode.from(savedNightMode ?: ThemeMode.SYSTEM.nightMode)
    }

    fun setThemeMode(context: Context, themeMode: ThemeMode) {
        getSharedPreferences(context)
            .edit()
            .putString(KEY_SETTING_THEME, themeMode.nightMode.toString())
            .apply()
        CommonUtils.setTheme(themeMode.nightMode)
    }

    fun isCallLogFavoritesExpanded(context: Context): Boolean =
        getSharedPreferences(context).getBoolean(KEY_CALL_LOG_FAVORITES_EXPANDED, true)

    fun setCallLogFavoritesExpanded(context: Context, expanded: Boolean) {
        getSharedPreferences(context)
            .edit()
            .putBoolean(KEY_CALL_LOG_FAVORITES_EXPANDED, expanded)
            .apply()
    }

    fun isUpdateCheckEnabled(context: Context): Boolean =
        getSharedPreferences(context).getBoolean(KEY_SETTING_UPDATE_CHECKS, true)

    fun setUpdateCheckEnabled(context: Context, enabled: Boolean) {
        getSharedPreferences(context)
            .edit()
            .putBoolean(KEY_SETTING_UPDATE_CHECKS, enabled)
            .apply()
    }

    fun getDismissedUpdateVersion(context: Context): String? =
        getSharedPreferences(context).getString(KEY_DISMISSED_UPDATE_VERSION, null)

    fun setDismissedUpdateVersion(context: Context, version: String) {
        getSharedPreferences(context)
            .edit()
            .putString(KEY_DISMISSED_UPDATE_VERSION, version)
            .apply()
    }

    fun getUpdateLastCheckMillis(context: Context): Long =
        getSharedPreferences(context).getLong(KEY_UPDATE_LAST_CHECK_MILLIS, 0L)

    fun setUpdateLastCheckMillis(context: Context, timestampMillis: Long) {
        getSharedPreferences(context)
            .edit()
            .putLong(KEY_UPDATE_LAST_CHECK_MILLIS, timestampMillis)
            .apply()
    }

    fun getUpdateEtag(context: Context): String? =
        getSharedPreferences(context).getString(KEY_UPDATE_ETAG, null)

    fun setUpdateEtag(context: Context, etag: String?) {
        getSharedPreferences(context)
            .edit()
            .putString(KEY_UPDATE_ETAG, etag)
            .apply()
    }

    fun getAvailableUpdateVersion(context: Context): String? =
        getSharedPreferences(context).getString(KEY_AVAILABLE_UPDATE_VERSION, null)

    fun getAvailableUpdateUrl(context: Context): String? =
        getSharedPreferences(context).getString(KEY_AVAILABLE_UPDATE_URL, null)

    fun setAvailableUpdate(context: Context, version: String?, url: String?) {
        getSharedPreferences(context)
            .edit()
            .putString(KEY_AVAILABLE_UPDATE_VERSION, version)
            .putString(KEY_AVAILABLE_UPDATE_URL, url)
            .apply()
    }

    fun getIncomingCallBackground(context: Context): CallBackgroundConfig {
        val sp = getSharedPreferences(context)
        val typeStr = sp.getString(KEY_INCOMING_CALL_BG_TYPE, CallBackgroundType.DEFAULT.name)
        val type = runCatching { CallBackgroundType.valueOf(typeStr ?: CallBackgroundType.DEFAULT.name) }
            .getOrDefault(CallBackgroundType.DEFAULT)
        val color = if (sp.contains(KEY_INCOMING_CALL_BG_COLOR)) sp.getInt(KEY_INCOMING_CALL_BG_COLOR, 0) else null
        val imagePath = sp.getString(KEY_INCOMING_CALL_BG_IMAGE_PATH, null)
        return CallBackgroundConfig(type = type, color = color, imagePath = imagePath)
    }

    fun setIncomingCallBackground(context: Context, config: CallBackgroundConfig) {
        val editor = getSharedPreferences(context).edit()
            .putString(KEY_INCOMING_CALL_BG_TYPE, config.type.name)
        if (config.color != null) {
            editor.putInt(KEY_INCOMING_CALL_BG_COLOR, config.color)
        } else {
            editor.remove(KEY_INCOMING_CALL_BG_COLOR)
        }
        if (config.imagePath != null) {
            editor.putString(KEY_INCOMING_CALL_BG_IMAGE_PATH, config.imagePath)
        } else {
            editor.remove(KEY_INCOMING_CALL_BG_IMAGE_PATH)
        }
        editor.apply()
    }

    fun getOutgoingCallBackground(context: Context): CallBackgroundConfig {
        val sp = getSharedPreferences(context)
        val typeStr = sp.getString(KEY_OUTGOING_CALL_BG_TYPE, CallBackgroundType.DEFAULT.name)
        val type = runCatching { CallBackgroundType.valueOf(typeStr ?: CallBackgroundType.DEFAULT.name) }
            .getOrDefault(CallBackgroundType.DEFAULT)
        val color = if (sp.contains(KEY_OUTGOING_CALL_BG_COLOR)) sp.getInt(KEY_OUTGOING_CALL_BG_COLOR, 0) else null
        val imagePath = sp.getString(KEY_OUTGOING_CALL_BG_IMAGE_PATH, null)
        return CallBackgroundConfig(type = type, color = color, imagePath = imagePath)
    }

    fun setOutgoingCallBackground(context: Context, config: CallBackgroundConfig) {
        val editor = getSharedPreferences(context).edit()
            .putString(KEY_OUTGOING_CALL_BG_TYPE, config.type.name)
        if (config.color != null) {
            editor.putInt(KEY_OUTGOING_CALL_BG_COLOR, config.color)
        } else {
            editor.remove(KEY_OUTGOING_CALL_BG_COLOR)
        }
        if (config.imagePath != null) {
            editor.putString(KEY_OUTGOING_CALL_BG_IMAGE_PATH, config.imagePath)
        } else {
            editor.remove(KEY_OUTGOING_CALL_BG_IMAGE_PATH)
        }
        editor.apply()
    }

    fun saveCallBackgroundImage(context: Context, uri: Uri, isIncoming: Boolean): String? {
        return runCatching {
            val fileName = if (isIncoming) "call_bg_incoming.jpg" else "call_bg_outgoing.jpg"
            val destFile = File(context.filesDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            destFile.absolutePath
        }.getOrNull()
    }

    fun clearCallBackgroundImage(context: Context, isIncoming: Boolean) {
        runCatching {
            val fileName = if (isIncoming) "call_bg_incoming.jpg" else "call_bg_outgoing.jpg"
            val file = File(context.filesDir, fileName)
            if (file.exists()) {
                file.delete()
            }
        }
    }
}
