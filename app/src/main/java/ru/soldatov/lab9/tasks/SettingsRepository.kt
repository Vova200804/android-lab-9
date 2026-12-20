package ru.soldatov.lab9.tasks

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow

data class Settings(val day: LocalDate, val order: SortOrder, val today: LocalDate)

private fun calendarDays() = flow {
    while (true) {
        val now = ZonedDateTime.now()
        val day = now.toLocalDate()
        emit(day)
        val midnight = day.plusDays(1).atStartOfDay(now.zone)
        delay(Duration.between(now, midnight).toMillis().coerceAtLeast(1L))
    }
}

class SettingsRepository(
    private val store: DataStore<Preferences>,
    days: Flow<LocalDate> = calendarDays(),
) {
    private val dateKey = longPreferencesKey("selected_day")
    private val orderKey = stringPreferencesKey("sort_order")

    // До первого выбора даты список следует за календарём, после — за сохранённой датой.
    val settings: Flow<Settings> = store.data.combine(days) { preferences, today ->
        val day = preferences[dateKey]?.let { LocalDate.ofEpochDay(it) } ?: today
        val order = SortOrder.entries.find { it.name == preferences[orderKey] }
        Settings(day, order ?: SortOrder.EARLIEST, today)
    }

    suspend fun select(day: LocalDate) {
        store.edit { it[dateKey] = day.toEpochDay() }
    }

    // Первый шаг идёт от показанного дня, быстрые повторные нажатия — от последней записи.
    suspend fun step(offset: Int, shown: Settings) {
        require(offset == 1 || offset == -1)
        store.edit { preferences ->
            val day = preferences[dateKey] ?: shown.day.toEpochDay()
            if (offset > 0 || day > shown.today.toEpochDay()) preferences[dateKey] = day + offset
        }
    }

    suspend fun sortBy(order: SortOrder) {
        store.edit { it[orderKey] = order.name }
    }
}
