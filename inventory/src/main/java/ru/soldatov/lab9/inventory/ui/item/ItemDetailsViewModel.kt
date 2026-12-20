package ru.soldatov.lab9.inventory.ui.item

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ru.soldatov.lab9.inventory.R
import ru.soldatov.lab9.inventory.data.ItemsRepository
import ru.soldatov.lab9.inventory.ui.ItemActionViewModel
import ru.soldatov.lab9.inventory.ui.ItemDetailsUiState

class ItemDetailsViewModel(
    handle: SavedStateHandle,
    private val repository: ItemsRepository,
) : ItemActionViewModel() {
    private val itemId = checkNotNull(handle.get<Int>("itemId"))
    val uiState = repository.getItemStream(itemId)
        .map { ItemDetailsUiState(it, loading = false) }
        .catch { emit(ItemDetailsUiState(loading = false)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ItemDetailsUiState())

    fun reduceQuantityByOne() {
        if (uiState.value.outOfStock) return
        viewModelScope.launch {
            execute {
                // Проверяем остаток ещё раз в SQL, чтобы исключить двойную продажу.
                if (!repository.sellOne(itemId)) error = R.string.out_of_stock
            }
        }
    }

    suspend fun deleteItem() {
        val item = uiState.value.item ?: return
        execute(closeAfter = true) { repository.deleteItem(item) }
    }
}
