package ru.soldatov.lab9.inventory

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import ru.soldatov.lab9.inventory.data.InventoryDatabase
import ru.soldatov.lab9.inventory.data.Item
import ru.soldatov.lab9.inventory.data.ItemDao

@RunWith(AndroidJUnit4::class)
class ItemDaoTest {
    private lateinit var db: InventoryDatabase
    private lateinit var dao: ItemDao
    private val item1 = Item(1, "Apples", 10.0, 20)
    private val item2 = Item(2, "Bananas", 15.0, 97)
    private val pencil = Item(1, "Карандаш", 30.0, 5)
    private val album = Item(2, "Альбом", 129.90, 2)

    @Before
    fun open() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, InventoryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.itemDao()
    }

    @After
    fun close() = db.close()

    private suspend fun addOneItemToDb() { dao.insert(item1) }

    private suspend fun addTwoItemsToDb() {
        // Обратный порядок вставки проверяет ORDER BY name.
        dao.insert(item2)
        dao.insert(item1)
    }

    @Test
    fun daoInsert_insertsItemIntoDB() = runBlocking {
        addOneItemToDb()
        assertEquals(item1, dao.getAllItems().first().single())
        assertEquals(item1, dao.getItem(1).first())
    }

    @Test
    fun daoGetAllItems_returnsAllItemsFromDB() = runBlocking {
        addTwoItemsToDb()
        assertEquals(listOf(item1, item2), dao.getAllItems().first())
    }

    @Test
    fun duplicateIdDoesNotOverwriteExistingRow() = runBlocking {
        dao.insert(pencil)
        assertEquals(-1L, dao.insert(album.copy(id = pencil.id)))
        assertEquals(pencil, dao.getItem(pencil.id).first())
    }

    @Test
    fun editUpdatesExistingRow() = runBlocking {
        dao.insert(album)
        val edited = album.copy(name = "Блокнот", quantity = 18, price = 93.50)
        assertEquals(1, dao.update(edited))
        assertEquals(edited, dao.getAllItems().first().single())
    }

    @Test
    fun deleteRemovesOnlyOneRow() = runBlocking {
        dao.insert(pencil)
        dao.insert(album)
        assertEquals(1, dao.delete(pencil))
        assertNull(dao.getItem(pencil.id).first())
        assertEquals(album, dao.getAllItems().first().single())
    }

    @Test
    fun saleDecrementsByOneAndStopsAtZero() = runBlocking {
        dao.insert(album)
        assertEquals(1, dao.sellOne(album.id))
        assertEquals(1, dao.getItem(album.id).first()!!.quantity)
        assertEquals(1, dao.sellOne(album.id))
        assertEquals(0, dao.sellOne(album.id))
        assertEquals(0, dao.getItem(album.id).first()!!.quantity)
    }

    @Test
    fun simultaneousBuyersCannotSellTheLastUnitTwice() = runBlocking {
        dao.insert(album.copy(quantity = 1))
        val sales = List(8) { async(Dispatchers.IO) { dao.sellOne(album.id) } }.awaitAll()
        assertEquals(1, sales.sum())
        assertEquals(0, dao.getItem(album.id).first()!!.quantity)
    }
}
