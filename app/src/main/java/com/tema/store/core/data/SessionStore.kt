package com.tema.store.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tema_session")

/** Sesi login yang tersimpan di perangkat. */
data class Session(val token: String, val name: String, val role: String) {
    val isAdmin get() = role == "ADMIN"
}

/** Menyimpan token Bearer, nama, dan role di DataStore (AUTH-02). */
@Singleton
class SessionStore @Inject constructor(@ApplicationContext context: Context) {

    private val store = context.dataStore

    val session: Flow<Session?> = store.data.map { prefs ->
        val token = prefs[TOKEN] ?: return@map null
        Session(token, prefs[NAME].orEmpty(), prefs[ROLE] ?: "BUYER")
    }

    suspend fun save(token: String, name: String, role: String) {
        store.edit {
            it[TOKEN] = token
            it[NAME] = name
            it[ROLE] = role
        }
    }

    suspend fun updateName(name: String) {
        store.edit { it[NAME] = name }
    }

    suspend fun clear() {
        store.edit { it.clear() }
    }

    private companion object {
        val TOKEN = stringPreferencesKey("token")
        val NAME = stringPreferencesKey("name")
        val ROLE = stringPreferencesKey("role")
    }
}
