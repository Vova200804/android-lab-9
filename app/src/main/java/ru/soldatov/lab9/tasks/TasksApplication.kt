package ru.soldatov.lab9.tasks

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room

private val Context.settingsStore by preferencesDataStore(name = "tasks_settings")

class TasksApplication : Application() {
    private val database by lazy {
        Room.databaseBuilder(this, TaskDatabase::class.java, "tasks.db").build()
    }
    val tasks by lazy { TasksRepository(database.taskDao()) }
    val settings by lazy { SettingsRepository(settingsStore) }
}
