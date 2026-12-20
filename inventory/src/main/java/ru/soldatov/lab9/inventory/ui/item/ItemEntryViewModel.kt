package ru.soldatov.lab9.inventory.ui.item

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ru.soldatov.lab9.inventory.data.ItemsRepository
import ru.soldatov.lab9.inventory.ui.ItemActionViewModel
import ru.soldatov.lab9.inventory.ui.ItemDetails
import ru.soldatov.lab9.inventory.ui.ItemUiState

abstract class ItemFormViewModel : ItemActionViewModel() {
    var itemUiState by mutableStateOf(ItemUiState())
        protected set

    fun updateUiState(value: ItemDetails) {
        if (!busy) itemUiState = ItemUiState(value)
    }
}

class ItemEntryViewModel(private val repository: ItemsRepository) : ItemFormViewModel() {
    suspend fun saveItem() {
        val item = itemUiState.itemDetails.toItem() ?: return
        execute(closeAfter = true) { repository.insertItem(item) }
    }
}
