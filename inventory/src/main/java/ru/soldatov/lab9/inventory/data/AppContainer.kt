package ru.soldatov.lab9.inventory.data

import android.content.Context

class AppContainer(context: Context) {
    val itemsRepository: ItemsRepository by lazy {
        OfflineItemsRepository(InventoryDatabase.getDatabase(context).itemDao())
    }
}
