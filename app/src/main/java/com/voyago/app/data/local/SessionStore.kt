package com.voyago.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.voyago.app.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore by preferencesDataStore(name = "voyago_session")

data class UserSession(
    val apiBaseUrl: String = BuildConfig.DEFAULT_API_URL,
    val token: String = "",
    val userName: String = "",
    val userEmail: String = ""
) {
    val isSignedIn: Boolean get() = token.isNotBlank()
}

@Singleton
class SessionStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    @Volatile
    var cachedToken: String = ""
        private set

    val sessionFlow: Flow<UserSession> = context.sessionDataStore.data.map { prefs ->
        val token = prefs[KEY_TOKEN].orEmpty()
        cachedToken = token
        UserSession(
            apiBaseUrl = prefs[KEY_API_URL] ?: BuildConfig.DEFAULT_API_URL,
            token = token,
            userName = prefs[KEY_USER_NAME].orEmpty(),
            userEmail = prefs[KEY_USER_EMAIL].orEmpty()
        )
    }

    suspend fun saveAuth(token: String, name: String, email: String) {
        cachedToken = token
        context.sessionDataStore.edit {
            it[KEY_TOKEN] = token
            it[KEY_USER_NAME] = name
            it[KEY_USER_EMAIL] = email
        }
    }

    suspend fun saveApiUrl(url: String) {
        val clean = url.trim().let { if (it.endsWith("/")) it else "$it/" }
        context.sessionDataStore.edit { it[KEY_API_URL] = clean }
    }

    suspend fun clearAuth() {
        cachedToken = ""
        context.sessionDataStore.edit {
            it.remove(KEY_TOKEN)
            it.remove(KEY_USER_NAME)
            it.remove(KEY_USER_EMAIL)
        }
    }

    private companion object {
        val KEY_API_URL = stringPreferencesKey("api_base_url")
        val KEY_TOKEN = stringPreferencesKey("jwt_token")
        val KEY_USER_NAME = stringPreferencesKey("user_name")
        val KEY_USER_EMAIL = stringPreferencesKey("user_email")
    }
}
