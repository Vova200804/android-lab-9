package ru.soldatov.lab9.tasks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import java.time.LocalDate

private val colors = lightColorScheme(
    primary = Color(0xFF126453),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD4F2E6),
    onPrimaryContainer = Color(0xFF134F43),
    background = Color(0xFFF3F7F5),
    onBackground = Color(0xFF152F29),
    surface = Color.White,
    onSurface = Color(0xFF152F29),
    onSurfaceVariant = Color(0xFF546962),
    outline = Color(0xFF768982),
    outlineVariant = Color(0xFFDCE6E1),
)

class MainActivity : ComponentActivity() {
    private val model by viewModels<TasksViewModel> {
        val app = application as TasksApplication
        viewModelFactory { initializer { TasksViewModel(app.tasks, app.settings) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = colors) {
                Surface(Modifier.fillMaxSize(), color = colors.background) { TasksApp(model) }
            }
        }
    }
}

@Composable
private fun TasksApp(model: TasksViewModel) {
    val agenda by model.agenda.collectAsStateWithLifecycle()
    val draft = model.draft
    val details = model.details
    val day = agenda
    BackHandler(enabled = details != null || draft != null, onBack = model::back)
    when {
        draft != null -> TaskEditor(
            draft, model.busy, model::changeDraft, model::save, model::back
        )
        details != null -> TaskDetails(
            details, model.busy, { model.changeDraft(details) }, model::delete, model::back
        )
        day != null -> AgendaScreen(
            day, model::select, model::step, model::sortBy, model::open,
            onCreate = {
                model.changeDraft(Task(epochDay = day.settings.day.toEpochDay(), minuteOfDay = 9 * 60))
            },
        )
        else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
    model.error?.let { message ->
        AlertDialog(
            onDismissRequest = model::dismissError,
            text = { Text(message) },
            confirmButton = { TextButton(onClick = model::dismissError) { Text("Понятно") } },
        )
    }
}
