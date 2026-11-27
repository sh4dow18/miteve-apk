package app.miteve.data.store

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore by preferencesDataStore(name = "miteve_session")

@Singleton
class TokenStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val tokenKey = stringPreferencesKey("miteve_token")
    private val profileIdKey = stringPreferencesKey("miteve_profile_id")
    private val profileNameKey = stringPreferencesKey("miteve_profile_name")
    private val analyticsKey = booleanPreferencesKey("miteve_analytics_opt_in")

    fun tokenFlow(): Flow<String?> = context.sessionDataStore.data.map { it[tokenKey] }

    suspend fun saveToken(token: String) {
        context.sessionDataStore.edit { it[tokenKey] = token }
    }

    suspend fun clear() {
        context.sessionDataStore.edit {
            it.remove(tokenKey)
            it.remove(profileIdKey)
            it.remove(profileNameKey)
        }
    }

    fun profileIdFlow(): Flow<String?> = context.sessionDataStore.data.map { it[profileIdKey] }

    fun profileNameFlow(): Flow<String?> = context.sessionDataStore.data.map { it[profileNameKey] }

    fun analyticsEnabledFlow(): Flow<Boolean> =
        context.sessionDataStore.data.map { it[analyticsKey] ?: true }

    suspend fun setAnalyticsEnabled(enabled: Boolean) {
        context.sessionDataStore.edit { it[analyticsKey] = enabled }
    }

    suspend fun saveProfile(id: String, name: String) {
        context.sessionDataStore.edit {
            it[profileIdKey] = id
            it[profileNameKey] = name
        }
    }

    suspend fun clearProfile() {
        context.sessionDataStore.edit {
            it.remove(profileIdKey)
            it.remove(profileNameKey)
        }
    }
}
