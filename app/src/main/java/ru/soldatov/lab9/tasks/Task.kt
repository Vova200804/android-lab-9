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

fun List<Task>.orderedBy(order: SortOrder): List<Task> {
    val chronological = compareBy<Task>({ it.epochDay }, { it.minuteOfDay })
    val comparator = when (order) {
        SortOrder.EARLIEST -> chronological
        SortOrder.LATEST -> chronological.reversed()
        SortOrder.NAME -> {
            // SQLite NOCASE не учитывает регистр кириллицы и порядок букв Е и Ё.
            val alphabet = Collator.getInstance(russian).apply { strength = Collator.SECONDARY }
            Comparator<Task> { a, b -> alphabet.compare(a.title, b.title) }.then(chronological)
        }
    }
    return sortedWith(comparator.thenBy { it.id })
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
