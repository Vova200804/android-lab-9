package ru.soldatov.lab9.inventory.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.soldatov.lab9.inventory.data.total

@Composable
private fun ItemPage(
    title: String,
    busy: Boolean,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, enabled = !busy) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Назад")
            }
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        content()
    }
}

@Composable
fun ItemFormScreen(model: ItemFormViewModel, heading: String, onBack: () -> Unit) {
    var attempted by rememberSaveable { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    ItemPage(heading, model.busy, onBack) {
        val value = model.draft
        when {
            value != null -> {
                EntryField(
                    value = value.name,
                    label = "Название",
                    error = if (attempted && value.name.isBlank()) "Введите название товара" else null,
                    options = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next,
                    ),
                ) { model.updateUiState(value.copy(name = it)) }
                EntryField(
                    value = value.price,
                    label = "Цена за штуку, ₽",
                    error = if (attempted && value.priceValue() == null)
                        "Укажите цену в рублях, например 125,50" else null,
                    options = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                ) { model.updateUiState(value.copy(price = it)) }
                EntryField(
                    value = value.quantity,
                    label = "Количество, шт.",
                    error = if (attempted && value.quantityValue() == null)
                        "Введите целое число от 0 до 2 147 483 647" else null,
                    options = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                ) { model.updateUiState(value.copy(quantity = it)) }
                value.toItem()?.let { item ->
                    Surface(color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp)) {
                        Row(Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Стоимость партии", Modifier.weight(1f))
                            Text(item.total.rubles(), fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Button(
                    onClick = {
                        focus.clearFocus()
                        attempted = true
                        model.saveItem()
                    },
                    enabled = !model.busy,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                ) { Text("Сохранить") }
            }
            model.busy -> CircularProgressIndicator()
            else -> Text("Товар не найден")
        }
    }
}

@Composable
private fun EntryField(
    value: String,
    label: String,
    error: String?,
    options: KeyboardOptions,
    change: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = change,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        keyboardOptions = options,
        isError = error != null,
        supportingText = if (error == null) null else ({ Text(error) }),
    )
}

@Composable
fun ItemDetailsScreen(model: ItemDetailsViewModel, onEdit: (Int) -> Unit, onBack: () -> Unit) {
    val state by model.uiState.collectAsStateWithLifecycle()
    var confirming by rememberSaveable { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    ItemPage("Карточка товара", model.busy, onBack) {
        val item = state.item
        when {
            item != null -> {
                Surface(shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        StockLabel(item.quantity)
                        Text(item.name, style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold)
                        HorizontalDivider()
                        DetailRow("Цена за штуку", item.price.rubles())
                        DetailRow("Остаток", "${item.quantity} шт.")
                        DetailRow("Стоимость", item.total.rubles())
                    }
                }
                Button(
                    enabled = !model.busy && !state.outOfStock,
                    onClick = model::reduceQuantityByOne,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                ) {
                    Icon(Icons.Rounded.ShoppingCart, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Продать 1 шт.")
                }
                OutlinedButton(
                    onClick = { onEdit(item.id) },
                    enabled = !model.busy,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                ) {
                    Icon(Icons.Rounded.Edit, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Изменить")
                }
                TextButton(
                    onClick = { confirming = true },
                    enabled = !model.busy,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.error),
                ) { Text("Удалить") }
            }
            state.loading || model.busy || model.completed -> CircularProgressIndicator()
            else -> Text("Товар не найден")
        }
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text("Удалить товар?") },
            text = { Text("Карточка и сведения об остатке будут удалены.") },
            confirmButton = {
                TextButton(onClick = { confirming = false; model.deleteItem() }) {
                    Text("Удалить", color = colors.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirming = false }) { Text("Отмена") } },
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}
