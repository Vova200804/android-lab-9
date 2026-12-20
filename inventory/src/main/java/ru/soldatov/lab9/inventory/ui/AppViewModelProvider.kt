package ru.soldatov.lab9.inventory.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.soldatov.lab9.inventory.InventoryApplication
import ru.soldatov.lab9.inventory.ui.home.HomeViewModel
import ru.soldatov.lab9.inventory.ui.item.ItemDetailsViewModel
import ru.soldatov.lab9.inventory.ui.item.ItemEditViewModel
import ru.soldatov.lab9.inventory.ui.item.ItemEntryViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { HomeViewModel(repository()) }
        initializer { ItemEntryViewModel(repository()) }
        initializer { ItemEditViewModel(createSavedStateHandle(), repository()) }
        initializer { ItemDetailsViewModel(createSavedStateHandle(), repository()) }
    }

    private fun CreationExtras.repository() =
        (this[APPLICATION_KEY] as InventoryApplication).container.itemsRepository
}
