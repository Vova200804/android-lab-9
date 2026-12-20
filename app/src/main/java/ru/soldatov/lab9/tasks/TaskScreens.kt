package ru.soldatov.lab9.tasks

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
private fun TaskPage(
    heading: String,
    back: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = back) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Назад") }
            Text(heading, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        content()
    }
}

@Composable
fun TaskEditor(
    task: Task,
    busy: Boolean,
    onChange: (Task) -> Unit,
    save: () -> Unit,
    back: () -> Unit,
) {
    var showDate by rememberSaveable { mutableStateOf(false) }
    var showTime by rememberSaveable { mutableStateOf(false) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val date = LocalDate.ofEpochDay(task.epochDay)
    val focus = LocalFocusManager.current
    if (showDate) {
        DateDialog(date, { onChange(task.copy(epochDay = it.toEpochDay())) }) { showDate = false }
    }
    if (showTime) {
        TimeDialog(task.minuteOfDay, { onChange(task.copy(minuteOfDay = it)) }) { showTime = false }
    }

    TaskPage(if (task.id == 0L) "Новая задача" else "Изменить задачу", back) {
        OutlinedTextField(
            value = task.title,
            onValueChange = { onChange(task.copy(title = it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Название") },
            singleLine = true,
            isError = submitted && task.title.isBlank(),
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next,
            ),
        )
        PickerRow(Icons.Rounded.CalendarMonth, "Дата", date.dateLabel()) {
            focus.clearFocus()
            showDate = true
        }
        PickerRow(Icons.Rounded.Schedule, "Время", task.timeLabel()) {
            focus.clearFocus()
            showTime = true
        }
        OutlinedTextField(
            value = task.description,
            onValueChange = { onChange(task.copy(description = it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Описание") },
            minLines = 4,
            maxLines = 8,
            isError = submitted && task.description.isBlank(),
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        )
        if (submitted && task.validated() == null) {
            Text("Заполните название и описание задачи.", color = MaterialTheme.colorScheme.error)
        }
        Button(
            enabled = !busy,
            onClick = {
                focus.clearFocus()
                submitted = true
                if (task.validated() != null) save()
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        ) { Text("Сохранить") }
    }
}

@Composable
private fun PickerRow(icon: ImageVector, label: String, value: String, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            Text(value, fontWeight = FontWeight.SemiBold)
            Icon(Icons.Rounded.ExpandMore, null, Modifier.size(18.dp))
        }
    }
}

@Composable
fun TaskDetails(
    task: Task,
    busy: Boolean,
    edit: () -> Unit,
    delete: () -> Unit,
    back: () -> Unit,
) {
    var confirming by rememberSaveable { mutableStateOf(false) }
    val palette = MaterialTheme.colorScheme
    TaskPage("Детали задачи", back) {
        Surface(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Schedule, null, tint = palette.primary)
                    Text(task.timeLabel(), fontWeight = FontWeight.Bold, color = palette.primary)
                    Text(LocalDate.ofEpochDay(task.epochDay).dateLabel(), color = palette.onSurfaceVariant)
                }
                Text(task.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                HorizontalDivider()
                Text(task.description, style = MaterialTheme.typography.bodyLarge)
            }
        }
        Button(onClick = edit, enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Icon(Icons.Rounded.Edit, null, Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Изменить")
        }
        TextButton(onClick = { confirming = true }, enabled = !busy,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            colors = ButtonDefaults.textButtonColors(contentColor = palette.error)) {
            Icon(Icons.Rounded.DeleteOutline, null)
            Spacer(Modifier.width(6.dp))
            Text("Удалить")
        }
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text("Удалить задачу?") },
            text = { Text("Восстановить её не получится.") },
            confirmButton = {
                TextButton(onClick = { confirming = false; delete() }) {
                    Text("Удалить", color = palette.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirming = false }) { Text("Отмена") } },
        )
    }
}
