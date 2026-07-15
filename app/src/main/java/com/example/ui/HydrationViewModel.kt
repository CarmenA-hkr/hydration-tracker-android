package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.HydrationIntake
import com.example.data.HydrationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HydrationViewModel(private val repository: HydrationRepository) : ViewModel() {

    val dailyTargetMl = 2000

    // Reactive list of intakes
    val intakes: StateFlow<List<HydrationIntake>> = repository.allIntakes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Sum of intakes for today
    val totalIntakeMl: StateFlow<Int> = intakes.map { list ->
        val todayStart = getStartOfToday()
        list.filter { it.timestamp >= todayStart }.sumOf { it.amountMl }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            repository.insertIntake(HydrationIntake(amountMl = amountMl))
        }
    }

    fun deleteIntake(intake: HydrationIntake) {
        viewModelScope.launch {
            repository.deleteIntake(intake)
        }
    }

    fun resetDailyIntake() {
        viewModelScope.launch {
            repository.clearAllIntakes()
        }
    }

    private fun getStartOfToday(): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}

class HydrationViewModelFactory(private val repository: HydrationRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HydrationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HydrationViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
