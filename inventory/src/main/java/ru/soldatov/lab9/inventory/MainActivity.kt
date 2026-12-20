package ru.soldatov.lab9.inventory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.soldatov.lab9.inventory.ui.home.HomeScreen
import ru.soldatov.lab9.inventory.ui.item.ItemDetailsScreen
import ru.soldatov.lab9.inventory.ui.item.ItemEditScreen
import ru.soldatov.lab9.inventory.ui.item.ItemEntryScreen

private val colors = lightColorScheme(
    primary = Color(0xFF6D3CD0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF21005D),
    background = Color(0xFFF2FEFF),
    onBackground = Color(0xFF171D1E),
    surface = Color(0xFFF2FEFF),
    onSurface = Color(0xFF171D1E),
    surfaceVariant = Color(0xFFE8E1EC),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF79747E),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        setContent {
            MaterialTheme(colorScheme = colors) {
                Box(Modifier.fillMaxSize().background(colors.primary).statusBarsPadding()) {
                    Surface(Modifier.fillMaxSize()) { InventoryApp() }
                }
            }
        }
    }
}

@Composable
private fun InventoryApp() {
    val nav = rememberNavController()
    val args = listOf(navArgument("itemId") { type = NavType.IntType })
    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onAdd = { nav.navigate("add") { launchSingleTop = true } },
                onOpen = { nav.navigate("details/$it") { launchSingleTop = true } },
            )
        }
        composable("add") {
            ItemEntryScreen(onBack = { nav.popBackStack() })
        }
        composable("details/{itemId}", arguments = args) {
            ItemDetailsScreen(
                onEdit = { nav.navigate("edit/$it") { launchSingleTop = true } },
                onBack = { nav.popBackStack() },
            )
        }
        composable("edit/{itemId}", arguments = args) {
            ItemEditScreen(onBack = { nav.navigateUp() })
        }
    }
}
