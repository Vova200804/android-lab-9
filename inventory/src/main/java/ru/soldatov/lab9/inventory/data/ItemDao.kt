package ru.soldatov.lab9.inventory.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(item: Item): Long

    @Update
    suspend fun update(item: Item): Int

    @Delete
    suspend fun delete(item: Item): Int

    @Query("SELECT * FROM items WHERE id = :id")
    fun getItem(id: Int): Flow<Item?>

    @Query("SELECT * FROM items ORDER BY name ASC, id ASC")
    fun getAllItems(): Flow<List<Item>>

    // Проверка и списание выполняются одной командой даже при одновременных продажах.
    @Query("UPDATE items SET quantity = quantity - 1 WHERE id = :id AND quantity > 0")
    suspend fun sellOne(id: Int): Int
}
