package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.i18n.AppLanguage
import com.example.core.state.PortalMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.homigoDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "homigo_care_preferences",
)

data class HomigoUserPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val lastPortalMode: PortalMode = PortalMode.UNSELECTED,
    val reducedMotion: Boolean = false,
)

class HomigoPreferencesStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val PORTAL_MODE = stringPreferencesKey("portal_mode")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
    }

    val preferencesFlow: Flow<HomigoUserPreferences> = context.homigoDataStore.data.map { prefs ->
        val langCode = prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.code
        val language = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.ENGLISH

        val portalName = prefs[Keys.PORTAL_MODE] ?: PortalMode.UNSELECTED.name
        val portal = PortalMode.entries.firstOrNull { it.name == portalName } ?: PortalMode.UNSELECTED

        HomigoUserPreferences(
            language = language,
            lastPortalMode = portal,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.homigoDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun setPortalMode(portalMode: PortalMode) {
        context.homigoDataStore.edit { prefs ->
            prefs[Keys.PORTAL_MODE] = portalMode.name
        }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.homigoDataStore.edit { prefs ->
            prefs[Keys.REDUCED_MOTION] = enabled
        }
    }
}
