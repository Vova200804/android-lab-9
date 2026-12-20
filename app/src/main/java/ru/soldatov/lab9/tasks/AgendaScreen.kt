package ru.soldatov.lab9.tasks

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.TextStyle
import kotlinx.coroutines.delay

@Composable
fun AgendaScreen(
    agenda: Agenda,
    onSelect: (LocalDate) -> Unit,
    onStep: (Int) -> Unit,
    onSort: (SortOrder) -> Unit,
    onOpen: (Task) -> Unit,
    onCreate: () -> Unit,
) {
    val day = agenda.settings.day
    val owner = LocalLifecycleOwner.current
    val today by produceState(LocalDate.now(), owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                val now = ZonedDateTime.now()
                value = now.toLocalDate()
                val midnight = value.plusDays(1).atStartOfDay(now.zone)
                delay(Duration.between(now, midnight).toMillis().coerceAtLeast(1L))
            }
        }
    }
    var picking by rememberSaveable { mutableStateOf(false) }
    if (picking) DateDialog(day, onSelect) { picking = false }
    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreate,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                icon = { Icon(Icons.Rounded.Add, null) },
                text = { Text("Добавить задачу") },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().pointerInput(day, today) {
                var drag = 0f
                val threshold = 60.dp.toPx()
                detectHorizontalDragGestures(
                    onDragStart = { drag = 0f },
                    onDragEnd = {
                        if (drag < -threshold) onStep(1)
                        if (drag > threshold && day > today) onStep(-1)
                    },
                ) { _, delta -> drag += delta }
            },
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 98.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Мои задачи", Modifier.weight(1f), fontSize = 28.sp,
                        fontWeight = FontWeight.Bold, lineHeight = 32.sp)
                    if (day != today) {
                        TextButton(onClick = { onSelect(today) }) { Text("Сегодня") }
                    }
                    FilledTonalIconButton(
                        onClick = { picking = true },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary,
                        ),
                    ) { Icon(Icons.Rounded.CalendarMonth, "Календарь") }
                }
            }
            item { DateStrip(day, today, onSelect, onStep) { picking = true } }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(countLabel(agenda.tasks.size), Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    SortMenu(agenda.settings.order, onSort)
                }
            }
            if (agenda.tasks.isEmpty()) {
                item {
                    Column(Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.primaryContainer) {
                            Icon(Icons.Rounded.EventAvailable, null,
                                Modifier.padding(18.dp).size(34.dp),
                                tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("На этот день задач нет", fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleMedium)
                        Text("Добавьте первую задачу", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            items(agenda.tasks, key = { it.id }) { task ->
                Surface(
                    onClick = { onOpen(task) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(task.timeLabel(), Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(task.title, fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(task.description, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(Icons.Rounded.ChevronRight, null,
                            Modifier.size(20.dp), tint = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }
}

@Composable
private fun DateStrip(
    day: LocalDate,
    today: LocalDate,
    onSelect: (LocalDate) -> Unit,
    onStep: (Int) -> Unit,
    openCalendar: () -> Unit,
) {
    val palette = MaterialTheme.colorScheme
    val start = if (day < today) day else maxOf(today, day.minusDays(2))
    Surface(shape = RoundedCornerShape(24.dp), color = Color(0xFF124E44), contentColor = Color.White) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onStep(-1) },
                    enabled = day > today,
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = Color.White, disabledContentColor = Color.White.copy(alpha = .35f)
                    ),
                ) { Icon(Icons.Rounded.ChevronLeft, "Предыдущий день") }
                TextButton(onClick = openCalendar, modifier = Modifier.weight(1f)) {
                    Text(day.dateLabel(), fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                        color = Color.White)
                }
                IconButton(onClick = { onStep(1) }) {
                    Icon(Icons.Rounded.ChevronRight, "Следующий день")
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(5) { offset ->
                    val date = start.plusDays(offset.toLong())
                    val selected = day == date
                    Surface(
                        onClick = { onSelect(date) },
                        modifier = Modifier.weight(1f).semantics {
                            contentDescription = date.dateLabel()
                        },
                        color = if (selected) palette.primaryContainer else Color.Transparent,
                        contentColor = if (selected) palette.onPrimaryContainer else Color.White,
                        shape = RoundedCornerShape(15.dp),
                    ) {
                        Column(Modifier.padding(vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(date.dayOfWeek.getDisplayName(TextStyle.SHORT, russian)
                                .uppercase(russian), fontSize = 12.sp, lineHeight = 16.sp)
                            Text(date.dayOfMonth.toString(), fontSize = 20.sp,
                                lineHeight = 26.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SortMenu(current: SortOrder, onSort: (SortOrder) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }) {
            Icon(Icons.AutoMirrored.Rounded.Sort, "Сортировка", Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text(current.label)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            SortOrder.entries.forEach { order ->
                DropdownMenuItem(
                    text = { Text(order.label) },
                    onClick = { expanded = false; onSort(order) },
                    trailingIcon = {
                        if (order == current) Icon(Icons.Rounded.Check, "Выбрано")
                    },
                )
            }
        }
    }
}
