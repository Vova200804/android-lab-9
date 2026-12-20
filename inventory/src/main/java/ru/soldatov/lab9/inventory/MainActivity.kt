package ru.soldatov.lab9.inventory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.soldatov.lab9.inventory.data.ItemsRepository
import ru.soldatov.lab9.inventory.ui.*

private val colors = lightColorScheme(
    primary = Color(0xFF4154A2),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5E9FF),
    onPrimaryContainer = Color(0xFF23356E),
    background = Color(0xFFF5F6FB),
    onBackground = Color(0xFF1F2640),
    surface = Color.White,
    onSurface = Color(0xFF1F2640),
    onSurfaceVariant = Color(0xFF5C6379),
    outline = Color(0xFF7C859E),
    outlineVariant = Color(0xFFE3E7F2),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as InventoryApplication).container.itemsRepository
        setContent {
            MaterialTheme(colorScheme = colors) {
                Surface(color = colors.background) { InventoryApp(repository) }
            }
        }
    }
}

@Composable
private fun InventoryApp(repository: ItemsRepository) {
    val nav = rememberNavController()
    val factory = remember(repository) { inventoryFactory(repository) }
    val args = listOf(navArgument("itemId") { type = NavType.IntType })
    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            val model = viewModel<HomeViewModel>(factory = factory)
            val state by model.homeUiState.collectAsStateWithLifecycle()
            HomeScreen(state,
                onAdd = { nav.navigate("add") { launchSingleTop = true } },
                onOpen = { nav.navigate("details/$it") { launchSingleTop = true } },
            )
        }
        composable("add") {
            val model = viewModel<ItemEntryViewModel>(factory = factory)
            HandleResult(model) { nav.popBackStack() }
            ItemFormScreen(model, "Новый товар") { nav.navigateUp() }
        }
        composable("details/{itemId}", arguments = args) {
            val model = viewModel<ItemDetailsViewModel>(factory = factory)
            HandleResult(model) { nav.popBackStack() }
            ItemDetailsScreen(model,
                onEdit = { nav.navigate("edit/$it") { launchSingleTop = true } },
                onBack = { nav.navigateUp() },
            )
        }
        composable("edit/{itemId}", arguments = args) {
            val model = viewModel<ItemEditViewModel>(factory = factory)
            HandleResult(model) { nav.popBackStack() }
            ItemFormScreen(model, "Изменить товар") { nav.navigateUp() }
        }
    }
}

@Composable
private fun HandleResult(model: ItemActionViewModel, onCompleted: () -> Unit) {
    BackHandler(enabled = model.busy) {}
    LaunchedEffect(model.completed) {
        if (model.completed) onCompleted()
    }
    model.error?.let { message ->
        AlertDialog(
            onDismissRequest = model::dismissError,
            text = { Text(message) },
            confirmButton = { TextButton(onClick = model::dismissError) { Text("Понятно") } },
        )
    }
}
