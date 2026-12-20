package ru.soldatov.lab9.tasks

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.text.Collator
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

// Храним календарную дату и местное время отдельно, без пересчёта часовых поясов.
@Entity(tableName = "tasks", indices = [Index("epochDay")])
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val minuteOfDay: Int,
    val title: String = "",
    val description: String = "",
)

val russian: Locale = Locale.forLanguageTag("ru-RU")
private val dateFormat = DateTimeFormatter.ofPattern("d MMMM yyyy", russian)
private val timeFormat = DateTimeFormatter.ofPattern("HH:mm", russian)
fun LocalDate.dateLabel(): String = format(dateFormat)
fun Task.timeLabel(): String = LocalTime.ofSecondOfDay(minuteOfDay * 60L).format(timeFormat)

fun Task.validated(): Task? {
    if (title.isBlank() || description.isBlank() || minuteOfDay !in 0..1439) return null
    return copy(title = title.trim(), description = description.trim())
}

enum class SortOrder(val label: String) {
    EARLIEST("Сначала ранние"),
    LATEST("Сначала поздние"),
    NAME("По алфавиту"),
}

// Room уже вернул задачи одного дня по времени и id. При равных ключах сохраняем порядок.
fun List<Task>.forDisplay(order: SortOrder): List<Task> = when (order) {
    SortOrder.EARLIEST -> this
    SortOrder.LATEST -> sortedByDescending { it.minuteOfDay }
    SortOrder.NAME -> {
        val alphabet = Collator.getInstance(russian).apply { strength = Collator.SECONDARY }
        sortedWith { a, b -> alphabet.compare(a.title, b.title) }
    }
}

fun countLabel(count: Int): String {
    val word = when {
        count % 100 in 11..14 -> "задач"
        count % 10 == 1 -> "задача"
        count % 10 in 2..4 -> "задачи"
        else -> "задач"
    }
    return "$count $word"
}
