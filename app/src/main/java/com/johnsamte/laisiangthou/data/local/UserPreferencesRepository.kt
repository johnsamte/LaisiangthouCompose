package com.johnsamte.laisiangthou.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "laisiangthou_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val FONT_SIZE = floatPreferencesKey("font_size_sp")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LAST_BOOK_ID = intPreferencesKey("last_book_id")
        val LAST_CHAPTER = intPreferencesKey("last_chapter")
        val LAST_DAILY_VERSE_DATE = stringPreferencesKey("last_daily_verse_date")
    }

    val lastDailyVerseDateFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.LAST_DAILY_VERSE_DATE] ?: ""
    }

    val fontSizeFlow: Flow<Float> = context.dataStore.data.map { prefs ->
        prefs[Keys.FONT_SIZE] ?: 18f
    }

    val themeModeFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.THEME_MODE] ?: "SYSTEM"
    }

    val lastReadPositionFlow: Flow<Triple<Int, Int, Int>> = context.dataStore.data.map { prefs ->
        Triple(
            prefs[Keys.LAST_BOOK_ID] ?: 1,
            prefs[Keys.LAST_CHAPTER] ?: 1,
            1
        )
    }

    suspend fun setFontSize(fontSizeSp: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FONT_SIZE] = fontSizeSp
        }
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode
        }
    }

    suspend fun setLastReadPosition(bookId: Int, chapter: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_BOOK_ID] = bookId
            prefs[Keys.LAST_CHAPTER] = chapter
        }
    }

    suspend fun setLastDailyVerseDate(dateString: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_DAILY_VERSE_DATE] = dateString
        }
    }
}
