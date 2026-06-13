package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Tax
import com.example.data.TaxDatabase
import com.example.data.TaxRepository
import com.example.utils.CalendarUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.GregorianCalendar

class TaxViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TaxRepository
    private val prefs = application.getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
    
    val userInitials = MutableStateFlow(prefs.getString("user_initials", "GE") ?: "GE")

    fun updateInitials(newInitials: String) {
        val trimmed = newInitials.trim().uppercase()
        if (trimmed.isNotEmpty()) {
            prefs.edit().putString("user_initials", trimmed).apply()
            userInitials.value = trimmed
        }
    }

    init {
        val database = TaxDatabase.getDatabase(application)
        repository = TaxRepository(database.taxDao)
        prepopulateIfEmpty()
    }

    // Selected month and year for calendar viewing
    val selectedYear = MutableStateFlow(GregorianCalendar().get(Calendar.YEAR))
    val selectedMonth = MutableStateFlow(GregorianCalendar().get(Calendar.MONTH)) // 0-based

    // Selected single day to display tax lists
    val selectedDate = MutableStateFlow(
        CalendarUtils.formatLocalDate(
            GregorianCalendar().get(Calendar.YEAR),
            GregorianCalendar().get(Calendar.MONTH),
            GregorianCalendar().get(Calendar.DAY_OF_MONTH)
        )
    )

    // Flow of all taxes in the system
    val allTaxes: StateFlow<List<Tax>> = repository.allTaxes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // UI state representation for active view
    data class ScreenStats(
        val totalAmount: Double = 0.0,
        val paidAmount: Double = 0.0,
        val pendingAmount: Double = 0.0,
        val currentMonthTotal: Double = 0.0,
        val currentMonthPaid: Double = 0.0,
        val currentMonthPending: Double = 0.0
    )

    // Derived statistics combine other flows
    val stats: StateFlow<ScreenStats> = combine(allTaxes, selectedYear, selectedMonth) { taxes, year, month ->
        var total = 0.0
        var paid = 0.0
        var pending = 0.0
        var monthTotal = 0.0
        var monthPaid = 0.0
        var monthPending = 0.0

        val targetMonthPrefix = String.format(java.util.Locale.US, "%04d-%02d", year, month + 1)

        for (tax in taxes) {
            total += tax.amount
            if (tax.isPaid) {
                paid += tax.amount
            } else {
                pending += tax.amount
            }

            if (tax.dueDate.startsWith(targetMonthPrefix)) {
                monthTotal += tax.amount
                if (tax.isPaid) {
                    monthPaid += tax.amount
                } else {
                    monthPending += tax.amount
                }
            }
        }

        ScreenStats(
            totalAmount = total,
            paidAmount = paid,
            pendingAmount = pending,
            currentMonthTotal = monthTotal,
            currentMonthPaid = monthPaid,
            currentMonthPending = monthPending
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ScreenStats()
    )

    fun changeMonth(offset: Int) {
        val cal = GregorianCalendar(selectedYear.value, selectedMonth.value, 1)
        cal.add(Calendar.MONTH, offset)
        selectedYear.value = cal.get(Calendar.YEAR)
        selectedMonth.value = cal.get(Calendar.MONTH)
    }

    fun selectDate(dateStr: String) {
        selectedDate.value = dateStr
    }

    fun insertTax(name: String, amount: Double, dueDate: String, category: String, note: String = "") {
        viewModelScope.launch {
            repository.insert(
                Tax(
                    name = name.trim(),
                    amount = amount,
                    dueDate = dueDate,
                    category = category,
                    note = note.trim()
                )
            )
        }
    }

    fun togglePaidStatus(tax: Tax) {
        viewModelScope.launch {
            repository.update(tax.copy(isPaid = !tax.isPaid))
        }
    }

    fun updateTax(tax: Tax) {
        viewModelScope.launch {
            repository.update(tax)
        }
    }

    fun deleteTax(tax: Tax) {
        viewModelScope.launch {
            repository.delete(tax)
        }
    }

    private fun prepopulateIfEmpty() {
        viewModelScope.launch {
            val count = repository.getCount()
            if (count == 0) {
                val today = GregorianCalendar()
                val year = today.get(Calendar.YEAR)
                val month = today.get(Calendar.MONTH)

                val date5 = CalendarUtils.formatLocalDate(year, month, 5)
                val date10 = CalendarUtils.formatLocalDate(year, month, 10)
                val date15 = CalendarUtils.formatLocalDate(year, month, 15)
                val date20 = CalendarUtils.formatLocalDate(year, month, 20)

                repository.insert(
                    Tax(
                        id = 1,
                        name = "Impuesto de Alumbrado y Limpieza",
                        amount = 12500.0,
                        dueDate = date10,
                        category = "Impuestos",
                        isPaid = false,
                        note = "Arba provincial"
                    )
                )
                repository.insert(
                    Tax(
                        id = 2,
                        name = "Servicio de Luz (EDESUR)",
                        amount = 8700.0,
                        dueDate = date15,
                        category = "Servicios",
                        isPaid = true,
                        note = "Débito automático"
                    )
                )
                repository.insert(
                    Tax(
                        id = 3,
                        name = "Patente del Automotor",
                        amount = 15200.0,
                        dueDate = date5,
                        category = "Tasas",
                        isPaid = false,
                        note = "Bimestral"
                    )
                )
                repository.insert(
                    Tax(
                        id = 4,
                        name = "Tarjeta de Crédito Visa",
                        amount = 45000.0,
                        dueDate = date20,
                        category = "Tarjetas",
                        isPaid = false,
                        note = "Vence pronto"
                    )
                )
            }
        }
    }

}
