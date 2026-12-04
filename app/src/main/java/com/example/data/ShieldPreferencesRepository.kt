package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shieldDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "gameshield_prefs"
)

class ShieldPreferencesRepository(private val context: Context) {

    private object Keys {
        val BLOCK_NOTIFICATIONS = booleanPreferencesKey("block_notifications")
        val BLOCK_INCOMING_CALLS = booleanPreferencesKey("block_incoming_calls")
        val CALL_BLOCK_MODE = stringPreferencesKey("call_block_mode")
        val BLOCK_GESTURES = booleanPreferencesKey("block_gestures")
        val BLOCK_BACK_BUTTON = booleanPreferencesKey("block_back_button")
        val AUTO_DETECT_ENABLED = booleanPreferencesKey("auto_detect_enabled")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val FLOATING_EDGE = stringPreferencesKey("floating_edge")
    }

    val configFlow: Flow<ShieldConfig> = context.shieldDataStore.data.map { prefs ->
        ShieldConfig(
            blockNotifications = prefs[Keys.BLOCK_NOTIFICATIONS] ?: true,
            blockIncomingCalls = prefs[Keys.BLOCK_INCOMING_CALLS] ?: true,
            callBlockMode = runCatching {
                CallBlockMode.valueOf(prefs[Keys.CALL_BLOCK_MODE] ?: CallBlockMode.SILENCE_AND_HIDE.name)
            }.getOrDefault(CallBlockMode.SILENCE_AND_HIDE),
            blockGestures = prefs[Keys.BLOCK_GESTURES] ?: true,
            blockBackButton = prefs[Keys.BLOCK_BACK_BUTTON] ?: true,
            autoDetectEnabled = prefs[Keys.AUTO_DETECT_ENABLED] ?: true,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
            floatingButtonEdge = runCatching {
                FloatingEdge.valueOf(prefs[Keys.FLOATING_EDGE] ?: FloatingEdge.RIGHT.name)
            }.getOrDefault(FloatingEdge.RIGHT)
        )
    }

    suspend fun updateConfig(transform: (ShieldConfig) -> ShieldConfig) {
        context.shieldDataStore.edit { prefs ->
            val current = ShieldConfig(
                blockNotifications = prefs[Keys.BLOCK_NOTIFICATIONS] ?: true,
                blockIncomingCalls = prefs[Keys.BLOCK_INCOMING_CALLS] ?: true,
                callBlockMode = runCatching {
                    CallBlockMode.valueOf(prefs[Keys.CALL_BLOCK_MODE] ?: CallBlockMode.SILENCE_AND_HIDE.name)
                }.getOrDefault(CallBlockMode.SILENCE_AND_HIDE),
                blockGestures = prefs[Keys.BLOCK_GESTURES] ?: true,
                blockBackButton = prefs[Keys.BLOCK_BACK_BUTTON] ?: true,
                autoDetectEnabled = prefs[Keys.AUTO_DETECT_ENABLED] ?: true,
                keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
                floatingButtonEdge = runCatching {
                    FloatingEdge.valueOf(prefs[Keys.FLOATING_EDGE] ?: FloatingEdge.RIGHT.name)
                }.getOrDefault(FloatingEdge.RIGHT)
            )
            val updated = transform(current)
            prefs[Keys.BLOCK_NOTIFICATIONS] = updated.blockNotifications
            prefs[Keys.BLOCK_INCOMING_CALLS] = updated.blockIncomingCalls
            prefs[Keys.CALL_BLOCK_MODE] = updated.callBlockMode.name
            prefs[Keys.BLOCK_GESTURES] = updated.blockGestures
            prefs[Keys.BLOCK_BACK_BUTTON] = updated.blockBackButton
            prefs[Keys.AUTO_DETECT_ENABLED] = updated.autoDetectEnabled
            prefs[Keys.KEEP_SCREEN_ON] = updated.keepScreenOn
            prefs[Keys.FLOATING_EDGE] = updated.floatingButtonEdge.name
        }
    }
}
