package ru.soldatov.lab9.inventory.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Item::class], version = 1, exportSchema = false)
abstract class InventoryDatabase : RoomDatabase() {
    abstract fun itemDao(): ItemDao

    companion object {
        @Volatile
        private var Instance: InventoryDatabase? = null

        fun getDatabase(context: Context): InventoryDatabase = Instance ?: synchronized(this) {
            Instance ?: run {
                val app = context.applicationContext
                // При обновлении оставляем доступ к товарам из предыдущей версии приложения.
                val legacy = app.getDatabasePath("inventory.db").exists()
                val name = if (legacy) "inventory.db" else "item_database"
                val builder = Room.databaseBuilder(app, InventoryDatabase::class.java, name)
                if (!legacy) builder.fallbackToDestructiveMigration(dropAllTables = false)
                builder.build().also { Instance = it }
            }
        }
    }
}
