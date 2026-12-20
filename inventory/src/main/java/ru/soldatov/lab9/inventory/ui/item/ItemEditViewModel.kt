package ru.soldatov.lab9.inventory.ui.item

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import ru.soldatov.lab9.inventory.R
import ru.soldatov.lab9.inventory.data.ItemsRepository
import ru.soldatov.lab9.inventory.ui.toItemUiState

class ItemEditViewModel(
    handle: SavedStateHandle,
    private val repository: ItemsRepository,
) : ItemFormViewModel() {
    private val itemId = checkNotNull(handle.get<Int>("itemId"))

    init {
        viewModelScope.launch {
            execute {
                val item = repository.getItemStream(itemId).first()
                if (item == null) error = R.string.error_item else itemUiState = item.toItemUiState()
            }
        }
    }

    suspend fun updateItem() {
        val item = itemUiState.itemDetails.toItem() ?: return
        if (item.id == itemId) execute(closeAfter = true) { repository.updateItem(item) }
    }
}
