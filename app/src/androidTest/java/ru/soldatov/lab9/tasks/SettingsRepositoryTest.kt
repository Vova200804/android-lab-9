package ru.soldatov.lab9.tasks

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsRepositoryTest {
    @Test
    fun dateAndOrderSurviveReopeningFile() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = File.createTempFile("settings", ".preferences_pb", context.cacheDir)
        try {
            val date = LocalDate.of(2032, 2, 29)
            withRepository(file) {
                assertEquals(SortOrder.EARLIEST, settings.first().order)
                sortBy(SortOrder.NAME)
                val today = LocalDate.now()
                select(today)
                step(-1)
                assertEquals(today, settings.first().day)
                coroutineScope { repeat(3) { launch { step(1) } } }
                assertEquals(today.plusDays(3), settings.first().day)
                step(-1)
                assertEquals(today.plusDays(2), settings.first().day)
                select(date)
            }
            withRepository(file) {
                assertEquals(Settings(date, SortOrder.NAME), settings.first())
            }
        } finally {
            file.delete()
        }
    }

    private suspend fun withRepository(file: File, block: suspend SettingsRepository.() -> Unit) {
        val job = SupervisorJob()
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(job + Dispatchers.IO)) { file }
        try {
            SettingsRepository(store).block()
        } finally {
            job.cancelAndJoin()
        }
    }
}
