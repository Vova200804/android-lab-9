package ru.soldatov.lab9.tasks

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskDaoTest {
    private lateinit var db: TaskDatabase
    private lateinit var dao: TaskDao
    private val task = Task(epochDay = 20000, minuteOfDay = 600, title = "Лекция", description = "Ауд. 4")

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, TaskDatabase::class.java).build()
        dao = db.taskDao()
    }

    @After
    fun close() = db.close()

    @Test
    fun insertReturnsGeneratedId() = runBlocking {
        val id = dao.insert(task)
        assertTrue(id > 0)
        assertEquals(task.copy(id = id), dao.observeDay(20000).first().single())
    }

    @Test
    fun queryFiltersByDateAndOrdersByTime() = runBlocking {
        val late = dao.insert(task)
        dao.insert(task.copy(epochDay = 20001))
        val early = dao.insert(task.copy(minuteOfDay = 40))
        assertEquals(listOf(early, late), dao.observeDay(20000).first().map { it.id })
    }

    @Test
    fun updateMovesTaskToAnotherDay() = runBlocking {
        val id = dao.insert(task)
        val edited = task.copy(id = id, epochDay = 20001, minuteOfDay = 630, title = "Практика")
        assertEquals(1, dao.update(edited))
        assertTrue(dao.observeDay(20000).first().isEmpty())
        assertEquals(edited, dao.observeDay(20001).first().single())
    }

    @Test
    fun deleteRemovesOnlySelectedTask() = runBlocking {
        val id = dao.insert(task)
        val otherId = dao.insert(task)
        assertEquals(1, dao.delete(task.copy(id = id)))
        assertEquals(otherId, dao.observeDay(20000).first().single().id)
    }
}
