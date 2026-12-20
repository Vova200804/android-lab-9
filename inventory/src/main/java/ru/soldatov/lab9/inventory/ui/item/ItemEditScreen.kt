package ru.soldatov.lab9.inventory.ui.item

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import ru.soldatov.lab9.inventory.R
import ru.soldatov.lab9.inventory.ui.AppViewModelProvider

@Composable
fun ItemEditScreen(
    onBack: () -> Unit,
    model: ItemEditViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val scope = rememberCoroutineScope()
    ItemEntryBody(model, R.string.edit_item, onBack) { scope.launch { model.updateItem() } }
}
