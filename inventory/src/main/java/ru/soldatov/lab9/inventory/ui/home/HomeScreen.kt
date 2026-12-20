package ru.soldatov.lab9.inventory.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.soldatov.lab9.inventory.R
import ru.soldatov.lab9.inventory.data.Item
import ru.soldatov.lab9.inventory.ui.*

@Composable
fun HomeScreen(
    onAdd: () -> Unit,
    onOpen: (Int) -> Unit,
    model: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by model.homeUiState.collectAsStateWithLifecycle()
    Scaffold(
        topBar = { InventoryTopBar(R.string.app_name) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd, shape = controlShape) {
                Icon(Icons.Default.Add, stringResource(R.string.add_item))
            }
        },
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(insets), contentAlignment = Alignment.TopCenter) {
            when {
                state.loading -> CircularProgressIndicator()
                state.loadFailed -> Text(stringResource(R.string.error_list))
                state.itemList.isEmpty() -> Text(stringResource(R.string.empty), Modifier.padding(16.dp))
                else -> HomeBody(state.itemList, onOpen)
            }
        }
    }
}

@Composable
private fun HomeBody(itemList: List<Item>, onOpen: (Int) -> Unit) {
    val currency = inventoryCurrency()
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(itemList, key = { it.id }) { item ->
            Card(
                onClick = { onOpen(item.id) },
                shape = itemShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(item.name, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                        Text(currency.format(item.price), style = MaterialTheme.typography.titleMedium)
                    }
                    Text(stringResource(R.string.stock, item.quantity),
                        style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
