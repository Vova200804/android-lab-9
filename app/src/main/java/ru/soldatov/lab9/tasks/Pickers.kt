package ru.soldatov.lab9.tasks

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.res.Configuration
import android.view.ContextThemeWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.time.LocalDate

@Composable
private fun pickerContext(): ContextThemeWrapper {
    val context = LocalContext.current
    return remember(context) {
        ContextThemeWrapper(context, R.style.AppTheme).apply {
            applyOverrideConfiguration(Configuration().apply { setLocale(russian) })
        }
    }
}

@Composable
fun DateDialog(date: LocalDate, onSelect: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    val context = pickerContext()
    DisposableEffect(context) {
        val dialog = DatePickerDialog(
            context,
            { _, year, month, day -> onSelect(LocalDate.of(year, month + 1, day)) },
            date.year, date.monthValue - 1, date.dayOfMonth,
        )
        dialog.datePicker.firstDayOfWeek = java.util.Calendar.MONDAY
        dialog.setOnDismissListener { onDismiss() }
        dialog.show()
        onDispose {
            dialog.setOnDismissListener(null)
            dialog.dismiss()
        }
    }
}

@Composable
fun TimeDialog(minutes: Int, onSelect: (Int) -> Unit, onDismiss: () -> Unit) {
    val context = pickerContext()
    DisposableEffect(context) {
        val dialog = TimePickerDialog(
            context,
            { _, hour, minute -> onSelect(hour * 60 + minute) },
            minutes / 60, minutes % 60, true,
        )
        dialog.setOnDismissListener { onDismiss() }
        dialog.show()
        onDispose {
            dialog.setOnDismissListener(null)
            dialog.dismiss()
        }
    }
}
