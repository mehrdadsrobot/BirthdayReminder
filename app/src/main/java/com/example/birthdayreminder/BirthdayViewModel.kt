package com.example.birthdayreminder

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class BirthdayViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BirthdayRepository

    val allBirthdays: StateFlow<List<Birthday>>

    init {
        val dao = BirthdayDatabase.getDatabase(application).birthdayDao()
        repository = BirthdayRepository(dao)
        allBirthdays = repository.allBirthdays.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun add(name: String, month: Int, day: Int, note: String?) {
        if (name.isBlank()) return
        if (!isValidDate(month, day)) return
        
        viewModelScope.launch {
            repository.insert(Birthday(name = name, month = month, day = day, note = note))
        }
    }

    fun delete(birthday: Birthday) {
        viewModelScope.launch {
            repository.delete(birthday)
        }
    }
    
    private fun isValidDate(month: Int, day: Int): Boolean {
        return try {
            LocalDate.of(2023, month, day) // Year doesn't matter for validation logic mostly
            true
        } catch (e: Exception) {
            false
        }
    }
}
