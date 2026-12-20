package ru.soldatov.lab9.inventory.ui.item

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import ru.soldatov.lab9.inventory.R
import ru.soldatov.lab9.inventory.ui.*

@Composable
fun ItemEntryScreen(
    onBack: () -> Unit,
    model: ItemEntryViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val scope = rememberCoroutineScope()
    ItemEntryBody(model, R.string.add_item, onBack) { scope.launch { model.saveItem() } }
}

@Composable
fun ItemEntryBody(
    model: ItemFormViewModel,
    heading: Int,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    HandleResult(model, onBack)
    val state = model.itemUiState
    val value = state.itemDetails
    val focus = LocalFocusManager.current
    Scaffold(
        topBar = { InventoryTopBar(heading, onBack, !model.busy) },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding()
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (heading == R.string.edit_item && value.id == 0) {
                if (model.busy) CircularProgressIndicator() else Text(stringResource(R.string.error_item))
                return@Column
            }
            EntryField(
                value = value.name,
                label = R.string.name,
                options = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next,
                ),
            ) { model.updateUiState(value.copy(name = it)) }
            EntryField(
                value = value.price,
                label = R.string.price,
                error = if (value.price.isNotEmpty() && value.priceValue() == null) R.string.price_error else null,
                options = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                prefix = inventoryCurrency().currency?.symbol,
            ) { model.updateUiState(value.copy(price = it)) }
            EntryField(
                value = value.quantity,
                label = R.string.quantity,
                error = if (value.quantity.isNotEmpty() && value.quantityValue() == null) R.string.quantity_error else null,
                options = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            ) { model.updateUiState(value.copy(quantity = it)) }
            Text(stringResource(R.string.required), Modifier.padding(start = 16.dp))
            Button(
                onClick = {
                    focus.clearFocus()
                    onSave()
                },
                enabled = state.isEntryValid && !model.busy,
                shape = controlShape,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.save)) }
        }
    }
}

@Composable
private fun EntryField(
    value: String,
    label: Int,
    options: KeyboardOptions,
    error: Int? = null,
    prefix: String? = null,
    change: (String) -> Unit,
) {
    val container = Color(0xFFE9DFF9)
    OutlinedTextField(
        value = value,
        onValueChange = change,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(label) + "*") },
        shape = controlShape,
        singleLine = true,
        keyboardOptions = options,
        isError = error != null,
        prefix = if (prefix == null) null else ({ Text(prefix) }),
        supportingText = if (error == null) null else ({ Text(stringResource(error)) }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = container, unfocusedContainerColor = container,
        ),
    )
}
