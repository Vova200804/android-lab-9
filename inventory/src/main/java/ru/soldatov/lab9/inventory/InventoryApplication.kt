package ru.soldatov.lab9.inventory

import android.app.Application
import android.content.Context
import ru.soldatov.lab9.inventory.data.InventoryDatabase
import ru.soldatov.lab9.inventory.data.ItemsRepository
import ru.soldatov.lab9.inventory.data.OfflineItemsRepository

class AppContainer(context: Context) {
    val itemsRepository: ItemsRepository by lazy {
        OfflineItemsRepository(InventoryDatabase.getDatabase(context).itemDao())
    }
}

class InventoryApplication : Application() {
    val container by lazy { AppContainer(this) }
}
