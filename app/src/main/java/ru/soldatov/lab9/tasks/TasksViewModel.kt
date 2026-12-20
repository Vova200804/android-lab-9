package ru.soldatov.lab9.tasks

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class Agenda(val settings: Settings, val tasks: List<Task>)

@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModel(
    private val tasks: TasksRepository,
    private val settings: SettingsRepository,
) : ViewModel() {
    var error by mutableStateOf<String?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var details by mutableStateOf<Task?>(null)
        private set
    var draft by mutableStateOf<Task?>(null)
        private set

    private val reload = MutableStateFlow(0)
    val agenda = reload.flatMapLatest {
        settings.settings.flatMapLatest { selected ->
            tasks.observeDay(selected.day.toEpochDay()).map { rows ->
                Agenda(selected, rows.forDisplay(selected.order))
            }
        }.flowOn(Dispatchers.Default).catch {
            error = "Не удалось загрузить список. Повторите попытку."
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun dismissError() {
        error = null
        reload.value++
    }

    private fun write(message: String, editingTask: Boolean = true, operation: suspend () -> Unit) {
        if (editingTask && busy) return
        if (editingTask) busy = true
        viewModelScope.launch {
            try {
                operation()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = message
            } finally {
                if (editingTask) busy = false
            }
        }
    }

    fun select(day: LocalDate) = write("Не удалось сохранить дату.", editingTask = false) {
        settings.select(day)
    }

    fun step(offset: Int) {
        val shown = agenda.value?.settings ?: return
        write("Не удалось переключить день.", editingTask = false) {
            settings.step(offset, shown)
        }
    }

    fun sortBy(order: SortOrder) = write("Не удалось сохранить сортировку.", editingTask = false) {
        settings.sortBy(order)
    }

    fun open(task: Task) { details = task }

    fun changeDraft(task: Task) {
        if (!busy) draft = task
    }

    fun back() {
        if (busy) return
        if (draft != null) draft = null else details = null
    }

    fun save() {
        val task = draft?.validated() ?: return
        write("Не удалось сохранить задачу.") {
            tasks.save(task)
            draft = null
            details = null
            // Сбой записи настроек не должен привести к повторной вставке задачи.
            try {
                settings.select(LocalDate.ofEpochDay(task.epochDay))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = "Задача сохранена, но не удалось переключить дату."
            }
        }
    }

    fun delete() {
        val task = details ?: return
        write("Не удалось удалить задачу.") {
            tasks.delete(task)
            details = null
        }
    }
}
