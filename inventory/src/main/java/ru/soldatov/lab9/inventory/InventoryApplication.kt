package ru.soldatov.lab9.inventory

import android.app.Application
import ru.soldatov.lab9.inventory.data.AppContainer

class InventoryApplication : Application() {
    val container by lazy { AppContainer(this) }
}
