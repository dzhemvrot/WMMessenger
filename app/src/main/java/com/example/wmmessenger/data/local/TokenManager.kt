package com.example.wmmessenger.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

class TokenManager(private val context: Context) {

    companion object {
        private val AUTH_TOKEN_KEY = stringPreferencesKey("auth_token")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val USER_NAME_KEY = stringPreferencesKey("user_name")
        private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        private val ACCOUNT_ID_KEY = stringPreferencesKey("cloudflare_account_id")
    }

    // A quick-access copy of the login token. The app reads this
    // when it sends requests to the server.
    @Volatile
    var cachedToken: String? = null
        private set

    // The ID of the logged-in user. The app uses it to decide
    // which messages are yours.
    @Volatile
    var cachedUserId: String? = null
        private set
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        // When the app starts, load the saved token into the quick-access copy
        scope.launch {
            if (cachedToken == null) {
                cachedToken = context.dataStore.data.first()[AUTH_TOKEN_KEY]
            }
        }
    }

    val authTokenFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[AUTH_TOKEN_KEY]
    }

    val userIdFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[USER_ID_KEY]
    }

    suspend fun saveAuthToken(token: String) {
        cachedToken = token
        context.dataStore.edit { prefs ->
            prefs[AUTH_TOKEN_KEY] = token
        }
    }

    suspend fun saveUserSession(userId: String, username: String, email: String? = null) {
        cachedUserId = userId
        context.dataStore.edit { prefs ->
            prefs[USER_ID_KEY] = userId
            prefs[USER_NAME_KEY] = username
            if (email != null) prefs[USER_EMAIL_KEY] = email
        }
    }

    suspend fun saveCloudflareAccountId(accountId: String) {
        context.dataStore.edit { prefs ->
            prefs[ACCOUNT_ID_KEY] = accountId
        }
    }

    suspend fun clearSession() {
        cachedToken = null
        cachedUserId = null
        context.dataStore.edit { prefs ->
            prefs.remove(AUTH_TOKEN_KEY)
            prefs.remove(USER_ID_KEY)
            prefs.remove(USER_NAME_KEY)
            prefs.remove(USER_EMAIL_KEY)
        }
    }
}