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

    private fun prefKey(profileId: String, name: String) =
        booleanPreferencesKey("miteve_prefs_${profileId}_$name")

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

    /** Reads [ProfilePrefs] following the same pattern as analyticsEnabled. */
    fun profilePrefsFlow(profileId: String): Flow<app.miteve.domain.model.ProfilePrefs> =
        context.sessionDataStore.data.map { prefs ->
            app.miteve.domain.model.ProfilePrefs(
                autoSkip = prefs[prefKey(profileId, "autoskip")] ?: false,
                lowQualitySd = prefs[prefKey(profileId, "low_quality")] ?: false,
                subtitlesOff = prefs[prefKey(profileId, "subs_off")] ?: false,
                adultProfile = prefs[prefKey(profileId, "adult")] ?: false,
                personalizedRecs = prefs[prefKey(profileId, "recs")] ?: true,
            )
        }

    /** Persists [ProfilePrefs] following the same pattern as analyticsEnabled. */
    suspend fun saveProfilePrefs(profileId: String, prefs: app.miteve.domain.model.ProfilePrefs) {
        context.sessionDataStore.edit {
            it[prefKey(profileId, "autoskip")] = prefs.autoSkip
            it[prefKey(profileId, "low_quality")] = prefs.lowQualitySd
            it[prefKey(profileId, "subs_off")] = prefs.subtitlesOff
            it[prefKey(profileId, "adult")] = prefs.adultProfile
            it[prefKey(profileId, "recs")] = prefs.personalizedRecs
        }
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
