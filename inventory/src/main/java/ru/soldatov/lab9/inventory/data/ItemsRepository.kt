package ru.soldatov.lab9.inventory.data

import kotlinx.coroutines.flow.Flow

interface ItemsRepository {
    fun getAllItemsStream(): Flow<List<Item>>
    fun getItemStream(id: Int): Flow<Item?>
    suspend fun insertItem(item: Item)
    suspend fun updateItem(item: Item)
    suspend fun deleteItem(item: Item)
    suspend fun sellOne(id: Int): Boolean
}

class OfflineItemsRepository(private val dao: ItemDao) : ItemsRepository {
    override fun getAllItemsStream() = dao.getAllItems()
    override fun getItemStream(id: Int) = dao.getItem(id)

    override suspend fun insertItem(item: Item) {
        check(dao.insert(item) != -1L)
    }

    override suspend fun updateItem(item: Item) {
        check(dao.update(item) == 1)
    }

    override suspend fun deleteItem(item: Item) {
        check(dao.delete(item) == 1)
    }

    override suspend fun sellOne(id: Int) = dao.sellOne(id) == 1
}
