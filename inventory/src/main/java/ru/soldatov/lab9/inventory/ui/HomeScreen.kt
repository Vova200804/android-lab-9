package ru.soldatov.lab9.inventory.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.soldatov.lab9.inventory.data.Item
import ru.soldatov.lab9.inventory.data.total

@Composable
fun HomeScreen(state: HomeUiState, onAdd: () -> Unit, onOpen: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                icon = { Icon(Icons.Rounded.Add, null) },
                text = { Text("Добавить товар") },
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
            )
        },
    ) { insets ->
        LazyColumn(
            Modifier.fillMaxSize().padding(insets),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 98.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.Inventory2, null, Modifier.size(30.dp), tint = colors.primary)
                    Text("Мой склад", style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold)
                }
            }
            when {
                state.loading -> item { CircularProgressIndicator() }
                state.error != null -> item { Text(state.error, color = colors.error) }
                else -> {
                    item { Summary(state.items) }
                    item {
                        Text("Товары", Modifier.padding(top = 8.dp),
                            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    if (state.items.isEmpty()) {
                        item {
                            Column(Modifier.fillMaxWidth().padding(vertical = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Rounded.Inventory, null, Modifier.size(46.dp),
                                    tint = colors.primary)
                                Spacer(Modifier.height(12.dp))
                                Text("Склад пока пуст", style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold)
                                Text("Добавьте первый товар", color = colors.onSurfaceVariant)
                            }
                        }
                    }
                    items(state.items, key = { it.id }) { item ->
                        ItemCard(item) { onOpen(item.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Summary(items: List<Item>) {
    val stock = remember(items) { items.sumOf { it.quantity.toLong() } }
    val total = remember(items) { items.sumOf { it.total }.rubles() }
    Surface(shape = RoundedCornerShape(22.dp), color = Color(0xFF29396D), contentColor = Color.White) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text("Стоимость запасов", color = Color(0xFFCDD7FF))
            Text(total, fontWeight = FontWeight.Bold, fontSize = 29.sp, lineHeight = 36.sp)
            HorizontalDivider(Modifier.padding(vertical = 14.dp), color = Color.White.copy(alpha = .2f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Позиций  ${items.size}", fontWeight = FontWeight.Medium)
                Text("На складе  $stock шт.", fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun ItemCard(item: Item, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(onClick = onOpen, shape = RoundedCornerShape(18.dp), color = colors.surface) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 17.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(color = colors.primaryContainer, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Rounded.Inventory2, null, Modifier.padding(10.dp).size(22.dp),
                    tint = colors.primary)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium, maxLines = 2,
                    overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                Text("${item.price.rubles()} / шт.", style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant)
            }
            StockLabel(item.quantity)
            Icon(Icons.Rounded.ChevronRight, null, Modifier.size(18.dp), tint = colors.outline)
        }
    }
}

@Composable
fun StockLabel(quantity: Int) {
    val empty = quantity == 0
    Surface(
        color = if (empty) Color(0xFFFFEBE5) else Color(0xFFE1F4ED),
        contentColor = if (empty) Color(0xFF943619) else Color(0xFF176248),
        shape = RoundedCornerShape(10.dp),
    ) {
        Text(if (empty) "Нет в наличии" else "$quantity шт.",
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 9.dp),
            fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
