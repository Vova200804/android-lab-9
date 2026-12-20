package ru.soldatov.lab9.tasks

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.produceIn
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsRepositoryTest {
    private val days = MutableStateFlow(LocalDate.of(2028, 2, 28))

    @Test
    fun midnightUpdatesDefaultDayAndKeepsExplicitChoice() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = File.createTempFile("midnight", ".preferences_pb", context.cacheDir)
        try {
            withRepository(file) {
                withTimeout(5_000) {
                    val screen = settings.produceIn(this)
                    try {
                        assertEquals(days.value, screen.receive().day)
                        days.value = LocalDate.of(2028, 2, 29)
                        val shown = screen.receive()
                        assertEquals(days.value, shown.day)
                        step(1, shown)
                        val selected = LocalDate.of(2028, 3, 1)
                        assertEquals(selected, screen.receive().day)
                        days.value = selected.plusDays(1)
                        assertEquals(Settings(selected, SortOrder.EARLIEST, days.value), screen.receive())
                    } finally {
                        screen.cancel()
                    }
                }
            }
        } finally {
            file.delete()
        }
    }

    @Test
    fun dateAndOrderSurviveReopeningFile() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = File.createTempFile("settings", ".preferences_pb", context.cacheDir)
        try {
            val date = LocalDate.of(2032, 2, 29)
            withRepository(file) {
                assertEquals(SortOrder.EARLIEST, settings.first().order)
                sortBy(SortOrder.NAME)
                val today = days.value
                select(today)
                val shown = settings.first()
                step(-1, shown)
                assertEquals(today, settings.first().day)
                coroutineScope { repeat(3) { launch { step(1, shown) } } }
                assertEquals(today.plusDays(3), settings.first().day)
                step(-1, settings.first())
                assertEquals(today.plusDays(2), settings.first().day)
                select(date)
            }
            withRepository(file) {
                assertEquals(Settings(date, SortOrder.NAME, days.value), settings.first())
            }
        } finally {
            file.delete()
        }
    }

    private suspend fun withRepository(file: File, block: suspend SettingsRepository.() -> Unit) {
        val job = SupervisorJob()
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(job + Dispatchers.IO)) { file }
        try {
            SettingsRepository(store, days).block()
        } finally {
            job.cancelAndJoin()
        }
    }
}
