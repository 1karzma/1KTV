package com.onek.tv.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.tvDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "onektv_preferences"
)

class ChannelPreferencesRepository(private val context: Context) {

    private object Keys {
        val LAST_CHANNEL_NUMBER = intPreferencesKey("last_watched_channel_number")
    }

    val lastChannelNumberFlow: Flow<Int> = context.tvDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            prefs[Keys.LAST_CHANNEL_NUMBER] ?: DEFAULT_CHANNEL_NUMBER
        }

    suspend fun getLastChannelNumber(): Int = lastChannelNumberFlow.first()

    suspend fun saveLastChannelNumber(channelNumber: Int) {
        context.tvDataStore.edit { prefs ->
            prefs[Keys.LAST_CHANNEL_NUMBER] = channelNumber
        }
    }

    companion object {
        const val DEFAULT_CHANNEL_NUMBER = 1
    }
}
