package ru.soldatov.lab9.inventory.data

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
