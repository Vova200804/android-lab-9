package ru.soldatov.lab9.inventory.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import ru.soldatov.lab9.inventory.R
import ru.soldatov.lab9.inventory.data.Item

data class ItemDetailsUiState(val item: Item? = null, val loading: Boolean = true) {
    val outOfStock get() = (item?.quantity ?: 0) <= 0
}

abstract class ItemActionViewModel : ViewModel() {
    var busy by mutableStateOf(false)
        private set
    var completed by mutableStateOf(false)
        private set
    var error by mutableStateOf<Int?>(null)
        protected set

    fun dismissError() { error = null }

    // Запись принадлежит ViewModel. После поворота новый экран увидит completed.
    protected suspend fun execute(closeAfter: Boolean = false, action: suspend () -> Unit) {
        if (busy || completed) return
        busy = true
        viewModelScope.async(start = CoroutineStart.UNDISPATCHED) {
            try {
                action()
                completed = closeAfter
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = R.string.error_write
            } finally {
                busy = false
            }
        }.await()
    }
}
