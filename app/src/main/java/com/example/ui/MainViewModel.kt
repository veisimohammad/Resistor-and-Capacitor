package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserPreferencesState
import com.example.domain.model.AppLanguage
import com.example.domain.model.ColorPalettePreset
import com.example.domain.model.RecentLookup
import com.example.domain.model.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferencesState> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferencesState()
        )

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { preferencesRepository.setLanguage(language) }
    }

    fun toggleLanguage() {
        val next = if (preferences.value.language == AppLanguage.ENGLISH) {
            AppLanguage.PERSIAN
        } else {
            AppLanguage.ENGLISH
        }
        setLanguage(next)
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setPalettePreset(preset: ColorPalettePreset) {
        viewModelScope.launch { preferencesRepository.setPalettePreset(preset) }
    }

    fun recordLookup(isResistor: Boolean, code: String, formattedValue: String) {
        if (code.isBlank()) return
        viewModelScope.launch {
            preferencesRepository.recordLookup(
                RecentLookup(
                    isResistor = isResistor,
                    code = code.trim().uppercase(),
                    formattedValue = formattedValue
                )
            )
        }
    }

    fun clearHistory() {
        viewModelScope.launch { preferencesRepository.clearRecents() }
    }

    class Factory(private val repository: UserPreferencesRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
