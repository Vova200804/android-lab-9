package ru.soldatov.lab9.inventory.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ru.soldatov.lab9.inventory.data.Item
import ru.soldatov.lab9.inventory.data.ItemsRepository

fun inventoryFactory(repository: ItemsRepository) = viewModelFactory {
    initializer { HomeViewModel(repository) }
    initializer { ItemEntryViewModel(repository) }
    initializer { ItemEditViewModel(createSavedStateHandle(), repository) }
    initializer { ItemDetailsViewModel(createSavedStateHandle(), repository) }
}

data class HomeUiState(val items: List<Item> = emptyList(), val loading: Boolean = true,
                       val error: String? = null)

class HomeViewModel(repository: ItemsRepository) : ViewModel() {
    val homeUiState = repository.getAllItemsStream()
        .map { HomeUiState(items = it, loading = false) }
        .catch { emit(HomeUiState(loading = false, error = "Не удалось загрузить товары.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}

// Результат записи сохраняется в модели, чтобы поворот устройства не прервал переход назад.
abstract class ItemActionViewModel : ViewModel() {
    var busy by mutableStateOf(false)
        private set
    var completed by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        protected set

    fun dismissError() { error = null }

    protected fun execute(closeAfter: Boolean = false, action: suspend () -> Unit) {
        if (busy || completed) return
        busy = true
        viewModelScope.launch {
            try {
                action()
                completed = closeAfter
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = "Не удалось выполнить операцию. Попробуйте ещё раз."
            } finally {
                busy = false
            }
        }
    }
}

data class ItemDetailsUiState(val item: Item? = null, val loading: Boolean = true) {
    val outOfStock get() = (item?.quantity ?: 0) <= 0
}

class ItemDetailsViewModel(
    handle: SavedStateHandle,
    private val repository: ItemsRepository,
) : ItemActionViewModel() {
    private val itemId = checkNotNull(handle.get<Int>("itemId"))
    val uiState = repository.getItemStream(itemId)
        .map { ItemDetailsUiState(it, loading = false) }
        .catch {
            error = "Не удалось открыть карточку товара."
            emit(ItemDetailsUiState(loading = false))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ItemDetailsUiState())

    fun reduceQuantityByOne() {
        if (uiState.value.outOfStock) return
        execute {
            if (!repository.sellOne(itemId)) error = "Товара больше нет на складе."
        }
    }

    fun deleteItem() {
        val item = uiState.value.item ?: return
        execute(closeAfter = true) { repository.deleteItem(item) }
    }
}

abstract class ItemFormViewModel(
    private val repository: ItemsRepository,
    private val itemId: Int?,
) : ItemActionViewModel() {
    var draft by mutableStateOf<ItemDetails?>(null)
        private set

    init {
        if (itemId == null) {
            draft = ItemDetails()
        } else {
            execute {
                draft = repository.getItemStream(itemId).first()?.toItemDetails()
            }
        }
    }

    fun updateUiState(value: ItemDetails) {
        if (!busy) draft = value
    }

    fun saveItem() {
        val item = draft?.toItem() ?: return
        execute(closeAfter = true) {
            if (itemId == null) repository.insertItem(item) else repository.updateItem(item)
        }
    }
}

class ItemEntryViewModel(repository: ItemsRepository) : ItemFormViewModel(repository, null)

class ItemEditViewModel(handle: SavedStateHandle, repository: ItemsRepository) :
    ItemFormViewModel(repository, checkNotNull(handle.get<Int>("itemId")))
