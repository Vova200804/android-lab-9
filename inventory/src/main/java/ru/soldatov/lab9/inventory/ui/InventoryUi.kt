package ru.soldatov.lab9.inventory.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale
import ru.soldatov.lab9.inventory.R

val itemShape = CutCornerShape(topEnd = 16.dp, bottomStart = 16.dp)
val controlShape = CutCornerShape(topEnd = 8.dp, bottomStart = 8.dp)

@Composable
fun inventoryCurrency(): NumberFormat {
    val locale = LocalConfiguration.current.locales[0]
    return remember(locale) {
        NumberFormat.getCurrencyInstance(
            if (locale.language == "ru") Locale.forLanguageTag("ru-RU") else Locale.US
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryTopBar(title: Int, onBack: (() -> Unit)? = null, enabled: Boolean = true) {
    CenterAlignedTopAppBar(
        title = { Text(stringResource(title)) },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack, enabled = enabled) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                }
            }
        },
    )
}

@Composable
fun HandleResult(model: ItemActionViewModel, onCompleted: () -> Unit) {
    BackHandler(enabled = model.busy) {}
    LaunchedEffect(model.completed) {
        if (model.completed) onCompleted()
    }
    model.error?.let { message ->
        AlertDialog(
            onDismissRequest = model::dismissError,
            text = { Text(stringResource(message)) },
            confirmButton = {
                TextButton(onClick = model::dismissError) { Text(stringResource(R.string.ok)) }
            },
        )
    }
}
