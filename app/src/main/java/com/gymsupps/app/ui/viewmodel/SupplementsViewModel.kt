package com.gymsupps.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gymsupps.app.GymSuppsApplication
import com.gymsupps.app.data.entities.Supplement
import com.gymsupps.app.util.DateUtils
import com.gymsupps.app.util.NotificationHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class SupplementsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as GymSuppsApplication).repository
    private val appContext = application.applicationContext

    val supplements: StateFlow<List<Supplement>> = repository.getAllSupplements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val today = DateUtils.toIso(LocalDate.now())

    val todayLogs: StateFlow<Map<Long, Boolean>> = repository.getSupplementLogsForDate(today)
        .map { logs -> logs.associate { it.supplementId to it.taken } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun addSupplement(name: String, hour: Int, minute: Int, notes: String) {
        viewModelScope.launch {
            val id = repository.saveSupplement(
                Supplement(name = name, hour = hour, minute = minute, notes = notes)
            )
            // Schedule notification
            NotificationHelper.scheduleSupplementReminder(
                appContext, id, name, hour, minute
            )
        }
    }

    fun updateSupplement(supplement: Supplement) {
        viewModelScope.launch {
            repository.updateSupplement(supplement)
            NotificationHelper.scheduleSupplementReminder(
                appContext, supplement.id, supplement.name, supplement.hour, supplement.minute
            )
        }
    }

    fun deleteSupplement(supplement: Supplement) {
        viewModelScope.launch {
            NotificationHelper.cancelReminder(appContext, supplement.id)
            repository.deleteSupplement(supplement)
        }
    }

    fun setTaken(supplementId: Long, date: String, taken: Boolean) {
        viewModelScope.launch {
            repository.setSupplementTaken(supplementId, date, taken)
        }
    }
}
