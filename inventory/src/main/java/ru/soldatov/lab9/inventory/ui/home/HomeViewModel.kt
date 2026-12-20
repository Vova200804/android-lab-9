package ru.soldatov.lab9.inventory.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import ru.soldatov.lab9.inventory.data.Item
import ru.soldatov.lab9.inventory.data.ItemsRepository

data class HomeUiState(
    val itemList: List<Item> = emptyList(),
    val loading: Boolean = true,
    val loadFailed: Boolean = false,
)

class HomeViewModel(repository: ItemsRepository) : ViewModel() {
    val homeUiState = repository.getAllItemsStream()
        .map { HomeUiState(it, loading = false) }
        .catch { emit(HomeUiState(loading = false, loadFailed = true)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
