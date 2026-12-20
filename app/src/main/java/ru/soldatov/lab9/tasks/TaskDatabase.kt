package ru.soldatov.lab9.tasks

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE epochDay = :day ORDER BY minuteOfDay, id")
    fun observeDay(day: Long): Flow<List<Task>>

    @Insert
    suspend fun insert(task: Task): Long

    @Update
    suspend fun update(task: Task): Int

    @Delete
    suspend fun delete(task: Task): Int
}

@Database(entities = [Task::class], version = 1, exportSchema = false)
abstract class TaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}

class TasksRepository(private val dao: TaskDao) {
    fun observeDay(day: Long) = dao.observeDay(day)

    suspend fun save(task: Task) {
        val valid = requireNotNull(task.validated())
        if (valid.id == 0L) dao.insert(valid) else check(dao.update(valid) == 1)
    }

    suspend fun delete(task: Task) {
        check(dao.delete(task) == 1)
    }
}
