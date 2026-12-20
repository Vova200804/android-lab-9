package ru.soldatov.lab9.inventory.ui.item

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import ru.soldatov.lab9.inventory.R
import ru.soldatov.lab9.inventory.ui.*

@Composable
fun ItemDetailsScreen(
    onEdit: (Int) -> Unit,
    onBack: () -> Unit,
    model: ItemDetailsViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    HandleResult(model, onBack)
    val state by model.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val item = state.item
    var confirming by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        topBar = { InventoryTopBar(R.string.details, onBack, !model.busy) },
        floatingActionButton = {
            if (item != null && !model.busy && !model.completed) {
                FloatingActionButton(onClick = { onEdit(item.id) }, shape = controlShape) {
                    Icon(Icons.Default.Edit, stringResource(R.string.edit_item))
                }
            }
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when {
                item != null -> {
                    Card(
                        shape = itemShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    ) {
                        Column(Modifier.fillMaxWidth().padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            DetailRow(R.string.name, item.name)
                            DetailRow(R.string.price, inventoryCurrency().format(item.price))
                            DetailRow(R.string.quantity, item.quantity.toString())
                        }
                    }
                    Button(
                        enabled = !model.busy && !state.outOfStock,
                        onClick = model::reduceQuantityByOne,
                        modifier = Modifier.fillMaxWidth(),
                        shape = controlShape,
                    ) { Text(stringResource(R.string.sell)) }
                    OutlinedButton(
                        onClick = { confirming = true },
                        enabled = !model.busy,
                        modifier = Modifier.fillMaxWidth(),
                        shape = controlShape,
                    ) { Text(stringResource(R.string.delete)) }
                }
                state.loading || model.busy || model.completed -> CircularProgressIndicator()
                else -> Text(stringResource(R.string.error_item))
            }
        }
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(stringResource(R.string.confirm)) },
            text = { Text(stringResource(R.string.confirm_text)) },
            confirmButton = {
                TextButton(onClick = {
                    confirming = false
                    scope.launch { model.deleteItem() }
                }) { Text(stringResource(R.string.yes)) }
            },
            dismissButton = {
                TextButton(onClick = { confirming = false }) { Text(stringResource(R.string.no)) }
            },
        )
    }
}

@Composable
private fun DetailRow(label: Int, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(label), Modifier.weight(1f))
        Text(value, Modifier.weight(1f), fontWeight = FontWeight.SemiBold,
            textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}
