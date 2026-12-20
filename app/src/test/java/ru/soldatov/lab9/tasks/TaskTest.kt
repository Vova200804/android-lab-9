package ru.soldatov.lab9.tasks

import org.junit.Assert.*
import org.junit.Test

class TaskTest {
    private val morning = Task(1, 20011, 480, "завтрак", "Кафе")
    private val evening = Task(2, 20011, 1020, "Встреча", "Парк")
    private val tomorrow = Task(3, 20012, 0, "Автобус", "К вокзалу")

    @Test
    fun keepsRoomOrderAndBreaksTimeTiesById() {
        val other = evening.copy(id = 3)
        val tasks = listOf(morning, evening, other)
        assertSame(tasks, tasks.forDisplay(SortOrder.EARLIEST))
        assertEquals(listOf(evening, other, morning), tasks.forDisplay(SortOrder.LATEST))
    }

    @Test
    fun cyrillicSortIgnoresCaseAndUsesTimeForTies() {
        val earlier = evening.copy(id = 4, title = "встреча", minuteOfDay = 60)
        val apple = morning.copy(id = 5, title = "Яблоко")
        val tasks = listOf(earlier, morning, apple, evening)
        assertEquals(listOf(earlier, evening, morning, apple), tasks.forDisplay(SortOrder.NAME))
    }

    @Test
    fun validationRejectsMissingTextAndInvalidMinutes() {
        assertNull(morning.copy(title = "  ").validated())
        assertNull(morning.copy(description = "\n").validated())
        assertNull(morning.copy(minuteOfDay = -1).validated())
        assertNull(morning.copy(minuteOfDay = 1440).validated())
        assertEquals(morning, morning.copy(title = " завтрак ", description = "Кафе ").validated())
    }

    @Test
    fun displayUsesTwentyFourHourClock() {
        assertEquals("00:00", tomorrow.timeLabel())
        assertEquals("08:00", morning.timeLabel())
        assertEquals("23:59", evening.copy(minuteOfDay = 1439).timeLabel())
    }

    @Test
    fun countUsesRussianPluralRules() {
        assertEquals("0 задач", countLabel(0))
        assertEquals("11 задач", countLabel(11))
        assertEquals("21 задача", countLabel(21))
        assertEquals("124 задачи", countLabel(124))
    }
}
