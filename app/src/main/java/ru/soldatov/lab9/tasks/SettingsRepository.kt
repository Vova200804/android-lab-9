package ru.soldatov.lab9.tasks

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class Settings(val day: LocalDate, val order: SortOrder)

class SettingsRepository(private val store: DataStore<Preferences>) {
    private val dateKey = longPreferencesKey("selected_day")
    private val orderKey = stringPreferencesKey("sort_order")

    val settings: Flow<Settings> = store.data.map { preferences ->
        val day = preferences[dateKey]?.let { LocalDate.ofEpochDay(it) } ?: LocalDate.now()
        val order = SortOrder.entries.find { it.name == preferences[orderKey] }
        Settings(day, order ?: SortOrder.EARLIEST)
    }

    suspend fun select(day: LocalDate) {
        store.edit { it[dateKey] = day.toEpochDay() }
    }

    // Каждое перелистывание отталкивается от результата предыдущей записи.
    suspend fun step(offset: Int) {
        require(offset == 1 || offset == -1)
        store.edit { preferences ->
            val today = LocalDate.now().toEpochDay()
            val day = preferences[dateKey] ?: today
            if (offset > 0 || day > today) preferences[dateKey] = day + offset
        }
    }

    suspend fun sortBy(order: SortOrder) {
        store.edit { it[orderKey] = order.name }
    }
}
